import { useEffect, useRef, useState, type FormEvent } from "react";
import { Check, ChevronLeft, ChevronRight, FileText, ShieldCheck, Upload } from "lucide-react";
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

type JourneyStep = "details" | "documents" | "review";
type UploadStatus = {
  phase: "uploading" | "registering" | "success" | "error";
  message: string;
};

function hasValue(value: unknown) {
  return typeof value === "string" && value.trim().length > 0;
}

function hasSavedDetails(application: PartnerApplication) {
  const data = application.onboardingData;
  const commonDetails = [
    data.legalName,
    data.addressLine,
    data.barangay,
    data.cityOrMunicipality,
    data.province,
  ].every(hasValue);
  return commonDetails
    && (application.partnerType !== "FLEET_OPERATOR"
      || [data.operatorName, data.operatorContactName, data.operatingAddress].every(hasValue));
}

function firstJourneyStep(application: PartnerApplication): JourneyStep {
  if (application.status === "ADDITIONAL_INFORMATION_REQUIRED" || !hasSavedDetails(application)) return "details";
  const uploaded = new Set(application.documents.map((document) => document.category));
  return application.requiredDocuments.every((category) => uploaded.has(category)) ? "review" : "documents";
}

function humanizeDocumentCategory(category: string) {
  const knownNames: Record<string, string> = {
    "government-id": "Government-issued ID",
    government_id: "Government-issued ID",
    drivers_license: "Driver’s license",
    "drivers-license": "Driver’s license",
    vehicle_registration: "Vehicle registration",
    "vehicle-or-registration": "Vehicle registration or vehicle proof",
    authority_to_operate: "Authority to operate",
    insurance: "Vehicle insurance",
    business_registration: "Business registration",
  };
  return knownNames[category.toLowerCase()]
    ?? category.replaceAll(/[_-]+/g, " ").replace(/\b\w/g, (letter) => letter.toUpperCase());
}

function StepProgress({
  labels,
  current,
}: {
  labels: string[];
  current: number;
}) {
  return (
    <nav className="onboarding-progress-nav" aria-label="Onboarding progress">
      <ol className="onboarding-progress">
        {labels.map((label, index) => {
          const step = index + 1;
          const complete = step < current;
          return (
            <li
              className={complete ? "onboarding-step onboarding-step--complete" : "onboarding-step"}
              aria-current={step === current ? "step" : undefined}
              key={label}
            >
              <span className="onboarding-step-number">
                {complete ? <Check aria-hidden="true" /> : step}
              </span>
              <span>{label}</span>
            </li>
          );
        })}
      </ol>
    </nav>
  );
}

function statusMessage(application: PartnerApplication) {
  if (application.status === "SUBMITTED") return "Your application has been submitted and is waiting for review.";
  if (application.status === "UNDER_REVIEW") return "Your application is being reviewed. We’ll show an update here when its status changes.";
  if (application.status === "APPROVED") return "Your verification is approved. Refresh your workspace to continue when your membership is ready.";
  if (application.status === "REJECTED") return application.reviewMessage || "Your application was not approved. Contact Treep support if you need help.";
  if (application.status === "SUSPENDED") return "Protected Partner operations are unavailable while this account is suspended.";
  return "This verification request is no longer active. Contact Treep support for next steps.";
}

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
  const [step, setStep] = useState<JourneyStep>(() => application ? firstJourneyStep(application) : "details");
  const [uploadStatuses, setUploadStatuses] = useState<Record<string, UploadStatus>>({});
  const [selectedFileNames, setSelectedFileNames] = useState<Record<string, string>>({});
  const [declarationAttempted, setDeclarationAttempted] = useState(false);
  const headingRef = useRef<HTMLHeadingElement>(null);
  const nameInputRef = useRef<HTMLInputElement>(null);
  const declarationRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    const frame = window.requestAnimationFrame(() => headingRef.current?.focus());
    return () => window.cancelAnimationFrame(frame);
  }, [step, application?.requestId, application?.status]);

  async function completeProfile(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!policy) {
      setError("Policy information is unavailable. Refresh the page before continuing.");
      return;
    }
    if (!name.trim()) {
      nameInputRef.current?.focus();
      return;
    }
    if (!accepted) return;

    setBusy(true);
    setError(null);
    setMessage(null);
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
      setMessage("Profile and policy acceptance saved. Choose how you operate to continue.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "Your profile could not be saved. Check the details and try again.");
    } finally {
      setBusy(false);
    }
  }

  async function createDraft(partnerType: "INDEPENDENT_DRIVER" | "FLEET_OPERATOR") {
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      await repository.call("createVerificationDraft", {
        partnerType,
        idempotencyKey: crypto.randomUUID(),
      });
      setMessage("Verification draft created. Continue with your Partner details.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The verification draft could not be created. Try again.");
    } finally {
      setBusy(false);
    }
  }

  async function acceptInvitation(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!invitation.trim()) return;
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      await repository.call("acceptOperatorInvitation", { token: invitation.trim() });
      setInvitation("");
      setMessage("Invitation accepted. Refreshing your Partner access.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The invitation could not be accepted. Check the token and try again.");
    } finally {
      setBusy(false);
    }
  }

  async function saveDraft(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!application) return;
    if (!declaration) {
      setDeclarationAttempted(true);
      declarationRef.current?.focus();
      return;
    }
    setBusy(true);
    setError(null);
    setMessage(null);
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
      setStep("documents");
      setMessage("Partner details saved. Next, upload the required documents.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "Application details could not be saved. Check the required fields and try again.");
    } finally {
      setBusy(false);
    }
  }

  async function uploadDocument(category: string, file: File | undefined) {
    if (!application || !file) return;
    setBusy(true);
    setError(null);
    setMessage(null);
    setSelectedFileNames((current) => ({ ...current, [category]: file.name }));
    setUploadStatuses((current) => ({
      ...current,
      [category]: { phase: "uploading", message: `Uploading ${humanizeDocumentCategory(category)}…` },
    }));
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
      setUploadStatuses((current) => ({
        ...current,
        [category]: { phase: "registering", message: "File uploaded. Registering it with your application…" },
      }));
      await repository.call("registerVerificationDocument", {
        requestId: application.requestId,
        documentId,
        fileId,
        category,
      });
      setUploadStatuses((current) => ({
        ...current,
        [category]: { phase: "success", message: `${humanizeDocumentCategory(category)} uploaded and registered.` },
      }));
      setMessage("Document uploaded and registered.");
      await onRefresh();
    } catch (failure) {
      const message = failure instanceof Error ? failure.message : "The document could not be uploaded. Choose it again to retry.";
      setUploadStatuses((current) => ({ ...current, [category]: { phase: "error", message } }));
      setError(message);
    } finally {
      setBusy(false);
    }
  }

  async function submitApplication() {
    if (!application) return;
    if (!declaration) {
      setDeclarationAttempted(true);
      setStep("details");
      declarationRef.current?.focus();
      return;
    }
    const uploaded = new Set(application.documents.map((document) => document.category));
    if (application.requiredDocuments.some((category) => !uploaded.has(category))) {
      setError("Upload every required document before submitting your application.");
      setStep("documents");
      return;
    }
    setBusy(true);
    setError(null);
    setMessage(null);
    try {
      await repository.call("submitVerification", {
        requestId: application.requestId,
        declarationAccepted: true,
      });
      setMessage("Application submitted for verification.");
      await onRefresh();
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "The application could not be submitted. Review the required fields and try again.");
    } finally {
      setBusy(false);
    }
  }

  if (!application) {
    return (
      <section className="onboarding-workspace">
        <StepProgress labels={["Account", "Role", "Verification"]} current={accepted ? 2 : 1} />
        {error && <div className="alert alert--error" role="alert">{error}</div>}
        {message && <div className="alert alert--success" role="status">{message}</div>}

        <form className="guided-form" onSubmit={(event) => void completeProfile(event)} aria-labelledby="account-setup-title">
          <div className="form-section-heading">
            <p className="eyebrow">STEP 1 · ACCOUNT</p>
            <h1 id="account-setup-title" ref={headingRef} tabIndex={-1}>Complete your account</h1>
            <p>Use the name you want shown in your Partner workspace. Your verified contact details come from your sign-in account.</p>
          </div>
          <p className="required-note"><span aria-hidden="true">*</span> Required</p>
          <div className="form-grid">
            <label htmlFor="onboarding-name">Display name <span aria-hidden="true">*</span>
              <input ref={nameInputRef} id="onboarding-name" name="displayName" autoComplete="name" required value={name} onChange={(event) => setName(event.target.value)} />
            </label>
            <label htmlFor="onboarding-phone">Verified phone
              <input id="onboarding-phone" name="phoneNumber" type="tel" autoComplete="tel" value={phoneNumber ?? ""} readOnly />
            </label>
            <label htmlFor="onboarding-email">Email
              <input id="onboarding-email" name="email" type="email" autoComplete="email" value={email ?? ""} readOnly />
            </label>
          </div>

          {policy ? (
            <fieldset className="policy-details">
              <legend>Review and accept the current policies</legend>
              <details>
                <summary>{policy.termsTitle} and {policy.privacyTitle}</summary>
                <h3>{policy.termsTitle}</h3><p>{policy.termsText}</p>
                <h3>{policy.privacyTitle}</h3><p>{policy.privacyText}</p>
              </details>
              <label className="check-label" htmlFor="policy-acceptance">
                <input id="policy-acceptance" name="policyAcceptance" type="checkbox" required checked={accepted} onChange={(event) => setAccepted(event.target.checked)} />
                <span>I accept the current Terms and Privacy notice. <span aria-hidden="true">*</span></span>
              </label>
            </fieldset>
          ) : (
            <p className="alert alert--error">Policy information is unavailable. Refresh the page before continuing.</p>
          )}
          <button className="button button--primary" type="submit" disabled={busy || !policy}>
            {busy ? "Saving account setup…" : "Save account setup"}
          </button>
        </form>

        {accepted && (
          <section className="role-choice-section" aria-labelledby="role-choice-title">
            <div className="form-section-heading">
              <p className="eyebrow">STEP 2 · ROLE</p>
              <h2 id="role-choice-title">Choose how you operate</h2>
              <p>Select the Partner type that matches your current transport work.</p>
            </div>
            <div className="role-grid">
              <button className="role-card" type="button" disabled={busy} onClick={() => void createDraft("INDEPENDENT_DRIVER")}>
                <ShieldCheck aria-hidden="true" />
                <strong>Independent driver</strong>
                <span>I operate my own vehicle</span>
                <ChevronRight aria-hidden="true" />
              </button>
              <button className="role-card" type="button" disabled={busy} onClick={() => void createDraft("FLEET_OPERATOR")}>
                <Upload aria-hidden="true" />
                <strong>Fleet or operator</strong>
                <span>I manage vehicles and drivers</span>
                <ChevronRight aria-hidden="true" />
              </button>
            </div>
            <form className="invitation-card" onSubmit={(event) => void acceptInvitation(event)} aria-labelledby="invitation-title">
              <h3 id="invitation-title">Already invited by an operator?</h3>
              <label htmlFor="invitation-token">Invitation token</label>
              <div className="invitation-row">
                <input id="invitation-token" name="invitationToken" autoComplete="off" required value={invitation} onChange={(event) => setInvitation(event.target.value)} placeholder="Paste the invitation token" />
                <button className="button button--secondary" type="submit" disabled={busy || !invitation.trim()}>
                  {busy ? "Checking invitation…" : "Accept invitation"}
                </button>
              </div>
            </form>
          </section>
        )}
      </section>
    );
  }

  const terminalStatuses = ["SUBMITTED", "UNDER_REVIEW", "APPROVED", "REJECTED", "SUSPENDED", "EXPIRED"];
  if (terminalStatuses.includes(application.status)) {
    return (
      <section className="onboarding-workspace">
        <StepProgress labels={["Account", "Details", "Documents", "Review"]} current={4} />
        <div className={`application-status-card application-status-card--${application.status.toLowerCase()}`}>
          <span className="application-status-icon"><Check aria-hidden="true" /></span>
          <div>
            <p className="eyebrow">APPLICATION STATUS</p>
            <h1 ref={headingRef} tabIndex={-1}>{humanizeDocumentCategory(application.status)}</h1>
            <p>{statusMessage(application)}</p>
            {application.additionalInformation && (
              <div className="review-guidance"><strong>Additional information</strong><p>{application.additionalInformation}</p></div>
            )}
            {application.reviewMessage && application.status !== "REJECTED" && (
              <div className="review-guidance"><strong>Review note</strong><p>{application.reviewMessage}</p></div>
            )}
            <button className="button button--secondary" type="button" onClick={() => void onRefresh()}>
              Refresh verification status
            </button>
          </div>
        </div>
      </section>
    );
  }

  const uploaded = new Set(application.documents.map((document) => document.category));
  const missingDocuments = application.requiredDocuments.filter((category) => !uploaded.has(category));
  const currentStepNumber = step === "details" ? 2 : step === "documents" ? 3 : 4;
  const applicationType = application.partnerType === "FLEET_OPERATOR" ? "Fleet or operator" : "Independent driver";
  const details = [
    ["Legal name", legalName],
    ["Address", addressLine],
    ["Barangay", barangay],
    ["City or municipality", city],
    ["Province", province],
    ...(application.partnerType === "FLEET_OPERATOR"
      ? [["Operator name", operatorName], ["Operator contact", operatorContactName], ["Operating address", operatingAddress]]
      : []),
  ];

  return (
    <section className="onboarding-workspace">
      <StepProgress labels={["Account", "Details", "Documents", "Review"]} current={currentStepNumber} />
      {application.status === "ADDITIONAL_INFORMATION_REQUIRED" && (
        <div className="setup-banner">
          <strong>More information is needed</strong>
          <span>{application.additionalInformation || application.reviewMessage || "Update the requested details and resubmit your application."}</span>
        </div>
      )}
      {error && <div className="alert alert--error" role="alert">{error}</div>}
      {message && <div className="alert alert--success" role="status">{message}</div>}

      {step === "details" && (
        <form className="guided-form" onSubmit={(event) => void saveDraft(event)} aria-labelledby="verification-details-title">
          <div className="form-section-heading">
            <p className="eyebrow">STEP 2 · DETAILS</p>
            <h1 id="verification-details-title" ref={headingRef} tabIndex={-1}>Verify your Partner details</h1>
            <p>Enter the information Treep needs to review your {applicationType.toLowerCase()} application.</p>
          </div>
          <p className="required-note"><span aria-hidden="true">*</span> Required</p>
          <div className="form-grid">
            <label htmlFor="legal-name">Legal name <span aria-hidden="true">*</span>
              <input id="legal-name" name="legalName" autoComplete="name" required value={legalName} onChange={(event) => setLegalName(event.target.value)} />
            </label>
            <label htmlFor="address-line">Street address <span aria-hidden="true">*</span>
              <input id="address-line" name="addressLine" autoComplete="address-line1" required value={addressLine} onChange={(event) => setAddressLine(event.target.value)} />
            </label>
            <label htmlFor="barangay">Barangay <span aria-hidden="true">*</span>
              <input id="barangay" name="barangay" autoComplete="address-level3" required value={barangay} onChange={(event) => setBarangay(event.target.value)} />
            </label>
            <label htmlFor="city">City or municipality <span aria-hidden="true">*</span>
              <input id="city" name="cityOrMunicipality" autoComplete="address-level2" required value={city} onChange={(event) => setCity(event.target.value)} />
            </label>
            <label htmlFor="province">Province <span aria-hidden="true">*</span>
              <input id="province" name="province" autoComplete="address-level1" required value={province} onChange={(event) => setProvince(event.target.value)} />
            </label>
            {application.partnerType === "FLEET_OPERATOR" && <>
              <label htmlFor="operator-name">Operator or business name <span aria-hidden="true">*</span>
                <input id="operator-name" name="operatorName" autoComplete="organization" required value={operatorName} onChange={(event) => setOperatorName(event.target.value)} />
              </label>
              <label htmlFor="operator-contact-name">Operator contact name <span aria-hidden="true">*</span>
                <input id="operator-contact-name" name="operatorContactName" autoComplete="name" required value={operatorContactName} onChange={(event) => setOperatorContactName(event.target.value)} />
              </label>
              <label htmlFor="operating-address">Operating address <span aria-hidden="true">*</span>
                <input id="operating-address" name="operatingAddress" autoComplete="street-address" required value={operatingAddress} onChange={(event) => setOperatingAddress(event.target.value)} />
              </label>
            </>}
          </div>
          <fieldset className={`declaration-fieldset${declarationAttempted && !declaration ? " declaration-fieldset--invalid" : ""}`}>
            <legend>Applicant declaration</legend>
            <label className="check-label" htmlFor="verification-declaration">
              <input
                ref={declarationRef}
                id="verification-declaration"
                name="declarationAccepted"
                type="checkbox"
                required
                checked={declaration}
                aria-invalid={declarationAttempted && !declaration}
                aria-describedby={declarationAttempted && !declaration ? "declaration-error" : undefined}
                onChange={(event) => {
                  setDeclaration(event.target.checked);
                  if (event.target.checked) setDeclarationAttempted(false);
                }}
              />
              <span>I confirm this information is accurate and I am authorized to apply. <span aria-hidden="true">*</span></span>
            </label>
            {declarationAttempted && !declaration && <p className="field-error" id="declaration-error">Confirm the declaration to save your details.</p>}
          </fieldset>
          <div className="wizard-actions">
            <button className="button button--primary" type="submit" disabled={busy}>
              {busy ? "Saving details…" : application.status === "ADDITIONAL_INFORMATION_REQUIRED" ? "Save updated details" : "Save details and continue"}
              <ChevronRight aria-hidden="true" />
            </button>
          </div>
        </form>
      )}

      {step === "documents" && (
        <section className="guided-form" aria-labelledby="verification-documents-title">
          <div className="form-section-heading">
            <p className="eyebrow">STEP 3 · DOCUMENTS</p>
            <h1 id="verification-documents-title" ref={headingRef} tabIndex={-1}>Upload verification documents</h1>
            <p>Choose a clear image or PDF for each requested document. Uploading and registration are confirmed separately.</p>
          </div>
          <ul className="document-list">
            {application.requiredDocuments.map((category, index) => {
              const status = uploadStatuses[category];
              const inputId = `verification-document-${index}`;
              const helpId = `${inputId}-help`;
              const statusId = `${inputId}-status`;
              return (
                <li className="document-row" key={category}>
                  <span className="document-row-icon"><FileText aria-hidden="true" /></span>
                  <div className="document-row-details">
                    <strong>{humanizeDocumentCategory(category)}</strong>
                    <span>{uploaded.has(category) ? "Received by Treep" : "Required for verification"}</span>
                    <span className="document-file-name">{selectedFileNames[category] ?? ""}</span>
                    {status && <span className={`document-upload-status document-upload-status--${status.phase}`} role={status.phase === "error" ? "alert" : "status"} aria-live={status.phase === "error" ? "assertive" : "polite"} id={statusId}>{status.message}</span>}
                  </div>
                  <label className="button button--secondary document-file-control" htmlFor={inputId}>
                    <span>{uploaded.has(category) ? "Replace file" : "Choose file"}</span>
                    <input
                      id={inputId}
                      type="file"
                      accept="image/jpeg,image/png,application/pdf"
                      aria-describedby={`${helpId}${status ? ` ${statusId}` : ""}`}
                      disabled={busy}
                      onChange={(event) => {
                        const file = event.target.files?.[0];
                        event.target.value = "";
                        if (file) void uploadDocument(category, file);
                      }}
                    />
                  </label>
                  <span className="visually-hidden" id={helpId}>Accepted file types: JPEG, PNG, or PDF.</span>
                </li>
              );
            })}
          </ul>
          <p className="document-upload-help">Accepted file types: JPEG, PNG, or PDF. The application will show when each document is uploaded and registered.</p>
          <div className="wizard-actions wizard-actions--split">
            <button className="button button--secondary" type="button" onClick={() => setStep("details")}>
              <ChevronLeft aria-hidden="true" />Edit details
            </button>
            <button
              className="button button--primary"
              type="button"
              disabled={busy || missingDocuments.length > 0}
              onClick={() => {
                if (missingDocuments.length > 0) {
                  setError("Upload every required document before reviewing your application.");
                  return;
                }
                setError(null);
                setStep("review");
              }}
            >
              Review application<ChevronRight aria-hidden="true" />
            </button>
          </div>
        </section>
      )}

      {step === "review" && (
        <section className="guided-form" aria-labelledby="verification-review-title">
          <div className="form-section-heading">
            <p className="eyebrow">STEP 4 · REVIEW</p>
            <h1 id="verification-review-title" ref={headingRef} tabIndex={-1}>Review your application</h1>
            <p>Check the details and documents before sending your application to Treep for review.</p>
          </div>
          <div className="application-review">
            <section aria-labelledby="review-account-title">
              <div className="review-section-heading"><h2 id="review-account-title">Account and Partner type</h2><button className="text-button" type="button" onClick={() => setStep("details")}>Edit details</button></div>
              <dl className="review-list">
                <div><dt>Display name</dt><dd>{name || displayName || "Not set"}</dd></div>
                <div><dt>Partner type</dt><dd>{applicationType}</dd></div>
                <div><dt>Verified phone</dt><dd>{phoneNumber || "Not set"}</dd></div>
                <div><dt>Email</dt><dd>{email || "Not set"}</dd></div>
                {details.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value || "Not set"}</dd></div>)}
              </dl>
            </section>
            <section aria-labelledby="review-documents-title">
              <div className="review-section-heading"><h2 id="review-documents-title">Verification documents</h2><button className="text-button" type="button" onClick={() => setStep("documents")}>Review documents</button></div>
              <ul className="review-document-list">
                {application.requiredDocuments.map((category) => (
                  <li key={category}>
                    <span>{humanizeDocumentCategory(category)}</span>
                    <span className={uploaded.has(category) ? "status-label status-label--success" : "status-label status-label--warning"}>
                      {uploaded.has(category) ? "Uploaded" : "Missing"}
                    </span>
                  </li>
                ))}
              </ul>
            </section>
            <p className="review-consent">
              <Check aria-hidden="true" />
              {declaration ? "You confirmed that the information is accurate and that you are authorized to apply." : "The required applicant declaration has not been confirmed."}
            </p>
          </div>
          <div className="wizard-actions wizard-actions--split">
            <button className="button button--secondary" type="button" onClick={() => setStep("documents")}>
              <ChevronLeft aria-hidden="true" />Back to documents
            </button>
            <button
              className="button button--primary"
              type="button"
              disabled={busy || missingDocuments.length > 0 || !declaration}
              onClick={() => void submitApplication()}
            >
              {busy ? "Submitting application…" : "Submit for verification"}
            </button>
          </div>
          {!declaration && <p className="field-error" role="alert">Return to details and confirm the applicant declaration before submitting.</p>}
        </section>
      )}
    </section>
  );
}
