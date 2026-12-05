import { createHash } from "node:crypto";
import { FieldPath, FieldValue, type DocumentSnapshot, type Firestore, type Transaction } from "firebase-admin/firestore";
import { HttpsError, onCall, type CallableOptions, type CallableRequest } from "firebase-functions/v2/https";

type Dependencies = {
  db: Firestore;
  callableOptions: CallableOptions;
  requiredUid: (request: CallableRequest<unknown>) => string;
  record: (value: unknown) => Record<string, unknown>;
  validateId: (value: unknown, field: string) => string;
  stringValue: (value: unknown, field: string, max: number, required?: boolean) => string;
  consumeRateLimit: (uid: string, operation: string, limit: number) => Promise<void>;
  requireFleetAccess: (transaction: Transaction, uid: string, operatorId: string) => Promise<{ role: string }>;
};

export function createManualBookingCallables({
  db, callableOptions, requiredUid, record, validateId, stringValue, consumeRateLimit, requireFleetAccess,
}: Dependencies) {
  function tripFor(operatorId: string, tripId: string) {
    return db.collection("operators").doc(operatorId).collection("trips").doc(tripId);
  }

  function integer(value: unknown, name: string, minimum: number): number {
    if (typeof value !== "number" || !Number.isSafeInteger(value) || value < minimum) {
      throw new HttpsError("invalid-argument", `Invalid ${name}.`);
    }
    return value;
  }

  function audit(transaction: Transaction, uid: string, role: string, operatorId: string, tripId: string, id: string, action: string) {
    transaction.create(db.collection("auditLogs").doc(), {
      actorUid: uid, actorRole: role, operatorId, tripId, targetId: id,
      targetType: "manualBooking", action, eventAt: FieldValue.serverTimestamp(), source: "PHASE3_OPERATIONS",
    });
  }

  function adjustSeats(trip: DocumentSnapshot, delta: number) {
    const departureAt = trip.get("departureAt");
    if (!["PUBLISHED", "BOOKING_CLOSED"].includes(trip.get("status")) ||
        !Number.isSafeInteger(departureAt) || departureAt <= Date.now()) {
      throw new HttpsError("failed-precondition", "Manual bookings require a scheduled trip before departure.");
    }
    const [capacity, available, held, online, manual] = [
      "capacity", "availableSeats", "heldSeats", "confirmedOnlineSeats", "manualConfirmedSeats",
    ].map(key => trip.get(key));
    if (![capacity, available, held, online, manual].every(value => Number.isSafeInteger(value) && value >= 0) ||
        capacity !== available + held + online + manual) {
      throw new HttpsError("failed-precondition", "Trip inventory is inconsistent.");
    }
    if (delta > available) throw new HttpsError("resource-exhausted", "There are not enough available seats.");
    if (manual + delta < 0) throw new HttpsError("failed-precondition", "The booking exceeds the allocated seats.");
    return { availableSeats: available - delta, manualConfirmedSeats: manual + delta, inventoryUpdatedAt: FieldValue.serverTimestamp() };
  }

  const listOperatorManualBookings = onCall(callableOptions, async request => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const tripId = validateId(data.tripId, "tripId");
    const after = data.after == null ? null : validateId(data.after, "after");
    await consumeRateLimit(uid, "listOperatorManualBookings", 120);
    const ref = tripFor(operatorId, tripId);
    return db.runTransaction(async transaction => {
      await requireFleetAccess(transaction, uid, operatorId);
      const trip = await transaction.get(ref);
      if (!trip.exists) throw new HttpsError("not-found", "Trip not found.");
      const query = ref.collection("manualBookings").orderBy(FieldPath.documentId()).limit(26);
      const page = await transaction.get(after ? query.startAfter(after) : query);
      const route = trip.get("routeSnapshot");
      return {
        trip: {
          name: trip.get("routeName"), status: trip.get("status"), departureAt: trip.get("departureAt"),
          availableSeats: trip.get("availableSeats") ?? 0, capacity: trip.get("capacity"),
          stops: route?.stops ?? [], fares: route?.fares ?? [],
        },
        bookings: page.docs.slice(0, 25).map(booking => ({
          id: booking.id, passengerName: booking.get("passengerName"), contact: booking.get("contact"),
          pickup: booking.get("pickup"), dropoff: booking.get("dropoff"), from: booking.get("from"),
          to: booking.get("to"), seats: booking.get("seats"), totalFareCentavos: booking.get("totalFareCentavos"),
          status: booking.get("status"), revision: booking.get("revision"),
        })),
        next: page.size > 25 ? page.docs[24].id : null,
      };
    }, { readOnly: true });
  });

  const saveOperatorManualBooking = onCall(callableOptions, async request => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const tripId = validateId(data.tripId, "tripId");
    const id = validateId(data.bookingId, "bookingId");
    const expectedRevision = integer(data.expectedRevision, "booking revision", 0);
    const seats = integer(data.seats, "seat count", 1);
    const from = integer(data.from, "pickup stop", 0);
    const to = integer(data.to, "drop-off stop", from + 1);
    const passengerName = stringValue(data.passengerName, "passenger name", 100);
    const contact = stringValue(data.contact, "contact", 32, false).replace(/[ ()-]/g, "");
    if (contact && !/^\+?\d{7,15}$/.test(contact)) throw new HttpsError("invalid-argument", "Invalid contact number.");
    const pickup = stringValue(data.pickup, "pickup", 200);
    const dropoff = stringValue(data.dropoff, "drop-off", 200);
    const input = { passengerName, contact, pickup, dropoff, from, to, seats };
    const fingerprint = createHash("sha256").update(JSON.stringify(input)).digest("hex");
    const identity = passengerName.normalize("NFKC").toLocaleLowerCase("en").replace(/\s+/g, " ");
    const canonicalContact = contact.replace(/^(?:\+?63|0)(?=9\d{9}$)/, "+63");
    const key = createHash("sha256").update(JSON.stringify([operatorId, tripId, identity, canonicalContact])).digest("hex");
    await consumeRateLimit(uid, "saveOperatorManualBooking", 90);
    const ref = tripFor(operatorId, tripId);
    const booking = ref.collection("manualBookings").doc(id);
    const passenger = ref.collection("manualPassengerKeys").doc(key);
    return db.runTransaction(async transaction => {
      const { role } = await requireFleetAccess(transaction, uid, operatorId);
      const [trip, current, duplicate] = await transaction.getAll(ref, booking, passenger);
      if (!trip.exists) throw new HttpsError("not-found", "Trip not found.");
      const revision = current.get("revision") ?? 0;
      if (current.exists && current.get("status") !== "CONFIRMED") {
        throw new HttpsError("failed-precondition", "This booking was cancelled.");
      }
      if (revision !== expectedRevision) {
        if (revision === expectedRevision + 1 && current.get("requestFingerprint") === fingerprint) {
          return { id, revision, status: "CONFIRMED" };
        }
        throw new HttpsError(expectedRevision === 0 ? "already-exists" : "aborted", "The booking changed.");
      }
      if (duplicate.exists && duplicate.get("bookingId") !== id) {
        throw new HttpsError("already-exists", "This passenger already has a manual booking on the trip.");
      }
      if (current.exists && (current.get("from") !== from || current.get("to") !== to)) {
        throw new HttpsError("failed-precondition", "Cancel and rebook to change the fare pair.");
      }
      const route = trip.get("routeSnapshot");
      const fare = route?.fares?.find((pair: { from: number; to: number }) => pair.from === from && pair.to === to);
      const totalFareCentavos = fare?.centavos * seats;
      if (!fare || !Number.isSafeInteger(fare.centavos) || fare.centavos < 0 || !Number.isSafeInteger(totalFareCentavos)) {
        throw new HttpsError("invalid-argument", "Choose a supported fare pair and valid seat count.");
      }
      const previousSeats = current.get("seats") ?? 0;
      const inventory = adjustSeats(trip, seats - previousSeats);
      const previousKey = current.get("passengerKey");
      if (previousKey && previousKey !== key) transaction.delete(ref.collection("manualPassengerKeys").doc(previousKey));
      transaction.set(passenger, { bookingId: id });
      transaction.update(ref, inventory);
      const fields = {
        ...input, tripId, status: "CONFIRMED", source: "MANUAL", paymentStatus: "NOT_APPLICABLE",
        farePerSeatCentavos: fare.centavos, totalFareCentavos, platformFeeCentavos: 0,
        passengerKey: key, requestFingerprint: fingerprint, revision: revision + 1,
        updatedByUid: uid, updatedAt: FieldValue.serverTimestamp(),
      };
      if (current.exists) transaction.update(booking, fields);
      else transaction.create(booking, { ...fields, createdAt: FieldValue.serverTimestamp() });
      audit(transaction, uid, role, operatorId, tripId, id, current.exists ? "MANUAL_BOOKING_UPDATED" : "MANUAL_BOOKING_CREATED");
      return { id, revision: fields.revision, status: fields.status };
    });
  });

  const cancelOperatorManualBooking = onCall(callableOptions, async request => {
    const uid = requiredUid(request);
    const data = record(request.data);
    const operatorId = validateId(data.operatorId, "operatorId");
    const tripId = validateId(data.tripId, "tripId");
    const id = validateId(data.bookingId, "bookingId");
    const expectedRevision = integer(data.expectedRevision, "booking revision", 1);
    await consumeRateLimit(uid, "cancelOperatorManualBooking", 90);
    const ref = tripFor(operatorId, tripId);
    const booking = ref.collection("manualBookings").doc(id);
    return db.runTransaction(async transaction => {
      const { role } = await requireFleetAccess(transaction, uid, operatorId);
      const [trip, current] = await transaction.getAll(ref, booking);
      if (!trip.exists || !current.exists) throw new HttpsError("not-found", "Booking not found.");
      const revision = current.get("revision");
      if (current.get("status") === "CANCELLED" && revision === expectedRevision + 1) {
        return { id, revision, status: "CANCELLED" };
      }
      if (revision !== expectedRevision) throw new HttpsError("aborted", "The booking changed.");
      if (current.get("status") !== "CONFIRMED") throw new HttpsError("failed-precondition", "Cancel a confirmed booking.");
      transaction.update(ref, adjustSeats(trip, -current.get("seats")));
      transaction.delete(ref.collection("manualPassengerKeys").doc(current.get("passengerKey")));
      transaction.update(booking, {
        status: "CANCELLED", revision: revision + 1, cancelledAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(), updatedByUid: uid,
      });
      audit(transaction, uid, role, operatorId, tripId, id, "MANUAL_BOOKING_CANCELLED");
      return { id, revision: revision + 1, status: "CANCELLED" };
    });
  });

  return { listOperatorManualBookings, saveOperatorManualBooking, cancelOperatorManualBooking };
}
