import { createHash } from "node:crypto";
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
type Slot = { key: string; start: number; end: number };
const minute = 60_000;
const day = 24 * 60 * minute;
const maxDays = 7;

export function createTripCallables({
  db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit, requireFleetAccess,
}: Dependencies) {
  const trips = (operatorId: string) => db.collection("operators").doc(operatorId).collection("trips");
  function revision(value: unknown, min: number) {
    if (typeof value !== "number" || !Number.isSafeInteger(value) || value < min) {
      throw new HttpsError("invalid-argument", "Invalid trip revision.");
    }
    return value;
  }

  function time(value: unknown) {
    if (typeof value !== "number" || !Number.isSafeInteger(value) || value % minute !== 0 ||
        value < 0 || value > 253402300740000) {
      throw new HttpsError("invalid-argument", "Use valid UTC milliseconds at minute precision.");
    }
    return value;
  }

  function calendarRefs(driverUid: string, plate: string, start: number, end: number) {
    const days = Array.from({ length: Math.floor((end - 1) / day) - Math.floor(start / day) + 1 },
      (_, i) => Math.floor(start / day) + i);
    return [`driver:${driverUid}`, `vehicle:${plate}`].flatMap(resource => {
      const key = createHash("sha256").update(resource).digest("hex");
      return days.map(bucket => db.collection("tripCalendars").doc(`${key}_${bucket}`));
    });
  }

  function audit(transaction: Transaction, uid: string, role: string, operatorId: string, id: string, action: string, reason?: string) {
    transaction.create(db.collection("auditLogs").doc(), {
      actorUid: uid, actorRole: role, operatorId, targetId: id, targetType: "trip", action,
      eventAt: FieldValue.serverTimestamp(), source: "PHASE3_OPERATIONS", ...(reason ? { reason } : {}),
    });
  }

  const driverTripStatuses = new Set(["PUBLISHED", "BOOKING_CLOSED", "PICKUP_IN_PROGRESS", "IN_TRANSIT"]);

  async function tripReader(transaction: Transaction, uid: string, operatorId: string) {
    const membership = await transaction.get(db.collection("operatorMembers").doc(`${operatorId}_${uid}`));
    if (membership.get("role") !== "ASSIGNED_DRIVER") {
      await requireFleetAccess(transaction, uid, operatorId);
      return null;
    }
    const activeAssignmentId = membership.get("activeAssignmentId");
    const scopes = membership.get("scopes");
    if (membership.get("uid") !== uid || membership.get("operatorId") !== operatorId ||
        membership.get("status") !== "ACTIVE" || membership.get("driverStatus") === "INACTIVE" ||
        !Array.isArray(scopes) || !scopes.includes("assigned_trips:view") || typeof activeAssignmentId !== "string") {
      throw new HttpsError("permission-denied", "An active driver assignment is required.");
    }
    const operatorRef = db.collection("operators").doc(operatorId);
    const [account, operator, assignment] = await transaction.getAll(
      db.collection("users").doc(uid), operatorRef, operatorRef.collection("driverAssignments").doc(activeAssignmentId),
    );
    if (account.get("accountStatus") !== "ACTIVE" || operator.get("status") !== "ACTIVE" ||
        operator.get("verificationStatus") !== "APPROVED" || assignment.get("status") !== "ACTIVE" ||
        assignment.get("driverUid") !== uid) {
      throw new HttpsError("permission-denied", "An active driver assignment is required.");
    }
    return activeAssignmentId;
  }

  const listOperatorTrips = onCall(callableOptions, async request => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const after = data.after == null ? null : validateId(data.after, "after");
    await consumeRateLimit(uid, "listOperatorTrips", 120);
    return db.runTransaction(async transaction => {
      const assignmentId = await tripReader(transaction, uid, operatorId);
      const collection = trips(operatorId);
      const scoped = assignmentId ? collection.where("assignmentId", "==", assignmentId) : collection;
      const query = scoped.orderBy(FieldPath.documentId()).limit(26);
      const page = await transaction.get(after ? query.startAfter(after) : query);
      const visible = page.docs.slice(0, 25).filter(trip =>
        !assignmentId || (trip.get("driverUid") === uid && driverTripStatuses.has(trip.get("status"))));
      return {
        trips: visible.map(trip => ({
          id: trip.id, routeId: trip.get("routeId"), routeName: trip.get("routeName"),
          routeRevision: trip.get("routeRevision"), assignmentId: trip.get("assignmentId"),
          driverName: trip.get("driverName"), plate: trip.get("plate"),
          departureAt: trip.get("departureAt"), arrivalAt: trip.get("arrivalAt"),
          cutoffAt: trip.get("cutoffAt"), capacity: trip.get("capacity"),
          status: trip.get("status"), revision: trip.get("revision"),
        })),
        next: page.size > 25 ? page.docs[24].id : null,
      };
    }, { readOnly: true });
  });

  async function resources(transaction: Transaction, operatorId: string, routeId: string, assignmentId: string, ownerRole: string, ownerUid: string) {
    const operator = db.collection("operators").doc(operatorId);
    const [route, assignment] = await transaction.getAll(
      operator.collection("routes").doc(routeId), operator.collection("driverAssignments").doc(assignmentId),
    );
    const driverUid: string = assignment.get("driverUid");
    const plate: string = assignment.get("plate");
    if (route.get("status") !== "ACTIVE" || assignment.get("status") !== "ACTIVE" ||
        typeof driverUid !== "string" || typeof plate !== "string" ||
        (ownerRole === "INDEPENDENT_DRIVER" && driverUid !== ownerUid)) {
      throw new HttpsError("failed-precondition", "Select an active route and assignment.");
    }
    const [driver, account, vehicle] = await transaction.getAll(
      db.collection("operatorMembers").doc(`${operatorId}_${driverUid}`),
      db.collection("users").doc(driverUid),
      operator.collection("vehicles").doc(plate),
    );
    const seatLimit = vehicle.get("seatCapacity");
    if (driver.get("operatorId") !== operatorId || driver.get("uid") !== driverUid ||
        driver.get("role") !== (ownerRole === "INDEPENDENT_DRIVER" ? ownerRole : "ASSIGNED_DRIVER") ||
        driver.get("status") !== "ACTIVE" || driver.get("driverStatus") === "INACTIVE" ||
        driver.get("activeAssignmentId") !== assignmentId || account.get("accountStatus") !== "ACTIVE" ||
        vehicle.get("status") !== "ACTIVE" || vehicle.get("activeAssignmentId") !== assignmentId ||
        !Number.isSafeInteger(seatLimit) || seatLimit < 1) {
      throw new HttpsError("failed-precondition", "The assigned driver or vehicle is no longer eligible.");
    }
    return { route, assignment, driverUid, plate, driverName: account.get("displayName") ?? "", seatLimit };
  }

  const saveOperatorTripDraft = onCall(callableOptions, async request => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const id = validateId(data.tripId, "tripId");
    const routeId = validateId(data.routeId, "routeId");
    const assignmentId = validateId(data.assignmentId, "assignmentId");
    const expectedRevision = revision(data.expectedRevision, 0);
    const routeRevision = revision(data.routeRevision, 1);
    const departureAt = time(data.departureAt);
    const arrivalAt = time(data.arrivalAt);
    const cutoffAt = time(data.cutoffAt);
    const capacity = data.capacity;
    if (arrivalAt <= departureAt || arrivalAt - departureAt > maxDays * day || cutoffAt > departureAt ||
        typeof capacity !== "number" || !Number.isSafeInteger(capacity) || capacity < 1) {
      throw new HttpsError("invalid-argument", "Check departure, arrival, cutoff and capacity.");
    }
    const input = { routeId, routeRevision, assignmentId, departureAt, arrivalAt, cutoffAt, capacity };
    const fingerprint = JSON.stringify(input);
    await consumeRateLimit(uid, "saveOperatorTripDraft", 60);
    const ref = trips(operatorId).doc(id);
    return db.runTransaction(async transaction => {
      const { role } = await requireFleetAccess(transaction, uid, operatorId);
      const current = await transaction.get(ref);
      const currentRevision = current.get("revision") ?? 0;
      if (current.exists && current.get("status") !== "DRAFT") {
        throw new HttpsError("failed-precondition", "Only trip drafts can be edited.");
      }
      if (expectedRevision !== currentRevision) {
        if (currentRevision === expectedRevision + 1 && current.get("draftFingerprint") === fingerprint) {
          return { id, revision: currentRevision, status: "DRAFT" };
        }
        throw new HttpsError("aborted", "The trip changed. Refresh and try again.");
      }
      const selected = await resources(transaction, operatorId, routeId, assignmentId, role, uid);
      if (selected.route.get("revision") !== routeRevision) {
        throw new HttpsError("aborted", "The route changed. Review its current fares.");
      }
      if (capacity > selected.seatLimit) {
        throw new HttpsError("failed-precondition", "Capacity exceeds the vehicle's registered seats.");
      }
      const fields = {
        ...input, driverName: selected.driverName, plate: selected.plate, routeName: selected.route.get("name"),
        status: "DRAFT", revision: currentRevision + 1, draftFingerprint: fingerprint,
        updatedAt: FieldValue.serverTimestamp(), updatedByUid: uid,
      };
      if (current.exists) transaction.update(ref, fields);
      else transaction.create(ref, { ...fields, createdAt: FieldValue.serverTimestamp() });
      audit(transaction, uid, role, operatorId, id, current.exists ? "TRIP_DRAFT_UPDATED" : "TRIP_DRAFT_CREATED");
      return { id, revision: fields.revision, status: fields.status };
    });
  });

  const publishOperatorTrip = onCall(callableOptions, async request => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const id = validateId(data.tripId, "tripId");
    const expectedRevision = revision(data.expectedRevision, 1);
    await consumeRateLimit(uid, "publishOperatorTrip", 60);
    const ref = trips(operatorId).doc(id);
    return db.runTransaction(async transaction => {
      const { role } = await requireFleetAccess(transaction, uid, operatorId);
      const [trip, config] = await transaction.getAll(ref, db.collection("platformSettings").doc("tripOperations"));
      if (!trip.exists) throw new HttpsError("not-found", "Trip not found.");
      if (trip.get("status") === "PUBLISHED" && trip.get("revision") === expectedRevision + 1) {
        return { id, revision: expectedRevision + 1, status: "PUBLISHED" };
      }
      if (trip.get("status") !== "DRAFT") throw new HttpsError("failed-precondition", "Publish a trip draft.");
      if (trip.get("revision") !== expectedRevision) throw new HttpsError("aborted", "The trip changed.");
      const turnaround = config.get("turnaroundMinutes");
      if (!Number.isSafeInteger(turnaround) || turnaround < 0 || turnaround > maxDays * day / minute) {
        throw new HttpsError("failed-precondition", "An explicit turnaround setting is required.");
      }
      const [departureAt, arrivalAt, cutoffAt, capacity] = ["departureAt", "arrivalAt", "cutoffAt", "capacity"].map(key => trip.get(key));
      if (cutoffAt <= Date.now() || departureAt <= Date.now()) {
        throw new HttpsError("failed-precondition", "Departure and booking cutoff must be in the future.");
      }
      const selected = await resources(transaction, operatorId, trip.get("routeId"), trip.get("assignmentId"), role, uid);
      const stops = selected.route.get("stops");
      const fares = selected.route.get("fares");
      if (selected.route.get("revision") !== trip.get("routeRevision")) {
        throw new HttpsError("aborted", "The route changed. Review and save the draft again.");
      }
      if (!Array.isArray(stops) || stops.length < 2 || !Array.isArray(fares) || fares.length === 0 ||
          capacity > selected.seatLimit) {
        throw new HttpsError("failed-precondition", "The route or registered capacity is invalid.");
      }
      const localityIds = [...new Set(stops.map(stop => stop.localityId as string))];
      const localities = await transaction.getAll(...localityIds.map(localityId => db.collection("serviceLocalities").doc(localityId)));
      if (localities.some(locality => locality.get("status") !== "ACTIVE")) {
        throw new HttpsError("failed-precondition", "A route locality is no longer active.");
      }
      const end = arrivalAt + turnaround * minute;
      const calendars = await transaction.getAll(...calendarRefs(selected.driverUid, selected.plate, departureAt, end));
      const slot = { key: `${operatorId}/${id}`, start: departureAt, end };
      if (calendars.some(calendar => ((calendar.get("slots") ?? []) as Slot[])
        .some(existing => slot.start < existing.end && existing.start < slot.end))) {
        throw new HttpsError("already-exists", "The driver or vehicle has a conflicting trip.");
      }
      for (const calendar of calendars) {
        transaction.set(calendar.ref, { slots: [...(calendar.get("slots") ?? []), slot] });
      }
      transaction.set(selected.assignment.ref.collection("scheduledTrips").doc(id), { reservedUntil: end });
      transaction.update(selected.assignment.ref, { scheduleUpdatedAt: FieldValue.serverTimestamp() });
      transaction.update(ref, {
        status: "PUBLISHED", revision: expectedRevision + 1, publishedAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(), updatedByUid: uid,
        driverUid: selected.driverUid, driverName: selected.driverName, plate: selected.plate,
        routeSnapshot: { name: selected.route.get("name"), stops, fares },
        turnaroundMinutes: turnaround, reservedUntil: end,
        availableSeats: capacity, heldSeats: 0, confirmedOnlineSeats: 0, manualConfirmedSeats: 0,
      });
      audit(transaction, uid, role, operatorId, id, "TRIP_PUBLISHED");
      return { id, revision: expectedRevision + 1, status: "PUBLISHED" };
    });
  });

  const cancelOperatorTrip = onCall(callableOptions, async request => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const id = validateId(data.tripId, "tripId");
    const expectedRevision = revision(data.expectedRevision, 1);
    const reason = stringValue(data.reason, "reason", 500);
    await consumeRateLimit(uid, "cancelOperatorTrip", 60);
    const ref = trips(operatorId).doc(id);
    return db.runTransaction(async transaction => {
      const { role } = await requireFleetAccess(transaction, uid, operatorId);
      const trip = await transaction.get(ref);
      if (!trip.exists) throw new HttpsError("not-found", "Trip not found.");
      const status = trip.get("status");
      const currentRevision = trip.get("revision");
      if (status === "CANCELLED" && currentRevision === expectedRevision + 1 && trip.get("cancellationReason") === reason) {
        return { id, revision: currentRevision, status: "CANCELLED" };
      }
      if (currentRevision !== expectedRevision) throw new HttpsError("aborted", "The trip changed.");
      if (!["DRAFT", "PUBLISHED", "BOOKING_CLOSED"].includes(status) || (status !== "DRAFT" && trip.get("departureAt") <= Date.now()) ||
          ["heldSeats", "confirmedOnlineSeats", "manualConfirmedSeats"].some(key => (trip.get(key) ?? 0) > 0)) {
        throw new HttpsError("failed-precondition", "This trip cannot be cancelled through the scheduling workflow.");
      }
      if (status !== "DRAFT") {
        const calendars = await transaction.getAll(...calendarRefs(trip.get("driverUid"), trip.get("plate"), trip.get("departureAt"), trip.get("reservedUntil")));
        const key = `${operatorId}/${id}`;
        for (const calendar of calendars) {
          const remaining = ((calendar.get("slots") ?? []) as Slot[]).filter(slot => slot.key !== key);
          if (remaining.length === 0) transaction.delete(calendar.ref);
          else transaction.set(calendar.ref, { slots: remaining });
        }
        const assignment = db.collection("operators").doc(operatorId).collection("driverAssignments").doc(trip.get("assignmentId"));
        transaction.delete(assignment.collection("scheduledTrips").doc(id));
        transaction.update(assignment, { scheduleUpdatedAt: FieldValue.serverTimestamp() });
      }
      transaction.update(ref, {
        status: "CANCELLED", revision: expectedRevision + 1, cancelledAt: FieldValue.serverTimestamp(),
        cancellationReason: reason, updatedAt: FieldValue.serverTimestamp(), updatedByUid: uid,
      });
      audit(transaction, uid, role, operatorId, id, "TRIP_CANCELLED", reason);
      return { id, revision: expectedRevision + 1, status: "CANCELLED" };
    });
  });

  const getOperatorTripManifest = onCall(callableOptions, async request => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const id = validateId(data.tripId, "tripId");
    const after = data.after == null ? null : validateId(data.after, "after");
    await consumeRateLimit(uid, "getOperatorTripManifest", 120);
    const ref = trips(operatorId).doc(id);
    return db.runTransaction(async transaction => {
      const assignmentId = await tripReader(transaction, uid, operatorId);
      const trip = await transaction.get(ref);
      if (!trip.exists) throw new HttpsError(assignmentId ? "permission-denied" : "not-found", "Trip not available.");
      if (assignmentId && (trip.get("assignmentId") !== assignmentId || trip.get("driverUid") !== uid ||
          !driverTripStatuses.has(trip.get("status")))) {
        throw new HttpsError("permission-denied", "This trip is outside your active assignment.");
      }
      if (trip.get("status") === "DRAFT") throw new HttpsError("failed-precondition", "A draft has no manifest.");
      const query = ref.collection("manualBookings").orderBy(FieldPath.documentId()).limit(26);
      const page = await transaction.get(after ? query.startAfter(after) : query);
      return {
        trip: {
          id, name: trip.get("routeName"), status: trip.get("status"), departureAt: trip.get("departureAt"),
          driverName: trip.get("driverName"), plate: trip.get("plate"), capacity: trip.get("capacity"),
          bookedSeats: (trip.get("confirmedOnlineSeats") ?? 0) + (trip.get("manualConfirmedSeats") ?? 0),
          availableSeats: trip.get("status") === "CANCELLED" ? 0 : trip.get("availableSeats") ?? 0,
        },
        passengers: page.docs.slice(0, 25)
          .filter(booking => !assignmentId || booking.get("status") !== "CANCELLED").map(booking => {
          const status = booking.get("status");
          return {
            id: booking.id, passengerName: booking.get("passengerName"),
            status, seats: booking.get("seats"),
            pickup: status === "CANCELLED" ? null : booking.get("pickup"),
            dropoff: status === "CANCELLED" ? null : booking.get("dropoff"),
          };
        }),
        next: page.size > 25 ? page.docs[24].id : null,
      };
    }, { readOnly: true });
  });

  return { listOperatorTrips, saveOperatorTripDraft, publishOperatorTrip, cancelOperatorTrip, getOperatorTripManifest };
}
