import { useState, type FormEvent } from "react";
import { Check, ChevronRight, FileText, ShieldCheck, Upload } from "lucide-react";
import type {
  PartnerApplication,
  PartnerPolicy,
  PartnerRepository,
} from "../../core/application/PartnerRepository";

type Props = {
  uid: string;
  displayName: string;
  phoneNumber: string | null;
  email: string | null;
  application: PartnerApplication | null;
  policy: PartnerPolicy | null;
  repository: PartnerRepository;
  onRefresh: () => Promise<void>;
};

export function OnboardingWorkspace({
  uid,
  displayName,
  phoneNumber,
  email,
  application,
  policy,
  repository,
  onRefresh,
}: Props) {
  const [name, setName] = useState(displayName);
  const [accepted, setAccepted] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [legalName, setLegalName] = useState(String(application?.onboardingData.legalName ?? ""));
  const [addressLine, setAddressLine] = useState(String(application?.onboardingData.addressLine ?? ""));
  const [barangay, setBarangay] = useState(String(application?.onboardingData.barangay ?? ""));
  const [city, setCity] = useState(String(application?.onboardingData.cityOrMunicipality ?? ""));
  const [province, setProvince] = useState(String(application?.onboardingData.province ?? ""));
  const [operatorName, setOperatorName] = useState(String(application?.onboardingData.operatorName ?? ""));
  const [operatorContactName, setOperatorContactName] = useState(String(application?.onboardingData.operatorContactName ?? ""));
  const [operatingAddress, setOperatingAddress] = useState(String(application?.onboardingData.operatingAddress ?? ""));
  const [declaration, setDeclaration] = useState(Boolean(application?.onboardingData.declarationAccepted));
  const [invitation, setInvitation] = useState("");

  async function completeProfile(event: FormEvent) {
    event.preventDefault();
    if (!policy || !name.trim()) return;
    setBusy(true);
    setError(null);
    try {
      await repository.call("updateUserProfile", {
        displayName: name.trim(),
        preferredLanguage: "en",
      });
      await repository.call("recordUserConsent", {
        termsVersion: policy.termsVersion,
        privacyVersion: policy.privacyVersion,
      });
      setAccepted(true);
      setMessage("Profile and policy acceptance saved.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "Your profile could not be saved.");
    } finally {
      setBusy(false);
    }
  }

  async function createDraft(partnerType: "INDEPENDENT_DRIVER" | "FLEET_OPERATOR") {
    setBusy(true);
    setError(null);
    try {
      await repository.call("createVerificationDraft", {
        partnerType,
        idempotencyKey: crypto.randomUUID(),
      });
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The verification draft could not be created.");
    } finally {
      setBusy(false);
    }
  }

  async function acceptInvitation() {
    if (!invitation.trim()) return;
    setBusy(true);
    setError(null);
    try {
      await repository.call("acceptOperatorInvitation", { token: invitation.trim() });
      setInvitation("");
      setMessage("Invitation accepted.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The invitation could not be accepted.");
    } finally {
      setBusy(false);
    }
  }

  async function saveDraft(event: FormEvent) {
    event.preventDefault();
    if (!application) return;
    setBusy(true);
    setError(null);
    try {
      const onboarding: Record<string, unknown> = {
        legalName,
        email,
        phoneNumber,
        addressLine,
        barangay,
        cityOrMunicipality: city,
        province,
        declarationAccepted: declaration,
      };
      if (application.partnerType === "FLEET_OPERATOR") {
        Object.assign(onboarding, {
          operatorName,
          operatorContactName,
          operatorContactPhone: phoneNumber,
          operatorContactEmail: email,
          operatingAddress,
        });
      }
      await repository.call("updateVerificationDraft", {
        requestId: application.requestId,
        onboarding,
        startResubmission: application.status === "ADDITIONAL_INFORMATION_REQUIRED",
      });
      setMessage("Application details saved.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "Application details could not be saved.");
    } finally {
      setBusy(false);
    }
  }

  async function uploadDocument(category: string, file: File | undefined) {
    if (!application || !file) return;
    setBusy(true);
    setError(null);
    try {
      const documentId = crypto.randomUUID();
      const fileId = crypto.randomUUID();
      await repository.uploadVerificationDocument({
        uid,
        requestId: application.requestId,
        documentId,
        fileId,
        category,
        file,
      });
      await repository.call("registerVerificationDocument", {
        requestId: application.requestId,
        documentId,
        fileId,
        category,
      });
      setMessage("Document uploaded and registered.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The document could not be uploaded.");
    } finally {
      setBusy(false);
    }
  }

  async function submitApplication() {
    if (!application) return;
    setBusy(true);
    setError(null);
    try {
      await repository.call("submitVerification", {
        requestId: application.requestId,
        declarationAccepted: true,
      });
      setMessage("Application submitted for verification.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The application could not be submitted.");
    } finally {
      setBusy(false);
    }
  }

  if (!application) {
    return (
      <section className="onboarding-workspace">
        <div className="onboarding-progress" aria-label="Setup progress">
          <span className="active"><b>1</b> Account</span>
          <span><b>2</b> Role</span>
          <span><b>3</b> Verification</span>
        </div>
        {error && <div className="alert alert--error" role="alert">{error}</div>}
        {message && <div className="alert alert--success" role="status">{message}</div>}
        <form className="guided-form" onSubmit={completeProfile}>
          <h2>Complete your account</h2>
          <p>Use the name and language that you want shown in your Partner workspace.</p>
          <div className="form-grid">
            <label>Display name<input required value={name} onChange={(event) => setName(event.target.value)} /></label>
            <label>Verified phone<input value={phoneNumber ?? ""} readOnly /></label>
            <label>Email<input value={email ?? ""} readOnly /></label>
          </div>
          {policy && (
            <details className="policy-details">
              <summary>{policy.termsTitle} and {policy.privacyTitle}</summary>
              <h3>{policy.termsTitle}</h3><p>{policy.termsText}</p>
              <h3>{policy.privacyTitle}</h3><p>{policy.privacyText}</p>
              <label className="check-label"><input type="checkbox" checked={accepted} onChange={(event) => setAccepted(event.target.checked)} /> I accept the current Terms and Privacy notice.</label>
            </details>
          )}
          <button className="button button--primary" type="submit" disabled={busy || !policy || (!accepted && policy?.termsVersion !== "")}>
            Save account setup
          </button>
        </form>
        {accepted && (
          <div>
            <h2>Choose how you operate</h2>
            <div className="role-grid">
              <button className="role-card" type="button" disabled={busy} onClick={() => void createDraft("INDEPENDENT_DRIVER")}><ShieldCheck aria-hidden="true" /><strong>Independent driver</strong><span>I operate my own vehicle</span><ChevronRight aria-hidden="true" /></button>
              <button className="role-card" type="button" disabled={busy} onClick={() => void createDraft("FLEET_OPERATOR")}><Upload aria-hidden="true" /><strong>Fleet or operator</strong><span>I manage vehicles and drivers</span><ChevronRight aria-hidden="true" /></button>
            </div>
            <div className="invitation-card">
              <label htmlFor="invitation-token">Assigned driver invitation</label>
              <div className="invitation-row">
                <input id="invitation-token" value={invitation} onChange={(event) => setInvitation(event.target.value)} placeholder="Paste the invitation token" />
                <button className="button button--secondary" type="button" disabled={busy || !invitation.trim()} onClick={() => void acceptInvitation()}>Accept invitation</button>
              </div>
            </div>
          </div>
        )}
      </section>
    );
  }

  const waiting = ["SUBMITTED", "UNDER_REVIEW", "APPROVED", "REJECTED", "ADDITIONAL_INFORMATION_REQUIRED"].includes(application.status);
  if (waiting) {
    return (
      <section className="onboarding-workspace">
        <div className="progress-card">
          <Check aria-hidden="true" />
          <div>
            <strong>{application.status.replaceAll("_", " ")}</strong>
            <p>{application.status === "APPROVED" ? "Your account is ready. Refresh to enter the operations workspace." : application.additionalInformation ? String(application.additionalInformation) : "Returning will restore your latest verification status."}</p>
          </div>
        </div>
      </section>
    );
  }

  const uploaded = new Set(application.documents.map((document) => document.category));
  return (
    <section className="onboarding-workspace">
      <div className="onboarding-progress" aria-label="Verification progress">
        <span className="done"><b><Check aria-hidden="true" /></b> Account</span>
        <span className="active"><b>2</b> Details</span>
        <span><b>3</b> Documents</span>
      </div>
      {error && <div className="alert alert--error" role="alert">{error}</div>}
      {message && <div className="alert alert--success" role="status">{message}</div>}
      <form className="guided-form" onSubmit={saveDraft}>
        <h2>Verify your Partner details</h2>
        <div className="form-grid">
          <label>Legal name<input required value={legalName} onChange={(event) => setLegalName(event.target.value)} /></label>
          <label>Address<input required value={addressLine} onChange={(event) => setAddressLine(event.target.value)} /></label>
          <label>Barangay<input required value={barangay} onChange={(event) => setBarangay(event.target.value)} /></label>
          <label>City or municipality<input required value={city} onChange={(event) => setCity(event.target.value)} /></label>
          <label>Province<input required value={province} onChange={(event) => setProvince(event.target.value)} /></label>
          {application.partnerType === "FLEET_OPERATOR" && <>
            <label>Operator name<input required value={operatorName} onChange={(event) => setOperatorName(event.target.value)} /></label>
            <label>Operator contact name<input required value={operatorContactName} onChange={(event) => setOperatorContactName(event.target.value)} /></label>
            <label>Operating address<input required value={operatingAddress} onChange={(event) => setOperatingAddress(event.target.value)} /></label>
          </>}
        </div>
        <label className="check-label"><input type="checkbox" checked={declaration} onChange={(event) => setDeclaration(event.target.checked)} /> I confirm this information is accurate and I am authorized to apply.</label>
        <button className="button button--primary" type="submit" disabled={busy}>Save details</button>
      </form>
      <div className="guided-form">
        <h2>Upload verification documents</h2>
        {application.requiredDocuments.map((category) => (
          <div className="document-row" key={category}>
            <FileText aria-hidden="true" />
            <div><strong>{category.replaceAll("_", " ")}</strong><span>{uploaded.has(category) ? "Uploaded" : "Required"}</span></div>
            <label className="button button--secondary">Choose file
              <input type="file" accept="image/jpeg,image/png,application/pdf" disabled={busy} onChange={(event) => void uploadDocument(category, event.target.files?.[0])} />
            </label>
          </div>
        ))}
      </div>
      <button className="button button--primary" type="button" disabled={busy || application.requiredDocuments.some((category) => !uploaded.has(category)) || !declaration} onClick={() => void submitApplication()}>Submit for verification</button>
    </section>
  );
}
