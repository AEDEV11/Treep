import type {
  PartnerAccess,
  PartnerPolicy,
  PartnerRepository,
} from "../application/PartnerRepository";

export type FixtureRole =
  | "NEW_APPLICANT"
  | "APPLICANT"
  | "INDEPENDENT"
  | "FLEET"
  | "ASSIGNED"
  | "APPROVED_OWNER"
  | "SUSPENDED"
  | "REVOKED";

export class FixturePartnerRepository implements PartnerRepository {
  constructor(private readonly role: FixtureRole) {}

  async ensureProfile(): Promise<unknown> {
    return { profileCompleted: true };
  }

  async getPolicy(): Promise<PartnerPolicy> {
    return {
      termsVersion: "fixture-terms-v1",
      privacyVersion: "fixture-privacy-v1",
      termsTitle: "Fixture terms",
      termsText: "Development fixture policy only.",
      privacyTitle: "Fixture privacy",
      privacyText: "No live or passenger data is used.",
      policyState: "accepted",
    };
  }

  async getAccess(): Promise<PartnerAccess> {
    if (this.role === "NEW_APPLICANT") {
      return { application: null, memberships: [] };
    }

    if (this.role === "APPLICANT") {
      return {
        application: {
          requestId: "fixture-verification",
          partnerType: "INDEPENDENT_DRIVER",
          status: "DRAFT",
          revision: 1,
          requiredDocuments: ["government-id", "vehicle-or-registration"],
          onboardingData: { legalName: "Fixture Applicant" },
          documents: [
            { documentId: "fixture-document", category: "government-id", revision: 1, status: "UPLOADED" },
          ],
        },
        memberships: [],
      };
    }

    const independent = this.role === "INDEPENDENT";
    const assigned = this.role === "ASSIGNED";
    const suspended = this.role === "SUSPENDED";
    const revoked = this.role === "REVOKED";
    return {
      application: {
        requestId: "fixture-verification",
        partnerType: independent ? "INDEPENDENT_DRIVER" : "FLEET_OPERATOR",
        status: suspended || revoked ? "SUSPENDED" : "APPROVED",
        revision: 1,
        requiredDocuments: [],
        onboardingData: { legalName: "Fixture Partner" },
        documents: [],
      },
      memberships: [{
        operatorId: "fixture-operator",
        role: assigned ? "ASSIGNED_DRIVER" : independent ? "INDEPENDENT_DRIVER" : "OPERATOR_OWNER",
        status: revoked ? "REVOKED" : "ACTIVE",
        verificationStatus: suspended ? "SUSPENDED" : "APPROVED",
        partnerType: independent ? "INDEPENDENT_DRIVER" : "FLEET_OPERATOR",
        operatorName: "Fixture Transport Cooperative",
        scopes: assigned ? ["trip:view", "manifest:view"] : ["operations:manage"],
      }],
    };
  }

  async uploadVerificationDocument(): Promise<void> {
    return;
  }

  async call<T>(name: string): Promise<T> {
    const assigned = this.role === "ASSIGNED";
    if (assigned && ![
      "listOperatorTrips",
      "getOperatorTripManifest",
      "updateUserProfile",
      "updateNotificationPreferences",
      "requestAccountDeletion",
    ].includes(name)) {
      throw new Error(`The assigned-driver fixture does not allow ${name}.`);
    }

    const fixtureTripStatus = assigned ? "PUBLISHED" : "DRAFT";
    const result: Record<string, unknown> = {
      getOperatorOperationsDashboard: {
        registeredVehicles: 3,
        activeDrivers: 2,
        activeRoutes: 2,
        scheduledTrips: 4,
        publishedTrips: 1,
        passengerBookings: 8,
        availableSeats: 26,
        hasTurnaround: true,
      },
      listOperatorVehicles: {
        vehicles: [
          { id: "fixture-vehicle", label: "Coaster 01", plate: "NFC101", seatCapacity: 28, status: "ACTIVE", revision: 1, assigned: true },
        ],
      },
      listOperatorDrivers: {
        drivers: [
          { displayName: "Fixture Driver", uid: "fixture-driver", status: "ACTIVE", eligible: true, revision: 1 },
        ],
      },
      listOperatorDriverAssignments: {
        assignments: [
          { id: "fixture-assignment", driverUid: "fixture-driver", driverName: "Fixture Driver", plate: "NFC101", status: "ACTIVE", revision: 1 },
        ],
      },
      listOperatorRoutes: {
        routes: [
          {
            id: "fixture-route",
            name: "Naga - Legazpi",
            stops: [
              { localityId: "naga", label: "Naga", localityName: "Naga" },
              { localityId: "legazpi", label: "Legazpi", localityName: "Legazpi" },
            ],
            fares: [{ from: 0, to: 1, centavos: 25000 }],
            status: "ACTIVE",
            revision: 1,
          },
        ],
      },
      listOperatorTrips: {
        trips: [
          {
            id: "fixture-trip",
            routeId: "fixture-route",
            routeName: "Naga - Legazpi",
            routeRevision: 1,
            assignmentId: "fixture-assignment",
            driverName: "Fixture Driver",
            plate: "NFC101",
            departureAt: "2026-12-08T08:00:00+08:00",
            arrivalAt: "2026-12-08T11:00:00+08:00",
            cutoffAt: "2026-12-08T07:00:00+08:00",
            capacity: 28,
            status: fixtureTripStatus,
            revision: 1,
          },
        ],
      },
      listRouteLocalities: {
        localities: [
          { id: "naga", name: "Naga" },
          { id: "legazpi", name: "Legazpi" },
          { id: "iriga", name: "Iriga" },
        ],
        next: null,
      },
      listOperatorManualBookings: {
        trip: { name: "Naga - Legazpi", status: fixtureTripStatus, departureAt: "2026-12-08T08:00:00+08:00", availableSeats: 28, capacity: 28, stops: [], fares: [] },
        bookings: [],
        next: null,
      },
      getOperatorTripManifest: {
        trip: { id: "fixture-trip", name: "Naga - Legazpi", status: "PUBLISHED", departureAt: "2026-12-08T08:00:00+08:00", driverName: "Fixture Driver", plate: "NFC101", capacity: 28, bookedSeats: 0, availableSeats: 28 },
        passengers: [],
        next: null,
      },
    };
    if (name in result) return result[name] as T;
    return {} as T;
  }
}
