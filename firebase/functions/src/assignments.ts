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
  requireFleetAccess: (transaction: Transaction, uid: string, operatorId: string) =>
    Promise<{ role: "INDEPENDENT_DRIVER" | "OPERATOR_OWNER" }>;
};

export function createAssignmentCallables({
  db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit, requireFleetAccess,
}: Dependencies) {
  const assignments = (operatorId: string) =>
    db.collection("operators").doc(operatorId).collection("driverAssignments");

  function assignmentId(value: unknown, name: string) {
    const id = stringValue(value, name, 36);
    if (!/^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/.test(id)) {
      throw new HttpsError("invalid-argument", "Invalid assignment identifier.");
    }
    return id;
  }

  function participantRefs(operatorId: string, driverUid: string, plate: string) {
    return {
      member: db.collection("operatorMembers").doc(`${operatorId}_${driverUid}`),
      vehicle: db.collection("operators").doc(operatorId).collection("vehicles").doc(plate),
    };
  }

  function audit(transaction: Transaction, uid: string, role: string, operatorId: string, id: string, action: string) {
    transaction.create(db.collection("auditLogs").doc(), {
      actorUid: uid, actorRole: role, operatorId, targetId: id, action,
      targetType: "driverAssignment", eventAt: FieldValue.serverTimestamp(), source: "PHASE3_OPERATIONS",
    });
  }

  const listOperatorDriverAssignments = onCall(callableOptions, async (request) => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const after = data.after == null ? null : assignmentId(data.after, "after");
    await consumeRateLimit(uid, "listOperatorDriverAssignments", 120);
    return db.runTransaction(async (transaction) => {
      const [account, operator, membership] = await transaction.getAll(
        db.collection("users").doc(uid),
        db.collection("operators").doc(operatorId),
        db.collection("operatorMembers").doc(`${operatorId}_${uid}`),
      );
      const assignedDriver = account.get("accountStatus") === "ACTIVE"
        && operator.get("status") === "ACTIVE" && operator.get("verificationStatus") === "APPROVED"
        && membership.get("uid") === uid && membership.get("operatorId") === operatorId
        && membership.get("role") === "ASSIGNED_DRIVER" && membership.get("status") === "ACTIVE";
      if (!assignedDriver) await requireFleetAccess(transaction, uid, operatorId);
      const collection = assignments(operatorId);
      const scoped = assignedDriver ? collection.where("driverUid", "==", uid) : collection;
      const query = scoped.orderBy(FieldPath.documentId()).limit(26);
      const page = await transaction.get(after ? query.startAfter(after) : query);
      return {
        assignments: page.docs.slice(0, 25).map(row => ({
          id: row.id,
          driverUid: row.get("driverUid"),
          driverName: row.get("driverName"),
          plate: row.get("plate"),
          status: row.get("status"),
          revision: row.get("revision"),
        })),
        next: page.size > 25 ? page.docs[24].id : null,
      };
    }, { readOnly: true });
  });

  const createOperatorDriverAssignment = onCall(callableOptions, async (request) => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const id = assignmentId(data.requestId, "requestId");
    const driverUid = stringValue(data.driverUid, "driverUid", 128);
    const plate = stringValue(data.plate, "plate", 16);
    if (driverUid.includes("/") || !/^[A-Z0-9]{3,16}$/.test(plate)) {
      throw new HttpsError("invalid-argument", "Invalid driver or vehicle identifier.");
    }
    await consumeRateLimit(uid, "createOperatorDriverAssignment", 60);
    const assignment = assignments(operatorId).doc(id);
    const refs = participantRefs(operatorId, driverUid, plate);
    return db.runTransaction(async (transaction) => {
      const { role } = await requireFleetAccess(transaction, uid, operatorId);
      if (role === "INDEPENDENT_DRIVER" && driverUid !== uid) {
        throw new HttpsError("permission-denied", "Independent drivers can assign only themselves.");
      }
      const [existing, driver, vehicle, account] = await transaction.getAll(
        assignment, refs.member, refs.vehicle, db.collection("users").doc(driverUid),
      );
      if (existing.exists) {
        if (existing.get("driverUid") !== driverUid || existing.get("plate") !== plate) {
          throw new HttpsError("already-exists", "This request ID was used for a different assignment.");
        }
        return { id, revision: existing.get("revision"), status: existing.get("status") };
      }
      if (
        driver.get("operatorId") !== operatorId || driver.get("uid") !== driverUid ||
        driver.get("role") !== (role === "INDEPENDENT_DRIVER" ? role : "ASSIGNED_DRIVER") ||
        driver.get("status") !== "ACTIVE" || driver.get("driverStatus") === "INACTIVE" ||
        account.get("accountStatus") !== "ACTIVE" || vehicle.get("status") !== "ACTIVE"
      ) {
        throw new HttpsError("failed-precondition", "Choose an eligible driver and active vehicle in this operation.");
      }
      if (driver.get("activeAssignmentId") || vehicle.get("activeAssignmentId")) {
        throw new HttpsError("already-exists", "The driver or vehicle already has an active assignment in this operation.");
      }
      transaction.create(assignment, {
        operatorId, driverUid, plate, driverName: account.get("displayName") ?? "",
        status: "ACTIVE", revision: 1, createdAt: FieldValue.serverTimestamp(), createdByUid: uid,
      });
      transaction.update(refs.member, { activeAssignmentId: id });
      transaction.update(refs.vehicle, { activeAssignmentId: id });
      audit(transaction, uid, role, operatorId, id, "DRIVER_ASSIGNMENT_CREATED");
      return { id, revision: 1, status: "ACTIVE" };
    });
  });

  const endOperatorDriverAssignment = onCall(callableOptions, async (request) => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const id = assignmentId(data.assignmentId, "assignmentId");
    const revision = data.expectedRevision;
    if (revision !== 1 && revision !== 2) {
      throw new HttpsError("invalid-argument", "Invalid assignment revision.");
    }
    await consumeRateLimit(uid, "endOperatorDriverAssignment", 60);
    const assignment = assignments(operatorId).doc(id);
    return db.runTransaction(async (transaction) => {
      const { role } = await requireFleetAccess(transaction, uid, operatorId);
      const existing = await transaction.get(assignment);
      if (!existing.exists || (role === "INDEPENDENT_DRIVER" && existing.get("driverUid") !== uid)) {
        throw new HttpsError("not-found", "Assignment not found.");
      }
      if (existing.get("status") === "ENDED") return { id, revision: 2, status: "ENDED" };
      if (existing.get("revision") !== revision) {
        throw new HttpsError("aborted", "The assignment changed. Refresh and try again.");
      }
      const refs = participantRefs(operatorId, existing.get("driverUid"), existing.get("plate"));
      const [driver, vehicle] = await transaction.getAll(refs.member, refs.vehicle);
      if (driver.get("activeAssignmentId") !== id || vehicle.get("activeAssignmentId") !== id) {
        throw new HttpsError("failed-precondition", "Assignment links are inconsistent.");
      }
      const futureTrips = await transaction.get(assignment.collection("scheduledTrips")
        .where("reservedUntil", ">", Date.now()).limit(1));
      if (!futureTrips.empty) throw new HttpsError("failed-precondition", "This assignment has a scheduled trip.");
      transaction.update(refs.member, { activeAssignmentId: FieldValue.delete() });
      transaction.update(refs.vehicle, { activeAssignmentId: FieldValue.delete() });
      transaction.update(assignment, {
        status: "ENDED", revision: 2, endedAt: FieldValue.serverTimestamp(), endedByUid: uid,
      });
      audit(transaction, uid, role, operatorId, id, "DRIVER_ASSIGNMENT_ENDED");
      return { id, revision: 2, status: "ENDED" };
    });
  });

  return { listOperatorDriverAssignments, createOperatorDriverAssignment, endOperatorDriverAssignment };
}
