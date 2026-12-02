import { useCallback, useEffect, useMemo, useRef, useState, type FormEvent } from "react";
import { GoogleAuthProvider, onIdTokenChanged, signInWithEmailAndPassword, signInWithPopup, signOut, type User, type UserCredential } from "firebase/auth";
import { getBytes, ref as storageRef } from "firebase/storage";
import { httpsCallable } from "firebase/functions";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import logoUrl from "@treep/branding/treep_logo.png";
import "@treep/branding/tokens.css";
import "./admin.css";

type PlatformRole = "SUPER_ADMIN" | "VERIFICATION_STAFF" | "SUPPORT_STAFF";
type Status = "DRAFT" | "SUBMITTED" | "UNDER_REVIEW" | "ADDITIONAL_INFORMATION_REQUIRED" | "APPROVED" | "REJECTED" | "SUSPENDED" | "EXPIRED";
type RequestRow = {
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
type VerificationDetail = {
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
type DashboardCounts = Partial<Record<Status, number>>;
type Props = { firebase: TreepWebFirebaseServices | null; configError: string | null };

const reviewRoles = new Set<PlatformRole>(["SUPER_ADMIN", "VERIFICATION_STAFF"]);
const statusOptions: Array<"ALL" | Status> = ["ALL", "SUBMITTED", "UNDER_REVIEW", "ADDITIONAL_INFORMATION_REQUIRED", "APPROVED", "REJECTED", "SUSPENDED"];
const partnerTypes = ["ALL", "INDEPENDENT_DRIVER", "FLEET_OPERATOR"] as const;

function noAdminAccessMessage(email?: string | null): string {
  const identity = email ? " as " + email : "";
  return "Google sign-in succeeded" + identity + ", but this account has not been granted Treep Admin access.";
}

function platformRoleFromClaim(value: unknown): PlatformRole | null {
  return value === "SUPER_ADMIN" || value === "VERIFICATION_STAFF" || value === "SUPPORT_STAFF" ? value : null;
}

export default function App({ firebase, configError }: Props) {
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [role, setRole] = useState<PlatformRole | null>(null);
  const [authError, setAuthError] = useState<string | null>(configError);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const [counts, setCounts] = useState<DashboardCounts>({});
  const [rows, setRows] = useState<RequestRow[]>([]);
  const [status, setStatus] = useState<(typeof statusOptions)[number]>("ALL");
  const [partnerType, setPartnerType] = useState<(typeof partnerTypes)[number]>("ALL");
  const [search, setSearch] = useState("");
  const [submittedAfter, setSubmittedAfter] = useState("");
  const [submittedBefore, setSubmittedBefore] = useState("");
  const [nextCursor, setNextCursor] = useState<string | null>(null);
  const [cursorStack, setCursorStack] = useState<Array<string | null>>([null]);
  const [pageIndex, setPageIndex] = useState(0);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [detail, setDetail] = useState<VerificationDetail | null>(null);
  const [reviewNote, setReviewNote] = useState("");
  const [actionMessage, setActionMessage] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [documentUrls, setDocumentUrls] = useState<Record<string, string>>({});
  const objectUrls = useRef<string[]>([]);
  const authEventSequence = useRef(0);
  const currentAuthUid = useRef<string | null>(null);
  const refreshedRoleUid = useRef<string | null>(null);
  const pendingSignOutMessage = useRef<string | null>(null);

  useEffect(() => {
    if (!firebase) {
      setAuthReady(true);
      return;
    }
    let active = true;
    const unsubscribe = onIdTokenChanged(firebase.auth, (nextUser) => {
      const sequence = ++authEventSequence.current;
      const uid = nextUser?.uid ?? null;
      const userChanged = currentAuthUid.current !== uid;
      currentAuthUid.current = uid;
      if (!nextUser) {
        setUser(null);
        setRole(null);
        refreshedRoleUid.current = null;
        if (pendingSignOutMessage.current) {
          setAuthError(pendingSignOutMessage.current);
          pendingSignOutMessage.current = null;
        } else {
          setAuthError(null);
        }
        setAuthReady(true);
        return;
      }

      setUser(nextUser);
      if (userChanged) {
        setRole(null);
        setAuthError(null);
        setAuthReady(false);
      }
      void (async () => {
        try {
          let token = await nextUser.getIdTokenResult();
          let candidate = platformRoleFromClaim(token.claims.platformRole);
          if (!candidate && refreshedRoleUid.current !== nextUser.uid) {
            refreshedRoleUid.current = nextUser.uid;
            token = await nextUser.getIdTokenResult(true);
            candidate = platformRoleFromClaim(token.claims.platformRole);
          }
          if (!active || sequence !== authEventSequence.current) return;
          if (!candidate) {
            setRole(null);
            pendingSignOutMessage.current = noAdminAccessMessage(nextUser.email);
            await signOut(firebase.auth);
            return;
          }
          if (!reviewRoles.has(candidate)) {
            setRole(null);
            pendingSignOutMessage.current = "Your current role does not include verification review access.";
            await signOut(firebase.auth);
            return;
          }
          setRole(candidate);
          setAuthError(null);
        } catch (error) {
          if (!active || sequence !== authEventSequence.current) return;
          const code = typeof error === "object" && error !== null && "code" in error && typeof error.code === "string"
            ? error.code
            : "";
          if (code === "auth/user-token-expired" || code === "auth/invalid-user-token" || code === "auth/user-disabled") {
            pendingSignOutMessage.current = messageFor(error);
            await signOut(firebase.auth);
            return;
          }
          setAuthError(messageFor(error));
        } finally {
          if (active && sequence === authEventSequence.current) setAuthReady(true);
        }
      })();
    }, (error) => {
      if (!active) return;
      setAuthError(messageFor(error));
      setAuthReady(true);
    });
    return () => {
      active = false;
      authEventSequence.current += 1;
      unsubscribe();
    };
  }, [firebase]);

  const call = useCallback(async <T,>(name: string, data: Record<string, unknown> = {}): Promise<T> => {
    if (!firebase) throw new Error(configError ?? "Firebase is not configured.");
    const callable = httpsCallable<Record<string, unknown>, T>(firebase.functions, name);
    const result = await callable(data);
    return result.data;
  }, [firebase, configError]);

  const liveDevelopment = import.meta.env.MODE === "live-development";

  const signIn = async (event?: FormEvent<HTMLFormElement>) => {
    event?.preventDefault();
    if (!firebase) return;
    setBusy(true);
    setAuthError(null);
    try {
      let credential: UserCredential;
      if (liveDevelopment) {
        const provider = new GoogleAuthProvider();
        provider.setCustomParameters({ prompt: "select_account" });
        credential = await signInWithPopup(firebase.auth, provider);
      } else {
        credential = await signInWithEmailAndPassword(firebase.auth, email.trim(), password);
      }
      refreshedRoleUid.current = credential.user.uid;
      const token = await credential.user.getIdTokenResult(true);
      const candidate = platformRoleFromClaim(token.claims.platformRole);
      if (!candidate) {
        pendingSignOutMessage.current = noAdminAccessMessage(credential.user.email);
        await signOut(firebase.auth);
        throw new Error(noAdminAccessMessage(credential.user.email));
      }
      if (!reviewRoles.has(candidate)) {
        pendingSignOutMessage.current = "Your current role does not include verification review access.";
        await signOut(firebase.auth);
        throw new Error("Your current role does not include verification review access.");
      }
      setRole(candidate);
      setPassword("");
    } catch (error) {
      setAuthError(messageFor(error));
    } finally {
      setBusy(false);
    }
  };

  const loadDashboard = useCallback(async () => {
    if (!role || !reviewRoles.has(role)) return;
    try {
      const data = await call<{ counts: DashboardCounts }>("getVerificationDashboard");
      setCounts(data.counts);
    } catch (error) {
      setActionError(messageFor(error));
    }
  }, [call, role]);

  const loadList = useCallback(async (cursor: string | null = null) => {
    if (!role || !reviewRoles.has(role)) return;
    setBusy(true);
    setActionError(null);
    try {
      const data = await call<{ items: RequestRow[]; nextCursor: string | null }>("listVerificationRequests", {
        pageSize: 20,
        cursor,
        status,
        partnerType,
        search: search.trim(),
        ...(submittedAfter ? { submittedAfter: new Date(`${submittedAfter}T00:00:00`).getTime() } : {}),
        ...(submittedBefore ? { submittedBefore: new Date(`${submittedBefore}T23:59:59`).getTime() } : {}),
      });
      setRows(data.items);
      setNextCursor(data.nextCursor);
    } catch (error) {
      setRows([]);
      setNextCursor(null);
      setActionError(messageFor(error));
    } finally {
      setBusy(false);
    }
  }, [call, role, status, partnerType, search, submittedAfter, submittedBefore]);

  const loadDetail = useCallback(async (requestId: string, startReview = true) => {
    setBusy(true);
    setActionError(null);
    setActionMessage(null);
    try {
      const listedRequest = rows.find((row) => row.requestId === requestId);
      if (startReview && listedRequest?.status === "SUBMITTED") {
        await call("startVerificationReview", { requestId });
      }
      const current = await call<VerificationDetail>("getVerificationDetail", { requestId });
      setDetail(current);
      setSelectedId(requestId);
      setReviewNote("");
    } catch (error) {
      setActionError(messageFor(error));
    } finally {
      setBusy(false);
    }
  }, [call, rows]);

  useEffect(() => {
    if (user && role && reviewRoles.has(role)) {
      void loadDashboard();
      void loadList(cursorStack[pageIndex] ?? null);
    }
  }, [user, role, loadDashboard, loadList, cursorStack, pageIndex]);

  useEffect(() => () => objectUrls.current.forEach((url) => URL.revokeObjectURL(url)), []);

  const previewDocument = async (document: VerificationDetail["documents"][number]) => {
    if (!firebase) return;
    setActionError(null);
    try {
      const bytes = await getBytes(storageRef(firebase.storage, document.storagePath), 10 * 1024 * 1024);
      const url = URL.createObjectURL(new Blob([bytes], { type: document.contentType }));
      objectUrls.current.push(url);
      setDocumentUrls((current) => {
        const previous = current[document.documentId];
        if (previous) URL.revokeObjectURL(previous);
        return { ...current, [document.documentId]: url };
      });
    } catch (error) {
      setActionError(messageFor(error));
    }
  };

  const reviewAction = async (name: string, reason?: string) => {
    if (!detail) return;
    if (!window.confirm(`Confirm ${name.replace(/([A-Z])/g, " $1").toLowerCase()} for this verification request?`)) return;
    setBusy(true);
    setActionError(null);
    setActionMessage(null);
    try {
      await call(name, { requestId: detail.request.requestId, ...(reason ? { reason } : {}) });
      setActionMessage("The review action was recorded.");
      await loadDashboard();
      await loadList(cursorStack[pageIndex] ?? null);
      await loadDetail(detail.request.requestId, false);
    } catch (error) {
      setActionError(messageFor(error));
    } finally {
      setBusy(false);
    }
  };

  const signOutAdmin = async () => {
    if (firebase) await signOut(firebase.auth);
    pendingSignOutMessage.current = null;
    setSelectedId(null);
    setDetail(null);
    setRows([]);
    setRole(null);
    setAuthError(null);
  };

  const countCards = useMemo(() => [
    ["Pending", (counts.SUBMITTED ?? 0) + (counts.UNDER_REVIEW ?? 0)],
    ["Under review", counts.UNDER_REVIEW ?? 0],
    ["Needs information", counts.ADDITIONAL_INFORMATION_REQUIRED ?? 0],
    ["Approved", counts.APPROVED ?? 0],
    ["Rejected", counts.REJECTED ?? 0],
    ["Suspended", counts.SUSPENDED ?? 0],
  ] as const, [counts]);

  if (!authReady) return <main className="admin-screen"><p>Loading Treep Admin…</p></main>;
  if (!user || !role || !reviewRoles.has(role)) {
    return (
      <main className="admin-screen">
        <section className="admin-auth-card" aria-labelledby="admin-title">
          <img className="admin-logo" src={logoUrl} alt="Treep" />
          <p className="eyebrow">Treep platform</p>
          <h1 id="admin-title">Admin sign in</h1>
          <p>Sign in with an account that was granted verification staff or super admin access.</p>
          {authError && <p className="inline-error" role="alert">{authError}</p>}
          {!firebase && <p className="inline-error" role="alert">{configError ?? "Firebase is not configured for this environment."}</p>}
          {liveDevelopment ? (
            <button className="primary-button" type="button" onClick={() => void signIn()} disabled={busy || !firebase}>
              {busy ? "Signing in…" : "Continue with Google"}
            </button>
          ) : (
            <form onSubmit={signIn} className="admin-form">
              <label>Email<input autoComplete="username" type="email" value={email} onChange={(event) => setEmail(event.target.value)} required /></label>
              <label>Password<input autoComplete="current-password" type="password" value={password} onChange={(event) => setPassword(event.target.value)} required /></label>
              <button className="primary-button" type="submit" disabled={busy || !firebase}>{busy ? "Signing in…" : "Sign in"}</button>
            </form>
          )}
          <p className="quiet-note">Administrator access is granted by a Treep administrator.</p>
        </section>
      </main>
    );
  }

  return (
    <main className="admin-layout">
      <header className="admin-header">
        <div className="brand-lockup"><img src={logoUrl} alt="Treep" /><div><span className="eyebrow">Treep Admin</span><h1>Verification review</h1></div></div>
        <div className="admin-session"><span>{user.email}</span><span className="role-pill">{role.replaceAll("_", " ")}</span><button className="quiet-button" onClick={signOutAdmin}>Sign out</button></div>
      </header>

      <section className="dashboard-grid" aria-label="Verification totals">
        {countCards.map(([label, value]) => <article className="metric-card" key={label}><span>{label}</span><strong>{value}</strong></article>)}
      </section>

      {actionError && <p className="inline-error page-message" role="alert">{actionError}</p>}
      {actionMessage && <p className="inline-success page-message" role="status">{actionMessage}</p>}

      <section className="work-area">
        <div className="queue-panel">
          <div className="panel-heading"><div><p className="eyebrow">Review queue</p><h2>Applications</h2></div><button className="quiet-button" disabled={busy} onClick={() => { void loadDashboard(); void loadList(cursorStack[pageIndex] ?? null); }}>Refresh</button></div>
          <form className="filter-grid" onSubmit={(event) => { event.preventDefault(); setCursorStack([null]); setPageIndex(0); void loadList(null); }}>
            <label>Status<select value={status} onChange={(event) => setStatus(event.target.value as (typeof statusOptions)[number])}>{statusOptions.map((item) => <option key={item} value={item}>{item.replaceAll("_", " ")}</option>)}</select></label>
            <label>Partner type<select value={partnerType} onChange={(event) => setPartnerType(event.target.value as (typeof partnerTypes)[number])}>{partnerTypes.map((item) => <option key={item} value={item}>{item.replaceAll("_", " ")}</option>)}</select></label>
            <label>Name search<input value={search} maxLength={60} onChange={(event) => setSearch(event.target.value)} placeholder="At least 2 characters" /></label>
            <label>Submitted after<input type="date" value={submittedAfter} onChange={(event) => setSubmittedAfter(event.target.value)} /></label>
            <label>Submitted before<input type="date" value={submittedBefore} onChange={(event) => setSubmittedBefore(event.target.value)} /></label>
            <button className="primary-button filter-submit" type="submit" disabled={busy}>Apply filters</button>
          </form>
          {busy && <p className="quiet-note">Loading review data…</p>}
          {!busy && rows.length === 0 && <div className="empty-state"><strong>No applications found</strong><span>Try another status or search filter.</span></div>}
          <div className="request-list" aria-label="Verification requests">
            {rows.map((row) => (
              <button className={`request-row ${selectedId === row.requestId ? "selected" : ""}`} key={row.requestId} onClick={() => void loadDetail(row.requestId)}>
                <span className="request-row__main"><strong>{row.applicantName || "Name not provided"}</strong><small>{row.partnerType.replaceAll("_", " ")} · {row.documentCount} documents</small></span>
                <span className={`status-tag status-${row.status.toLowerCase()}`}>{row.status.replaceAll("_", " ")}</span>
                <small>{row.submittedAt ? new Date(row.submittedAt).toLocaleDateString() : "Draft"}</small>
              </button>
            ))}
          </div>
          <div className="pagination">
            <button className="quiet-button" disabled={pageIndex === 0 || busy} onClick={() => setPageIndex((value) => Math.max(0, value - 1))}>Previous</button>
            <span>Page {pageIndex + 1}</span>
            <button className="quiet-button" disabled={!nextCursor || busy} onClick={() => {
              if (!nextCursor) return;
              setCursorStack((current) => [...current.slice(0, pageIndex + 1), nextCursor]);
              setPageIndex((value) => value + 1);
            }}>Next</button>
          </div>
        </div>

        <section className="detail-panel" aria-live="polite">
          {!detail ? <div className="empty-state detail-empty"><strong>Select an application</strong><span>Applicant details and review actions will appear here.</span></div> : (
            <>
              <div className="panel-heading"><div><p className="eyebrow">Request {detail.request.requestId}</p><h2>{detail.request.applicantName || "Applicant"}</h2></div><span className={`status-tag status-${detail.request.status.toLowerCase()}`}>{detail.request.status.replaceAll("_", " ")}</span></div>
              <div className="detail-columns">
                <section className="detail-card"><h3>Applicant</h3><dl>
                  <dt>Partner type</dt><dd>{detail.request.partnerType.replaceAll("_", " ")}</dd>
                  <dt>Email</dt><dd>{detail.request.applicantEmail || "Not provided"}</dd>
                  <dt>Phone</dt><dd>{detail.request.applicantPhone || "Not provided"}</dd>
                  <dt>Applicant UID</dt><dd className="mono">{detail.request.applicantUid}</dd>
                  <dt>Application revision</dt><dd>{detail.request.revision}</dd>
                  <dt>Assigned reviewer</dt><dd>{detail.request.assignedReviewerUid || "Not assigned"}</dd>
                </dl></section>
                <section className="detail-card"><h3>Submitted information</h3><dl>
                  {Object.entries(detail.request.onboardingData ?? {}).filter(([, value]) => typeof value !== "boolean" && value != null && String(value).length > 0).map(([key, value]) => <div className="data-pair" key={key}><dt>{humanize(key)}</dt><dd>{String(value)}</dd></div>)}
                </dl></section>
              </div>

              <section className="detail-card"><div className="section-heading"><h3>Verification documents</h3><span>{detail.documents.length} uploaded</span></div>
                {detail.documents.length === 0 ? <p className="quiet-note">No documents have been registered.</p> : detail.documents.map((document) => (
                  <article className="document-row" key={document.documentId}>
                    <div><strong>{humanize(document.category)}</strong><small>{document.contentType} · {formatBytes(document.sizeBytes)} · revision {document.revision}</small><small>File checks: {document.status}; malware scan: {document.malwareScanStatus}</small></div>
                    <button className="quiet-button" onClick={() => void previewDocument(document)}>Open securely</button>
                    {documentUrls[document.documentId] && (document.contentType.startsWith("image/")
                      ? <img className="document-preview" src={documentUrls[document.documentId]} alt={`${humanize(document.category)} preview`} />
                      : <a className="document-link" href={documentUrls[document.documentId]} target="_blank" rel="noreferrer">Open PDF in a new tab</a>)}
                  </article>
                ))}
                <p className="quiet-note">Document files are private and have passed size and file-signature checks. Malware scanning is not configured; staff must inspect each file manually.</p>
              </section>

              <section className="detail-card"><h3>Review history</h3>
                {detail.events.length === 0 ? <p className="quiet-note">No review events yet.</p> : <ol className="event-list">{detail.events.map((event, index) => <li key={`${event.action}-${index}`}><strong>{event.action.replaceAll("_", " ")}</strong><span>{event.fromStatus && event.toStatus ? `${event.fromStatus} → ${event.toStatus}` : ""}</span>{event.reason && <p>{event.reason}</p>}<small>{event.createdAt ? new Date(event.createdAt).toLocaleString() : "Timestamp pending"} · {event.actorUid}</small></li>)}</ol>}
                {detail.request.decisionReason && <p><strong>Decision reason:</strong> {detail.request.decisionReason}</p>}
                {detail.request.additionalInformation && <p><strong>Additional information request:</strong> {detail.request.additionalInformation}</p>}
              </section>

              {detail.request.status === "UNDER_REVIEW" && (detail.request.assignedReviewerUid === user.uid || role === "SUPER_ADMIN") && (
                <section className="review-actions detail-card"><h3>Review actions</h3><label>Reason or reviewer note<textarea value={reviewNote} maxLength={1000} onChange={(event) => setReviewNote(event.target.value)} placeholder="Required for decisions and information requests" /></label>
                  <div className="action-buttons">
                    <button className="primary-button" disabled={busy} onClick={() => { if (reviewNote.trim()) void reviewAction("approveVerification", reviewNote.trim()); else setActionError("Enter a review reason before approving."); }}>Approve</button>
                    <button className="secondary-button" disabled={busy || !reviewNote.trim()} onClick={() => void reviewAction("requestAdditionalInformation", reviewNote.trim())}>Request information</button>
                    <button className="danger-button" disabled={busy || !reviewNote.trim()} onClick={() => void reviewAction("rejectVerification", reviewNote.trim())}>Reject</button>
                    {role === "SUPER_ADMIN" && <button className="danger-button" disabled={busy || !reviewNote.trim()} onClick={() => void reviewAction("suspendOperator", reviewNote.trim())}>Suspend operator</button>}
                  </div>
                </section>
              )}
            </>
          )}
        </section>
      </section>
    </main>
  );
}

function messageFor(error: unknown): string {
  const code = typeof error === "object" && error !== null && "code" in error && typeof error.code === "string"
    ? error.code
    : "";
  const message = typeof error === "object" && error !== null && "message" in error && typeof error.message === "string"
    ? error.message.replace(/^Firebase: /, "")
    : "";

  if (code === "auth/unauthorized-domain") return "Google sign-in is not authorized for this website domain. Contact a Treep administrator.";
  if (code === "auth/popup-blocked") return "Your browser blocked the Google sign-in window. Allow pop-ups for this site and try again.";
  if (code === "auth/popup-closed-by-user") return "Google sign-in was cancelled. Try again when you are ready.";
  if (code === "auth/user-disabled") return "This Google account is disabled for Treep. Contact a Treep administrator.";
  if (code === "auth/user-token-expired" || code === "auth/invalid-user-token") {
    return "Your session was reset after an account-permission change. Sign in again to refresh your access.";
  }
  if (code === "auth/network-request-failed") return "A network error interrupted sign-in. Check your connection and retry.";
  if (code === "auth/too-many-requests") return "Sign-in is temporarily rate limited. Wait a moment and try again.";
  if (/app.?check/i.test(code) || /app.?check/i.test(message)) {
    return "Firebase App Check could not verify this request. Retry from an authorized Admin domain or contact a Treep administrator.";
  }
  if (code === "functions/unauthenticated" || code === "auth/id-token-expired") return "Your Admin session expired. Sign in again.";
  if (code === "functions/permission-denied" || code === "permission-denied") {
    return "The server denied this operation because the current account or role is not authorized.";
  }
  if (code === "functions/unavailable" || code === "unavailable") return "The Treep Admin service is temporarily unavailable. Retry shortly.";
  if (message) return message.length <= 220 ? message : "The request could not be completed. Retry or sign in again.";
  return "The request could not be completed. Retry or sign in again.";
}

function humanize(value: string): string {
  return value.replace(/([a-z])([A-Z])/g, "$1 $2").replaceAll("_", " ").replace(/^./, (character) => character.toUpperCase());
}

function formatBytes(value: number): string {
  return value >= 1024 * 1024 ? `${(value / 1024 / 1024).toFixed(1)} MB` : `${Math.max(1, Math.round(value / 1024))} KB`;
}
