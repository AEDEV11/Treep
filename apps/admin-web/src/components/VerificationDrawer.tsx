import { useEffect, useRef } from "react";
import {
  AlertCircle,
  ArrowRight,
  Building2,
  CalendarDays,
  CheckCircle2,
  Clock3,
  ExternalLink,
  FileCheck2,
  FileText,
  History,
  LockKeyhole,
  Mail,
  Phone,
  RefreshCw,
  ShieldCheck,
  UserRound,
} from "lucide-react";
import type { User } from "firebase/auth";
import type { PlatformRole, VerificationDetail } from "../types";
import { EmptyState, InlineAlert, StatusBadge, humanize } from "./AdminUI";
import { formatBytes, formatDate, formatDateTime, normalizeCategory } from "../utils/presentation";

export default function VerificationDrawer({
  requestId,
  openerElement,
  actionMessage,
  detail,
  loading,
  error,
  actionError,
  role,
  user,
  reviewNote,
  busy,
  documentUrls,
  openingDocumentId,
  onReviewNoteChange,
  onPreviewDocument,
  onRetry,
  onClose,
  onReviewAction,
}: {
  requestId: string;
  openerElement: HTMLElement | null;
  actionMessage: string | null;
  detail: VerificationDetail | null;
  loading: boolean;
  error: string | null;
  actionError: string | null;
  role: PlatformRole;
  user: User;
  reviewNote: string;
  busy: boolean;
  documentUrls: Record<string, string>;
  openingDocumentId: string | null;
  onReviewNoteChange: (value: string) => void;
  onPreviewDocument: (document: VerificationDetail["documents"][number]) => void;
  onRetry: () => void;
  onClose: () => void;
  onReviewAction: (action: string, label: string) => void;
}) {
  const drawerRef = useRef<HTMLElement>(null);
  const closeRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    const previousFocus = openerElement ?? (document.activeElement instanceof HTMLElement ? document.activeElement : null);
    closeRef.current?.focus();
    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        event.preventDefault();
        onClose();
        return;
      }
      if (event.key !== "Tab" || !drawerRef.current) return;
      const focusable = Array.from(drawerRef.current.querySelectorAll<HTMLElement>("button:not([disabled]), a[href], textarea, summary"))
        .filter((element) => element.offsetParent !== null);
      if (!focusable.length) return;
      if (event.shiftKey && document.activeElement === focusable[0]) {
        event.preventDefault();
        focusable[focusable.length - 1].focus();
      } else if (!event.shiftKey && document.activeElement === focusable[focusable.length - 1]) {
        event.preventDefault();
        focusable[0].focus();
      }
    };
    document.addEventListener("keydown", handleKeyDown);
    return () => {
      document.removeEventListener("keydown", handleKeyDown);
      if (previousFocus?.isConnected) {
        previousFocus.focus();
      } else {
        const refreshedOpener = Array.from(document.querySelectorAll<HTMLElement>("[data-detail-request-id]"))
          .find((element) => element.dataset.detailRequestId === requestId);
        refreshedOpener?.focus();
      }
    };
  }, [openerElement, requestId, onClose]);

  const request = detail?.request;
  const canReview = Boolean(request && request.status === "UNDER_REVIEW" && (request.assignedReviewerUid === user.uid || role === "SUPER_ADMIN"));

  return (
    <div className="drawer-layer">
      <button className="drawer-scrim" type="button" aria-label="Close verification details" onClick={onClose} />
      <aside className="verification-drawer" ref={drawerRef} role="dialog" aria-modal="true" aria-labelledby="drawer-title" aria-busy={loading}>
        <header className="drawer-header">
          <div><p className="eyebrow"><span className="eyebrow__line" />APPLICATION DETAILS</p><h2 id="drawer-title">{request?.applicantName || "Verification request"}</h2><span className="drawer-request-id">Request {requestId}</span></div>
          <button className="icon-button" ref={closeRef} type="button" onClick={onClose} aria-label="Close application details"><span className="visually-hidden">Close</span><span aria-hidden="true">×</span></button>
        </header>
        <div className="drawer-content">
          {actionMessage && <InlineAlert tone="success">{actionMessage}</InlineAlert>}
          {loading ? <DrawerLoading /> : error ? <EmptyState icon={AlertCircle} title="Application details couldn’t load" description={error} action={<button className="button button--secondary" type="button" onClick={onRetry}>Try again</button>} /> : request && detail ? (
            <>
              {actionError && <InlineAlert tone="error">{actionError}</InlineAlert>}
              <div className="drawer-status-row"><StatusBadge status={request.status} /><span>Revision {request.revision}</span></div>

              <section className="detail-card">
                <div className="detail-section-heading"><span className="detail-icon"><UserRound aria-hidden="true" /></span><div><h3>Applicant and operator</h3><p>Contact and partner information supplied for review.</p></div></div>
                <dl className="detail-list">
                  <div><dt>Partner type</dt><dd><span className="inline-icon"><Building2 aria-hidden="true" />{humanize(request.partnerType)}</span></dd></div>
                  <div><dt>Email</dt><dd>{request.applicantEmail ? <a href={`mailto:${request.applicantEmail}`}><Mail aria-hidden="true" />{request.applicantEmail}</a> : "Not provided"}</dd></div>
                  <div><dt>Phone</dt><dd>{request.applicantPhone ? <a href={`tel:${request.applicantPhone}`}><Phone aria-hidden="true" />{request.applicantPhone}</a> : "Not provided"}</dd></div>
                  <div><dt>Submitted</dt><dd><span className="inline-icon"><CalendarDays aria-hidden="true" />{formatDate(request.submittedAt)}</span></dd></div>
                  <div><dt>Assigned reviewer</dt><dd>{request.assignedReviewerUid || "Not assigned"}</dd></div>
                  <div><dt>Applicant ID</dt><dd className="mono">{request.applicantUid}</dd></div>
                </dl>
              </section>

              <section className="detail-card">
                <div className="detail-section-heading"><span className="detail-icon"><FileCheck2 aria-hidden="true" /></span><div><h3>Verification requirements</h3><p>Documents expected for this application.</p></div></div>
                {(request.requiredDocuments ?? []).length === 0 ? <p className="quiet-note">No document requirements were returned for this request.</p> : <ul className="requirements-list">{(request.requiredDocuments ?? []).map((required) => {
                  const submitted = detail.documents.some((document) => normalizeCategory(document.category) === normalizeCategory(required));
                  return <li key={required}><span className={`requirement-state ${submitted ? "is-submitted" : ""}`}>{submitted ? <CheckCircle2 aria-hidden="true" /> : <Clock3 aria-hidden="true" />}</span><span>{humanize(required)}</span><small>{submitted ? "Submitted" : "Not submitted"}</small></li>;
                })}</ul>}
              </section>

              <section className="detail-card">
                <div className="detail-section-heading"><span className="detail-icon"><FileText aria-hidden="true" /></span><div><h3>Submitted information</h3><p>Details provided with the application.</p></div></div>
                {Object.entries(request.onboardingData ?? {}).filter(([, value]) => typeof value !== "boolean" && value != null && String(value).length > 0).length === 0
                  ? <p className="quiet-note">No additional application information was provided.</p>
                  : <dl className="detail-list detail-list--stacked">{Object.entries(request.onboardingData ?? {}).filter(([, value]) => typeof value !== "boolean" && value != null && String(value).length > 0).map(([key, value]) => <div key={key}><dt>{humanize(key)}</dt><dd>{String(value)}</dd></div>)}</dl>}
              </section>

              <section className="detail-card">
                <div className="detail-section-heading"><span className="detail-icon"><LockKeyhole aria-hidden="true" /></span><div><h3>Submitted documents</h3><p>{detail.documents.length} {detail.documents.length === 1 ? "file" : "files"} associated with this request.</p></div></div>
                {detail.documents.length === 0 ? <p className="quiet-note">No documents have been registered.</p> : <div className="document-list">{detail.documents.map((document) => (
                  <article className="document-item" key={document.documentId}>
                    <span className="document-item__icon"><FileText aria-hidden="true" /></span>
                    <div className="document-item__main"><strong>{humanize(document.category)}</strong><span>{document.contentType} · {formatBytes(document.sizeBytes)} · revision {document.revision}</span><small>File checks: {humanize(document.status)} · malware scan: {humanize(document.malwareScanStatus)}</small></div>
                    <button className="button button--tertiary document-open" type="button" onClick={() => onPreviewDocument(document)} disabled={openingDocumentId === document.documentId}>
                      {openingDocumentId === document.documentId ? <RefreshCw className="icon-spin" aria-hidden="true" /> : <ExternalLink aria-hidden="true" />}
                      {openingDocumentId === document.documentId ? "Opening" : "Open securely"}
                    </button>
                    {documentUrls[document.documentId] && (document.contentType.startsWith("image/")
                      ? <img className="document-preview" src={documentUrls[document.documentId]} alt={`${humanize(document.category)} preview`} />
                      : <a className="document-link" href={documentUrls[document.documentId]} target="_blank" rel="noreferrer">Open PDF in a new tab<ExternalLink aria-hidden="true" /></a>)}
                  </article>
                ))}</div>}
                <p className="security-note"><ShieldCheck aria-hidden="true" />Files are read through authenticated storage access. Malware scanning is not configured; staff must inspect each file manually.</p>
              </section>

              <section className="detail-card">
                <div className="detail-section-heading"><span className="detail-icon"><History aria-hidden="true" /></span><div><h3>Review history</h3><p>Recorded status changes and reviewer notes.</p></div></div>
                {detail.events.length === 0 ? <p className="quiet-note">No review history is available yet.</p> : <ol className="event-list">{detail.events.map((event, index) => <li key={`${event.action}-${index}`}>
                  <span className="event-list__marker"><History aria-hidden="true" /></span><div className="event-list__body"><strong>{humanize(event.action)}</strong>
                    {event.fromStatus && event.toStatus && <span className="event-transition"><StatusBadge status={event.fromStatus} /><ArrowRight aria-hidden="true" /><StatusBadge status={event.toStatus} /></span>}
                    {event.reason && <p>{event.reason}</p>}<small>{event.createdAt ? formatDateTime(event.createdAt) : "Timestamp pending"}</small>
                    <details className="event-actor"><summary>View audit identifier</summary><code>{event.actorUid}</code></details>
                  </div>
                </li>)}</ol>}
                {request.decisionReason && <div className="decision-note"><strong>Decision reason</strong><p>{request.decisionReason}</p></div>}
                {request.additionalInformation && <div className="decision-note"><strong>Information requested</strong><p>{request.additionalInformation}</p></div>}
              </section>

              {canReview && <section className="review-actions detail-card" aria-labelledby="review-actions-title">
                <div className="detail-section-heading"><span className="detail-icon"><ShieldCheck aria-hidden="true" /></span><div><h3 id="review-actions-title">Review decision</h3><p>Enter a reason before recording a decision.</p></div></div>
                <label className="review-reason" htmlFor="review-reason">Reason or reviewer note<textarea id="review-reason" value={reviewNote} maxLength={1000} onChange={(event) => onReviewNoteChange(event.target.value)} placeholder="Add the reason for your decision" required aria-describedby="review-reason-hint" /></label>
                <p id="review-reason-hint" className="field-hint">Required to record any review action.</p>
                <div className="review-buttons">
                  <button className="button button--primary" type="button" disabled={busy} onClick={() => onReviewAction("approveVerification", "Approve application")}><CheckCircle2 aria-hidden="true" />Approve</button>
                  <button className="button button--secondary" type="button" disabled={busy || !reviewNote.trim()} onClick={() => onReviewAction("requestAdditionalInformation", "Request information")}><Mail aria-hidden="true" />Request information</button>
                  <button className="button button--danger" type="button" disabled={busy || !reviewNote.trim()} onClick={() => onReviewAction("rejectVerification", "Reject application")}><AlertCircle aria-hidden="true" />Reject</button>
                  {role === "SUPER_ADMIN" && <button className="button button--danger" type="button" disabled={busy || !reviewNote.trim()} onClick={() => onReviewAction("suspendOperator", "Suspend operator")}><LockKeyhole aria-hidden="true" />Suspend operator</button>}
                </div>
              </section>}
            </>
          ) : <EmptyState title="Select an application" description="Applicant details and review actions will appear here." />}
        </div>
      </aside>
    </div>
  );
}

function DrawerLoading() {
  return <div className="drawer-loading" aria-label="Loading application details">{Array.from({ length: 5 }, (_, index) => <section className="drawer-loading__card" key={index}><span className="skeleton skeleton--title" /><span className="skeleton" /><span className="skeleton" /></section>)}</div>;
}
