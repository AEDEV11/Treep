export type PlatformRole = "SUPER_ADMIN" | "VERIFICATION_STAFF" | "SUPPORT_STAFF";
export type Status = "DRAFT" | "SUBMITTED" | "UNDER_REVIEW" | "ADDITIONAL_INFORMATION_REQUIRED" | "APPROVED" | "REJECTED" | "SUSPENDED" | "EXPIRED";

export type RequestRow = {
  requestId: string;
  applicantUid: string;
  applicantName: string;
  applicantEmail: string | null;
  applicantPhone: string | null;
  partnerType: "INDEPENDENT_DRIVER" | "FLEET_OPERATOR";
  status: Status;
  submittedAt: number | null;
  updatedAt: number | null;
  assignedReviewerUid: string | null;
  documentCount: number;
};

export type VerificationDetail = {
  request: {
    requestId: string;
    applicantUid: string;
    applicantName: string;
    applicantEmail: string | null;
    applicantPhone: string | null;
    partnerType: string;
    status: Status;
    revision: number;
    requiredDocuments: string[];
    onboardingData: Record<string, string | boolean | null>;
    assignedReviewerUid: string | null;
    decisionReason: string | null;
    additionalInformation: string | null;
    submittedAt: number | null;
    documentCount: number;
  };
  applicantProfile: Record<string, string | boolean | null> | null;
  documents: Array<{
    documentId: string;
    category: string;
    status: string;
    contentType: string;
    sizeBytes: number;
    storagePath: string;
    revision: number;
    malwareScanStatus: string;
    createdAt: number | null;
  }>;
  events: Array<{
    action: string;
    actorUid: string;
    fromStatus: string | null;
    toStatus: string | null;
    reason: string | null;
    createdAt: number | null;
  }>;
};

export type DashboardCounts = Partial<Record<Status, number>>;

export type AdminFilters = {
  status: "ALL" | Status;
  partnerType: "ALL" | "INDEPENDENT_DRIVER" | "FLEET_OPERATOR";
  search: string;
  submittedAfter: string;
  submittedBefore: string;
};

export type ReviewIntent = { action: string; label: string; reason: string };
