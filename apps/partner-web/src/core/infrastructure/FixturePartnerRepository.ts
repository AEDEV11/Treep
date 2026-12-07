import type {
  PartnerAccess,
  PartnerPolicy,
  PartnerRepository,
} from "../application/PartnerRepository";

export type FixtureRole =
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
    if (this.role === "APPLICANT") {
      return {
        application: {
          requestId: "fixture-verification",
          partnerType: "INDEPENDENT_DRIVER",
          status: "PENDING_REVIEW",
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
          { label: "Coaster 01", plate: "NFC 101", seatCapacity: 28, status: "ACTIVE", revision: 1 },
        ],
      },
      listOperatorDrivers: {
        drivers: [
          { displayName: "Fixture Driver", uid: "fixture-driver", status: "ACTIVE", eligible: true, revision: 1 },
        ],
      },
      listOperatorDriverAssignments: {
        assignments: [
          { driverName: "Fixture Driver", plate: "NFC 101", status: "ACTIVE", revision: 1 },
        ],
      },
      listOperatorRoutes: {
        routes: [
          { name: "Naga - Legazpi", status: "ACTIVE", revision: 1 },
        ],
      },
      listOperatorTrips: {
        trips: [
          { id: "fixture-trip", routeName: "Naga - Legazpi", driverName: "Fixture Driver", plate: "NFC 101", departureAt: "2026-12-08 08:00", status: "DRAFT", revision: 1 },
        ],
      },
      listRouteLocalities: { localities: ["Naga", "Legazpi", "Iriga"] },
      listOperatorManualBookings: { bookings: [] },
      getOperatorTripManifest: { passengers: [] },
    };
    if (name in result) return result[name] as T;
    return {} as T;
  }
}
