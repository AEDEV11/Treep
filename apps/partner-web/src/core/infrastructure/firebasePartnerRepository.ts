import { httpsCallable } from "firebase/functions";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import type {
  PartnerAccess,
  PartnerApplication,
  PartnerMembership,
  PartnerRepository,
} from "../application/PartnerRepository";

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

export class FirebasePartnerRepository implements PartnerRepository {
  constructor(private readonly firebase: TreepWebFirebaseServices) {}

  async call<T>(name: string, data: Record<string, unknown> = {}): Promise<T> {
    const result = await httpsCallable(this.firebase.functions, name, { limitedUseAppCheckTokens: true })(data);
    if (!isRecord(result.data)) throw new Error("The server returned an unexpected response.");
    return result.data as T;
  }

  ensureProfile(): Promise<unknown> {
    return this.call("ensureUserProfile");
  }

  async getAccess(): Promise<PartnerAccess> {
    const [requestResult, membershipsResult] = await Promise.all([
      this.call<Record<string, unknown>>("getMyVerificationRequest"),
      this.call<Record<string, unknown>>("getMyOperatorMemberships"),
    ]);
    const request = isRecord(requestResult.request) ? requestResult.request : null;
    const application: PartnerApplication | null = request ? {
      requestId: String(request.requestId ?? request.id ?? ""),
      partnerType: request.partnerType === "FLEET_OPERATOR" ? "FLEET_OPERATOR" : "INDEPENDENT_DRIVER",
      status: String(request.status ?? ""),
      reviewMessage: typeof request.reviewMessage === "string" ? request.reviewMessage : undefined,
    } : null;
    const rawMemberships = Array.isArray(membershipsResult.memberships)
      ? membershipsResult.memberships
      : [];
    const memberships = rawMemberships.filter(isRecord).map((item): PartnerMembership => ({
      operatorId: String(item.operatorId ?? ""),
      role: item.role === "ASSIGNED_DRIVER"
        ? "ASSIGNED_DRIVER"
        : item.role === "INDEPENDENT_DRIVER"
          ? "INDEPENDENT_DRIVER"
          : "OPERATOR_OWNER",
      status: item.status === "REVOKED" ? "REVOKED" : "ACTIVE",
      verificationStatus: String(item.verificationStatus ?? ""),
      partnerType: item.partnerType === "FLEET_OPERATOR" ? "FLEET_OPERATOR" : "INDEPENDENT_DRIVER",
      operatorName: String(item.operatorName ?? "Treep operation"),
      scopes: Array.isArray(item.scopes) ? item.scopes.filter((scope): scope is string => typeof scope === "string") : [],
    }));
    return { application, memberships };
  }
}
