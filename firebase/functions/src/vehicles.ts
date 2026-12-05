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
};

export function createVehicleCallables({
  db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit,
}: Dependencies) {
  async function requireVehicleManager(transaction: Transaction, uid: string, operatorId: string) {
    const [user, operator, membership] = await transaction.getAll(
      db.collection("users").doc(uid),
      db.collection("operators").doc(operatorId),
      db.collection("operatorMembers").doc(`${operatorId}_${uid}`),
    );
    const role = membership.get("role");
    const expectedRole = operator.get("partnerType") === "INDEPENDENT_DRIVER"
      ? "INDEPENDENT_DRIVER" : "OPERATOR_OWNER";
    if (
      user.get("accountStatus") !== "ACTIVE" ||
      operator.get("ownerUid") !== uid ||
      !["INDEPENDENT_DRIVER", "FLEET_OPERATOR"].includes(operator.get("partnerType")) ||
      operator.get("status") !== "ACTIVE" ||
      operator.get("verificationStatus") !== "APPROVED" ||
      membership.get("operatorId") !== operatorId ||
      membership.get("uid") !== uid ||
      membership.get("status") !== "ACTIVE" ||
      role !== expectedRole
    ) {
      throw new HttpsError("permission-denied", "Approved operator ownership is required.");
    }
    return expectedRole;
  }

  const listOperatorVehicles = onCall(callableOptions, async (request) => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const after = data.after == null ? null : stringValue(data.after, "after", 16);
    if (after !== null && !/^[A-Z0-9]{3,16}$/.test(after)) {
      throw new HttpsError("invalid-argument", "Invalid vehicle cursor.");
    }
    await consumeRateLimit(uid, "listOperatorVehicles", 120);
    const collection = db.collection("operators").doc(operatorId).collection("vehicles");
    const pageSize = 25;
    const query = collection.orderBy(FieldPath.documentId()).limit(pageSize + 1);
    return db.runTransaction(async (transaction) => {
      await requireVehicleManager(transaction, uid, operatorId);
      const page = await transaction.get(after ? query.startAfter(after) : query);
      return {
        vehicles: page.docs.slice(0, pageSize).map(vehicle => ({
          id: vehicle.id,
          plate: vehicle.get("plate"),
          label: vehicle.get("label"),
          seatCapacity: vehicle.get("seatCapacity"),
          status: vehicle.get("status"),
          revision: vehicle.get("revision"),
          assigned: Boolean(vehicle.get("activeAssignmentId")),
        })),
        next: page.size > pageSize ? page.docs[pageSize - 1].id : null,
      };
    }, { readOnly: true });
  });

  const saveOperatorVehicle = onCall(callableOptions, async (request) => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const plate = stringValue(data.plate, "plate", 24).toUpperCase().replace(/[ -]/g, "");
    const label = stringValue(data.label, "label", 80);
    const seatCapacity = data.seatCapacity;
    const expectedRevision = data.expectedRevision;
    const status = data.status;
    if (!/^[A-Z0-9]{3,16}$/.test(plate)) {
      throw new HttpsError("invalid-argument", "Invalid vehicle plate.");
    }
    if (typeof seatCapacity !== "number" || !Number.isSafeInteger(seatCapacity) || seatCapacity < 1) {
      throw new HttpsError("invalid-argument", "Seat capacity must be a positive integer.");
    }
    if (typeof expectedRevision !== "number" || !Number.isSafeInteger(expectedRevision) || expectedRevision < 0) {
      throw new HttpsError("invalid-argument", "Invalid vehicle revision.");
    }
    if (status !== "ACTIVE" && (status !== "INACTIVE" || expectedRevision === 0)) {
      throw new HttpsError("invalid-argument", "Invalid vehicle status.");
    }

    await consumeRateLimit(uid, "saveOperatorVehicle", 60);
    const vehicle = db.collection("operators").doc(operatorId).collection("vehicles").doc(plate);
    const audit = db.collection("auditLogs").doc();
    return db.runTransaction(async (transaction) => {
      const role = await requireVehicleManager(transaction, uid, operatorId);
      const existing = await transaction.get(vehicle);
      const revision = existing.get("revision") ?? 0;
      if (expectedRevision !== revision) {
        if (existing.exists && revision === expectedRevision + 1 &&
            existing.get("label") === label && existing.get("seatCapacity") === seatCapacity &&
            existing.get("status") === status) {
          return { id: vehicle.id, revision };
        }
        throw new HttpsError(expectedRevision === 0 ? "already-exists" : "aborted", "Vehicle changed. Refresh and try again.");
      }
      if (status === "INACTIVE" && existing.get("activeAssignmentId")) {
        throw new HttpsError("failed-precondition", "End the driver assignment before deactivating this vehicle.");
      }
      const assignmentId = existing.get("activeAssignmentId");
      if (assignmentId && seatCapacity < existing.get("seatCapacity")) {
        const futureTrips = await transaction.get(db.collection("operators").doc(operatorId)
          .collection("driverAssignments").doc(assignmentId).collection("scheduledTrips")
          .where("reservedUntil", ">", Date.now()).limit(1));
        if (!futureTrips.empty) throw new HttpsError("failed-precondition", "Capacity cannot decrease while trips are scheduled.");
      }
      const fields = {
        plate, label, seatCapacity, status, revision: revision + 1,
        updatedAt: FieldValue.serverTimestamp(),
        updatedByUid: uid,
      };
      if (existing.exists) transaction.update(vehicle, fields);
      else transaction.create(vehicle, { ...fields, createdAt: FieldValue.serverTimestamp() });
      transaction.create(audit, {
        actorUid: uid,
        actorRole: role,
        operatorId,
        action: existing.exists ? "VEHICLE_UPDATED" : "VEHICLE_REGISTERED",
        targetType: "vehicle",
        targetId: vehicle.id,
        eventAt: FieldValue.serverTimestamp(),
        source: "PHASE3_OPERATIONS",
      });
      return { id: vehicle.id, revision: revision + 1 };
    });
  });

  return { listOperatorVehicles, saveOperatorVehicle };
}
