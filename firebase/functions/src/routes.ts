import { FieldPath, FieldValue, type Firestore, type Transaction } from "firebase-admin/firestore";
import { HttpsError, onCall, type CallableOptions, type CallableRequest } from "firebase-functions/v2/https";

type Dependencies = {
  db: Firestore;
  callableOptions: CallableOptions;
  requiredUid: (request: CallableRequest<unknown>) => string;
  record: (value: unknown) => Record<string, unknown>;
  validateId: (value: unknown, field: string) => string;
  stringValue: (value: unknown, field: string, max: number) => string;
  consumeRateLimit: (uid: string, operation: string, limit: number) => Promise<void>;
  requireFleetAccess: (transaction: Transaction, uid: string, operatorId: string) => Promise<{ role: string }>;
};

const pageSize = 25;
const maxStops = 30;

export function createRouteCallables({
  db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit, requireFleetAccess,
}: Dependencies) {
  const localities = db.collection("serviceLocalities");
  const routes = (operatorId: string) => db.collection("operators").doc(operatorId).collection("routes");

  const listRouteLocalities = onCall(callableOptions, async (request) => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const after = data.after == null ? null : validateId(data.after, "after");
    await consumeRateLimit(uid, "listRouteLocalities", 120);
    return db.runTransaction(async (transaction) => {
      await requireFleetAccess(transaction, uid, operatorId);
      const query = localities.where("status", "==", "ACTIVE").orderBy(FieldPath.documentId()).limit(pageSize + 1);
      const page = await transaction.get(after ? query.startAfter(after) : query);
      return {
        localities: page.docs.slice(0, pageSize).map(row => ({ id: row.id, name: row.get("name") })),
        next: page.size > pageSize ? page.docs[pageSize - 1].id : null,
      };
    }, { readOnly: true });
  });

  const listOperatorRoutes = onCall(callableOptions, async (request) => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const after = data.after == null ? null : validateId(data.after, "after");
    await consumeRateLimit(uid, "listOperatorRoutes", 120);
    return db.runTransaction(async (transaction) => {
      await requireFleetAccess(transaction, uid, operatorId);
      const query = routes(operatorId).orderBy(FieldPath.documentId()).limit(pageSize + 1);
      const page = await transaction.get(after ? query.startAfter(after) : query);
      return {
        routes: page.docs.slice(0, pageSize).map(row => ({
          id: row.id, name: row.get("name"), stops: row.get("stops"),
          fares: row.get("fares"), status: row.get("status"), revision: row.get("revision"),
        })),
        next: page.size > pageSize ? page.docs[pageSize - 1].id : null,
      };
    }, { readOnly: true });
  });

  const saveOperatorRoute = onCall(callableOptions, async (request) => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const id = validateId(data.routeId, "routeId");
    const name = stringValue(data.name, "name", 100);
    const { status, expectedRevision } = data;
    if ((status !== "ACTIVE" && status !== "INACTIVE") ||
        typeof expectedRevision !== "number" || !Number.isSafeInteger(expectedRevision) || expectedRevision < 0) {
      throw new HttpsError("invalid-argument", "Invalid route status or revision.");
    }
    if (!Array.isArray(data.stops) || data.stops.length < 2 || data.stops.length > maxStops) {
      throw new HttpsError("invalid-argument", "Choose between two and thirty route stops.");
    }
    const stops = data.stops.map((item: unknown) => {
      const stop = record(item);
      return {
        localityId: validateId(stop.localityId, "localityId"),
        label: stringValue(stop.label, "stop label", 100),
      };
    });
    if (!Array.isArray(data.fares) || data.fares.length === 0 ||
        data.fares.length > stops.length * (stops.length - 1) / 2) {
      throw new HttpsError("invalid-argument", "Enter fares for supported stop pairs.");
    }
    const fares = data.fares.map((item: unknown) => {
      const { from, to, centavos } = record(item);
      if (typeof from !== "number" || typeof to !== "number" || !Number.isInteger(from) ||
          !Number.isInteger(to) || from < 0 || from >= to || to >= stops.length ||
          typeof centavos !== "number" || !Number.isSafeInteger(centavos) || centavos < 0) {
        throw new HttpsError("invalid-argument", "Fares must use an ordered stop pair and whole centavos.");
      }
      return { from, to, centavos };
    }).sort((a, b) => a.from - b.from || a.to - b.to);
    if (new Set(fares.map(fare => `${fare.from}:${fare.to}`)).size !== fares.length) {
      throw new HttpsError("invalid-argument", "Enter only one fare per supported pair.");
    }
    await consumeRateLimit(uid, "saveOperatorRoute", 60);
    const route = routes(operatorId).doc(id);
    return db.runTransaction(async (transaction) => {
      const { role } = await requireFleetAccess(transaction, uid, operatorId);
      const current = await transaction.get(route);
      const revision = current.get("revision") ?? 0;
      const fingerprint = JSON.stringify({ name, status, stops, fares });
      if (revision !== expectedRevision) {
        if (revision === expectedRevision + 1 && current.get("requestFingerprint") === fingerprint) {
          return { id, revision };
        }
        throw new HttpsError("aborted", "The route changed. Refresh and try again.");
      }
      const ids = [...new Set(stops.map(stop => stop.localityId))];
      const localityRecords = await transaction.getAll(...ids.map(localityId => localities.doc(localityId)));
      const currentNames = new Map(localityRecords.filter(
        locality => locality.exists && (status === "INACTIVE" || locality.get("status") === "ACTIVE"),
      ).map(locality => [locality.id, locality.get("name")]));
      if (ids.some(localityId => typeof currentNames.get(localityId) !== "string")) {
        throw new HttpsError("failed-precondition", "Every route stop must reference a supported locality.");
      }
      const snapshots = stops.map(stop => ({ ...stop, localityName: currentNames.get(stop.localityId) }));
      const fields = {
        name, status, stops: snapshots, fares, origin: snapshots[0], destination: snapshots[snapshots.length - 1],
        revision: revision + 1, requestFingerprint: fingerprint, updatedByUid: uid,
        updatedAt: FieldValue.serverTimestamp(),
      };
      if (current.exists) transaction.update(route, fields);
      else transaction.create(route, { ...fields, createdAt: FieldValue.serverTimestamp() });
      transaction.create(db.collection("auditLogs").doc(), {
        actorUid: uid, actorRole: role, operatorId, targetId: id, targetType: "route",
        action: current.exists ? "ROUTE_UPDATED" : "ROUTE_CREATED",
        eventAt: FieldValue.serverTimestamp(), source: "PHASE3_OPERATIONS",
      });
      return { id, revision: revision + 1 };
    });
  });

  return { listRouteLocalities, listOperatorRoutes, saveOperatorRoute };
}
