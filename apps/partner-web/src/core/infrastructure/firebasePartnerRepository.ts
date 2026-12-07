import { httpsCallable } from "firebase/functions";
import { ref, uploadBytes } from "firebase/storage";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import type {
  PartnerAccess,
  PartnerApplication,
  PartnerMembership,
  PartnerPolicy,
  PartnerRepository,
} from "../application/PartnerRepository";
import { callableErrorMessage } from "../domain/partnerRules";

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

export class FirebasePartnerRepository implements PartnerRepository {
  constructor(private readonly firebase: TreepWebFirebaseServices) {}

  async call<T>(name: string, data: Record<string, unknown> = {}): Promise<T> {
    try {
      const result = await httpsCallable(this.firebase.functions, name, { limitedUseAppCheckTokens: true })(data);
      if (!isRecord(result.data)) throw new Error("The server returned an unexpected response.");
      return result.data as T;
    } catch (error) {
      throw new Error(callableErrorMessage(error, "The server could not complete this request."));
    }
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
      additionalInformation: typeof request.additionalInformation === "string" ? request.additionalInformation : undefined,
      revision: typeof request.revision === "number" ? request.revision : 1,
      requiredDocuments: Array.isArray(request.requiredDocuments)
        ? request.requiredDocuments.filter((item): item is string => typeof item === "string")
        : [],
      onboardingData: isRecord(request.onboardingData) ? request.onboardingData : {},
      documents: Array.isArray(requestResult.documents)
        ? requestResult.documents.filter(isRecord).map((document) => ({
            documentId: String(document.documentId ?? ""),
            category: String(document.category ?? ""),
            revision: typeof document.revision === "number" ? document.revision : 1,
            status: String(document.status ?? ""),
          }))
        : [],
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

  async getPolicy(): Promise<PartnerPolicy> {
    const policy = await this.call<Record<string, unknown>>("getPolicyDocuments");
    return {
      termsVersion: String(policy.termsVersion ?? ""),
      privacyVersion: String(policy.privacyVersion ?? ""),
      termsTitle: String(policy.termsTitle ?? "Terms of use"),
      termsText: String(policy.termsText ?? ""),
      privacyTitle: String(policy.privacyTitle ?? "Privacy notice"),
      privacyText: String(policy.privacyText ?? ""),
      policyState: String(policy.policyState ?? ""),
    };
  }

  async uploadVerificationDocument(params: {
    uid: string;
    requestId: string;
    documentId: string;
    fileId: string;
    category: string;
    file: Blob;
  }): Promise<void> {
    const storageRef = ref(
      this.firebase.storage,
      `verification/${params.uid}/${params.requestId}/${params.documentId}/${params.fileId}`,
    );
    await uploadBytes(storageRef, params.file, {
      contentType: params.file.type,
      customMetadata: { category: params.category },
    });
  }
}
