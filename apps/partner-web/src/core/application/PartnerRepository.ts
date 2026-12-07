export interface PartnerProfile {
  uid: string;
  displayName: string;
  email: string | null;
  phoneNumber: string | null;
  preferredLanguage: "en" | "fil";
  profileCompleted: boolean;
  accountStatus: string;
}

export interface PartnerMembership {
  operatorId: string;
  role: "OPERATOR_OWNER" | "INDEPENDENT_DRIVER" | "ASSIGNED_DRIVER";
  status: "ACTIVE" | "REVOKED";
  verificationStatus: string;
  partnerType: "INDEPENDENT_DRIVER" | "FLEET_OPERATOR";
  operatorName: string;
  scopes: string[];
}

export interface PartnerApplication {
  requestId: string;
  partnerType: "INDEPENDENT_DRIVER" | "FLEET_OPERATOR";
  status: string;
  reviewMessage?: string;
}

export interface PartnerAccess {
  application: PartnerApplication | null;
  memberships: PartnerMembership[];
}

export interface PartnerRepository {
  ensureProfile(): Promise<unknown>;
  getAccess(): Promise<PartnerAccess>;
  call<T>(name: string, data?: Record<string, unknown>): Promise<T>;
}
