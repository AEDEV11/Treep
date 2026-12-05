import { lazy, Suspense, useCallback, useEffect, useRef, useState, type FormEvent } from "react";
import { ArrowRight, LockKeyhole, RefreshCw, ShieldCheck } from "lucide-react";
import {
  GoogleAuthProvider,
  onIdTokenChanged,
  signInWithEmailAndPassword,
  signInWithPopup,
  signOut,
  type User,
  type UserCredential,
} from "firebase/auth";
import { getBytes, ref as storageRef } from "firebase/storage";
import { httpsCallable } from "firebase/functions";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import logoUrl from "@treep/branding/treep_logo.webp";
import "@treep/branding/tokens.css";
import "./admin.css";
import { AdminShell, type AdminView } from "./components/AdminShell";
import { InlineAlert } from "./components/AdminUI";
import type { AdminFilters, DashboardCounts, PlatformRole, RequestRow, ReviewIntent, VerificationDetail } from "./types";

const OverviewPage = lazy(() => import("./pages/OverviewPage"));
const OperationsPage = lazy(() => import("./pages/OperationsPage"));
const VerificationQueuePage = lazy(() => import("./pages/VerificationQueuePage"));
const VerificationDrawer = lazy(() => import("./components/VerificationDrawer"));
const ReviewConfirmationDialog = lazy(() => import("./components/ReviewConfirmationDialog"));

type Props = { firebase: TreepWebFirebaseServices | null; configError: string | null };
const reviewRoles = new Set<PlatformRole>(["SUPER_ADMIN", "VERIFICATION_STAFF"]);
const emptyFilters: AdminFilters = { status: "ALL", partnerType: "ALL", search: "", submittedAfter: "", submittedBefore: "" };

function noAdminAccessMessage(email?: string | null): string {
  const identity = email ? ` as ${email}` : "";
  return `Google sign-in succeeded${identity}, but this account has not been granted Treep Admin access.`;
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
  const [view, setView] = useState<AdminView>("overview");
  const [counts, setCounts] = useState<DashboardCounts>({});
  const [dashboardLoading, setDashboardLoading] = useState(true);
  const [dashboardError, setDashboardError] = useState<string | null>(null);
  const [recentRows, setRecentRows] = useState<RequestRow[]>([]);
  const [recentLoading, setRecentLoading] = useState(true);
  const [recentError, setRecentError] = useState<string | null>(null);
  const [rows, setRows] = useState<RequestRow[]>([]);
  const [queueLoading, setQueueLoading] = useState(true);
  const [listError, setListError] = useState<string | null>(null);
  const [draftFilters, setDraftFilters] = useState<AdminFilters>(emptyFilters);
  const [filters, setFilters] = useState<AdminFilters>(emptyFilters);
  const [nextCursor, setNextCursor] = useState<string | null>(null);
  const [cursorStack, setCursorStack] = useState<Array<string | null>>([null]);
  const [pageIndex, setPageIndex] = useState(0);
  const [queryVersion, setQueryVersion] = useState(0);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [detail, setDetail] = useState<VerificationDetail | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [detailError, setDetailError] = useState<string | null>(null);
  const [reviewNote, setReviewNote] = useState("");
  const [actionMessage, setActionMessage] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [pendingReview, setPendingReview] = useState<ReviewIntent | null>(null);
  const [documentUrls, setDocumentUrls] = useState<Record<string, string>>({});
  const [openingDocumentId, setOpeningDocumentId] = useState<string | null>(null);
  const objectUrls = useRef<string[]>([]);
  const authEventSequence = useRef(0);
  const currentAuthUid = useRef<string | null>(null);
  const detailOpenerRef = useRef<HTMLElement | null>(null);
  const refreshedRoleUid = useRef<string | null>(null);
  const pendingSignOutMessage = useRef<string | null>(null);
  const listRequestSequence = useRef(0);

  const resetSessionData = useCallback(() => {
    listRequestSequence.current += 1;
    objectUrls.current.forEach((url) => URL.revokeObjectURL(url));
    objectUrls.current = [];
    setCounts({});
    setRecentRows([]);
    setRows([]);
    setNextCursor(null);
    setCursorStack([null]);
    setPageIndex(0);
    setSelectedId(null);
    setDetail(null);
    setDetailLoading(false);
    setDetailError(null);
    setReviewNote("");
    setActionMessage(null);
    setActionError(null);
    setPendingReview(null);
    setDocumentUrls({});
    setOpeningDocumentId(null);
    setDashboardError(null);
    setRecentError(null);
    setListError(null);
    setDashboardLoading(true);
    setRecentLoading(true);
    setQueueLoading(true);
  }, []);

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
      if (userChanged) resetSessionData();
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
  }, [firebase, resetSessionData]);

  const call = useCallback(async <T,>(name: string, data: Record<string, unknown> = {}): Promise<T> => {
    if (!firebase) throw new Error(configError ?? "Firebase is not configured.");
    const callable = httpsCallable<Record<string, unknown>, T>(firebase.functions, name);
    const result = await callable(data);
    return result.data;
  }, [firebase, configError]);

  const liveDevelopment = import.meta.env.MODE === "live-development";

  const signIn = async (event?: FormEvent<HTMLFormElement>) => {
    event?.preventDefault();
    if (!firebase || busy) return;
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
    const uid = currentAuthUid.current;
    setDashboardLoading(true);
    setDashboardError(null);
    try {
      const data = await call<{ counts: DashboardCounts }>("getVerificationDashboard");
      if (uid !== currentAuthUid.current) return;
      setCounts(data.counts);
    } catch (error) {
      if (uid !== currentAuthUid.current) return;
      setDashboardError(messageFor(error));
    } finally {
      if (uid === currentAuthUid.current) setDashboardLoading(false);
    }
  }, [call, role]);

  const loadRecentApplications = useCallback(async () => {
    if (!role || !reviewRoles.has(role)) return;
    const uid = currentAuthUid.current;
    setRecentLoading(true);
    setRecentError(null);
    try {
      const data = await call<{ items: RequestRow[] }>("listVerificationRequests", {
        pageSize: 5,
        cursor: null,
        status: "ALL",
        partnerType: "ALL",
        search: "",
      });
      if (uid !== currentAuthUid.current) return;
      setRecentRows(data.items);
    } catch (error) {
      if (uid !== currentAuthUid.current) return;
      setRecentError(messageFor(error));
    } finally {
      if (uid === currentAuthUid.current) setRecentLoading(false);
    }
  }, [call, role]);

  const loadList = useCallback(async (cursor: string | null, selectedFilters: AdminFilters) => {
    if (!role || !reviewRoles.has(role)) return;
    const sequence = ++listRequestSequence.current;
    setQueueLoading(true);
    setListError(null);
    try {
      const data = await call<{ items: RequestRow[]; nextCursor: string | null }>("listVerificationRequests", {
        pageSize: 20,
        cursor,
        status: selectedFilters.status,
        partnerType: selectedFilters.partnerType,
        search: selectedFilters.search.trim(),
        ...(selectedFilters.submittedAfter ? { submittedAfter: new Date(`${selectedFilters.submittedAfter}T00:00:00`).getTime() } : {}),
        ...(selectedFilters.submittedBefore ? { submittedBefore: new Date(`${selectedFilters.submittedBefore}T23:59:59`).getTime() } : {}),
      });
      if (sequence !== listRequestSequence.current) return;
      setRows(data.items);
      setNextCursor(data.nextCursor);
    } catch (error) {
      if (sequence !== listRequestSequence.current) return;
      setRows([]);
      setNextCursor(null);
      setListError(messageFor(error));
    } finally {
      if (sequence === listRequestSequence.current) setQueueLoading(false);
    }
  }, [call, role]);

  const loadDetail = useCallback(async (requestId: string, startReview = true, captureOpener = true) => {
    const uid = currentAuthUid.current;
    if (captureOpener) detailOpenerRef.current = document.activeElement instanceof HTMLElement ? document.activeElement : null;
    setSelectedId(requestId);
    setDetail(null);
    setDetailLoading(true);
    setDetailError(null);
    setActionError(null);
    setActionMessage(null);
    try {
      const listedRequest = rows.find((row) => row.requestId === requestId)
        ?? recentRows.find((row) => row.requestId === requestId);
      if (startReview && listedRequest?.status === "SUBMITTED") {
        await call("startVerificationReview", { requestId });
      }
      if (uid !== currentAuthUid.current) return;
      const current = await call<VerificationDetail>("getVerificationDetail", { requestId });
      if (uid !== currentAuthUid.current) return;
      setDetail(current);
      setReviewNote("");
    } catch (error) {
      if (uid !== currentAuthUid.current) return;
      setDetailError(messageFor(error));
    } finally {
      if (uid === currentAuthUid.current) setDetailLoading(false);
    }
  }, [call, recentRows, rows]);

  const loadRecent = useCallback(() => {
    void loadDashboard();
    void loadRecentApplications();
  }, [loadDashboard, loadRecentApplications]);

  useEffect(() => {
    if (user && role && reviewRoles.has(role)) loadRecent();
  }, [user, role, loadRecent]);

  useEffect(() => {
    if (user && role && reviewRoles.has(role)) {
      void loadList(cursorStack[pageIndex] ?? null, filters);
    }
  }, [user, role, loadList, cursorStack, pageIndex, filters, queryVersion]);

  useEffect(() => () => objectUrls.current.forEach((url) => URL.revokeObjectURL(url)), []);

  const previewDocument = async (document: VerificationDetail["documents"][number]) => {
    if (!firebase) return;
    const uid = currentAuthUid.current;
    setOpeningDocumentId(document.documentId);
    setActionError(null);
    try {
      const bytes = await getBytes(storageRef(firebase.storage, document.storagePath), 10 * 1024 * 1024);
      if (uid !== currentAuthUid.current) return;
      const url = URL.createObjectURL(new Blob([bytes], { type: document.contentType }));
      objectUrls.current.push(url);
      setDocumentUrls((current) => {
        const previous = current[document.documentId];
        if (previous) URL.revokeObjectURL(previous);
        return { ...current, [document.documentId]: url };
      });
    } catch (error) {
      if (uid !== currentAuthUid.current) return;
      setActionError(messageFor(error));
    } finally {
      if (uid === currentAuthUid.current) setOpeningDocumentId(null);
    }
  };

  const beginReviewAction = (action: string, label: string) => {
    const reason = reviewNote.trim();
    if (!reason) {
      setActionError("Enter a review reason before continuing.");
      return;
    }
    setActionError(null);
    setPendingReview({ action, label, reason });
  };

  const confirmReviewAction = async () => {
    if (!pendingReview || !detail || busy) return;
    setBusy(true);
    setActionError(null);
    setActionMessage(null);
    try {
      const reasonPayload = pendingReview.action === "requestAdditionalInformation"
        ? { additionalInformation: pendingReview.reason }
        : { reason: pendingReview.reason };
      await call(pendingReview.action, { requestId: detail.request.requestId, ...reasonPayload });
      setPendingReview(null);
      await Promise.all([
        loadDashboard(),
        loadRecentApplications(),
        loadList(cursorStack[pageIndex] ?? null, filters),
      ]);
      await loadDetail(detail.request.requestId, false, false);
      setActionMessage(`${pendingReview.label} was recorded.`);
    } catch (error) {
      setActionError(messageFor(error));
    } finally {
      setBusy(false);
    }
  };

  const applyFilters = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setCursorStack([null]);
    setPageIndex(0);
    setFilters({ ...draftFilters, search: draftFilters.search.trim() });
    setQueryVersion((version) => version + 1);
  };

  const changePage = (direction: "previous" | "next") => {
    if (direction === "previous") {
      setPageIndex((current) => Math.max(0, current - 1));
      return;
    }
    if (!nextCursor) return;
    setCursorStack((current) => [...current.slice(0, pageIndex + 1), nextCursor]);
    setPageIndex((current) => current + 1);
  };

  const signOutAdmin = async () => {
    if (firebase) await signOut(firebase.auth);
    pendingSignOutMessage.current = null;
    resetSessionData();
    setRole(null);
    setAuthError(null);
  };

  const closeDetail = useCallback(() => {
    setSelectedId(null);
    setDetail(null);
    setDetailError(null);
    setActionError(null);
  }, []);

  if (!authReady) return <LoadingScreen />;
  if (!user || !role || !reviewRoles.has(role)) {
    return (
      <SignInScreen
        authError={authError}
        configError={configError}
        liveDevelopment={liveDevelopment}
        busy={busy}
        firebaseReady={Boolean(firebase)}
        email={email}
        password={password}
        onEmailChange={setEmail}
        onPasswordChange={setPassword}
        onSubmit={signIn}
      />
    );
  }

  const refreshQueue = () => {
    void loadList(cursorStack[pageIndex] ?? null, filters);
    loadRecent();
  };

  const workspaceView = view === "operations" && role !== "SUPER_ADMIN" ? "overview" : view;
  return (
    <>
      <AdminShell user={user} role={role} view={workspaceView} onNavigate={setView} onSignOut={() => void signOutAdmin()} inert={Boolean(selectedId)}>
        {workspaceView !== "operations" && <div className="page-intro">
          <div>
            <p className="eyebrow"><span className="eyebrow__line" />VERIFICATION OPERATIONS</p>
            <h2>{view === "overview" ? "A clear view of verification" : "Review applications with confidence"}</h2>
            <p>{view === "overview"
              ? "Monitor application progress and move directly to the next review."
              : "Review submitted details, inspect documents, and record each decision."}</p>
          </div>
          {view === "verifications" && <button className="button button--secondary" type="button" onClick={refreshQueue} disabled={queueLoading}>
            <RefreshCw className={queueLoading ? "icon-spin" : ""} aria-hidden="true" />Refresh queue
          </button>}
        </div>}

        {actionError && !selectedId && <InlineAlert tone="error" onDismiss={() => setActionError(null)}>{actionError}</InlineAlert>}
        {actionMessage && <InlineAlert tone="success" onDismiss={() => setActionMessage(null)}>{actionMessage}</InlineAlert>}

        <Suspense fallback={<div className="page-loading-placeholder" role="status">Loading workspace…</div>}>
          {workspaceView === "operations" ? <OperationsPage key={user.uid} call={call} />
            : workspaceView === "overview" ? <OverviewPage
            counts={counts}
            dashboardLoading={dashboardLoading}
            dashboardError={dashboardError}
            onRetryDashboard={() => void loadDashboard()}
            recentRows={recentRows}
            recentLoading={recentLoading}
            recentError={recentError}
            onRetryRecent={() => void loadRecentApplications()}
            onOpenDetail={(id) => void loadDetail(id)}
            onViewAll={() => setView("verifications")}
            detailLoading={detailLoading}
          /> : <VerificationQueuePage
            rows={rows}
            loading={queueLoading}
            error={listError}
            filters={draftFilters}
            appliedFilters={filters}
            nextCursor={nextCursor}
            pageIndex={pageIndex}
            detailLoading={detailLoading}
            onFilterChange={(key, value) => setDraftFilters((current) => ({ ...current, [key]: value }))}
            onApplyFilters={applyFilters}
            onRetry={() => void loadList(cursorStack[pageIndex] ?? null, filters)}
            onOpenDetail={(id) => void loadDetail(id)}
            onChangePage={changePage}
          />}
        </Suspense>
      </AdminShell>

      {selectedId && <Suspense fallback={null}><VerificationDrawer
        requestId={selectedId}
        openerElement={detailOpenerRef.current}
        actionMessage={actionMessage}
        detail={detail}
        loading={detailLoading}
        error={detailError}
        actionError={actionError}
        role={role}
        user={user}
        reviewNote={reviewNote}
        busy={busy}
        documentUrls={documentUrls}
        openingDocumentId={openingDocumentId}
        onReviewNoteChange={setReviewNote}
        onPreviewDocument={(document) => void previewDocument(document)}
        onRetry={() => void loadDetail(selectedId, false, false)}
        onClose={closeDetail}
        onReviewAction={beginReviewAction}
      /></Suspense>}

      {pendingReview && <Suspense fallback={null}><ReviewConfirmationDialog
        intent={pendingReview}
        busy={busy}
        onCancel={() => setPendingReview(null)}
        onConfirm={() => void confirmReviewAction()}
      /></Suspense>}
    </>
  );
}

function LoadingScreen() {
  return <main className="loading-screen" aria-label="Loading Treep Admin"><span className="loading-screen__mark"><RefreshCw className="icon-spin" aria-hidden="true" /></span><p>Restoring your secure session…</p></main>;
}

function SignInScreen({
  authError,
  configError,
  liveDevelopment,
  busy,
  firebaseReady,
  email,
  password,
  onEmailChange,
  onPasswordChange,
  onSubmit,
}: {
  authError: string | null;
  configError: string | null;
  liveDevelopment: boolean;
  busy: boolean;
  firebaseReady: boolean;
  email: string;
  password: string;
  onEmailChange: (value: string) => void;
  onPasswordChange: (value: string) => void;
  onSubmit: (event?: FormEvent<HTMLFormElement>) => Promise<void>;
}) {
  return (
    <main className="auth-screen">
      <section className="auth-panel" aria-labelledby="admin-title">
        <div className="auth-brand">
          <a className="auth-brand__logo" href="https://treep.aesprt.com/" aria-label="Treep public website">
            <img src={logoUrl} alt="" /><span>treep</span>
          </a>
          <div className="auth-brand__content">
            <p className="eyebrow"><span className="eyebrow__line" />TREEP OPERATIONS</p>
            <h1>Verification, reviewed with care.</h1>
            <p>A secure workspace for authorized Treep administrators and verification staff.</p>
          </div>
          <div className="auth-brand__security"><span><ShieldCheck aria-hidden="true" /></span><div><strong>Protected access</strong><small>Administrator access is granted by Treep.</small></div></div>
          <span className="auth-brand__footer">Designed around the journeys people make every day.</span>
        </div>

        <div className="auth-form-panel">
          <div className="auth-form-panel__heading">
            <span className="auth-icon"><LockKeyhole aria-hidden="true" /></span>
            <div><p className="eyebrow">SUPER ADMIN</p><h2 id="admin-title">Sign in to Treep</h2></div>
          </div>
          <p className="auth-description">Continue with an account that has been authorized for this workspace.</p>

          {(authError || (!firebaseReady && configError)) && <InlineAlert tone="error">{authError || configError}</InlineAlert>}

          {liveDevelopment ? (
            <button className="button button--primary button--wide google-button" type="button" onClick={() => void onSubmit()} disabled={busy || !firebaseReady}>
              <GoogleMark />{busy ? "Signing in securely…" : "Continue with Google"}
            </button>
          ) : (
            <form onSubmit={(event) => void onSubmit(event)} className="auth-form">
              <label htmlFor="admin-email">Work email</label>
              <input id="admin-email" name="email" autoComplete="username" type="email" value={email} onChange={(event) => onEmailChange(event.target.value)} required />
              <label htmlFor="admin-password">Password</label>
              <input id="admin-password" name="password" autoComplete="current-password" type="password" value={password} onChange={(event) => onPasswordChange(event.target.value)} required />
              <button className="button button--primary button--wide" type="submit" disabled={busy || !firebaseReady}>{busy ? "Signing in securely…" : "Sign in"}<ArrowRight aria-hidden="true" /></button>
            </form>
          )}

          <div className="auth-notice"><LockKeyhole aria-hidden="true" /><p>For authorized personnel only. Your access and review actions are protected.</p></div>
          <p className="auth-attribution">AeDev Software Development Services</p>
        </div>
      </section>
    </main>
  );
}

function GoogleMark() {
  return <svg className="google-mark" viewBox="0 0 48 48" aria-hidden="true"><path fill="#4285F4" d="M43.6 24.5c0-1.4-.1-2.8-.4-4.1H24v7.8h11a9.4 9.4 0 0 1-4.1 6.2v5.1h6.6c3.9-3.6 6.1-8.9 6.1-15Z"/><path fill="#34A853" d="M24 44c5.5 0 10.2-1.8 13.5-4.8l-6.6-5.1c-1.8 1.2-4.1 1.9-6.9 1.9-5.3 0-9.8-3.6-11.4-8.4H5.8v5.3A20 20 0 0 0 24 44Z"/><path fill="#FBBC05" d="M12.6 27.6a12 12 0 0 1 0-7.2v-5.3H5.8a20 20 0 0 0 0 17.8l6.8-5.3Z"/><path fill="#EA4335" d="M24 12c3 0 5.7 1 7.8 3.1l5.9-5.9C34.2 6 29.5 4 24 4A20 20 0 0 0 5.8 15.1l6.8 5.3C14.2 15.6 18.7 12 24 12Z"/></svg>;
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
  if (code === "auth/user-token-expired" || code === "auth/invalid-user-token" || code === "functions/unauthenticated" || code === "auth/id-token-expired") {
    return "Your Admin session expired or changed. Sign in again to refresh your access.";
  }
  if (code === "auth/network-request-failed" || code === "functions/unavailable" || code === "unavailable") {
    return "A network issue interrupted the request. Check your connection and try again.";
  }
  if (code === "auth/too-many-requests") return "Sign-in is temporarily rate limited. Wait a moment and try again.";
  if (/app.?check/i.test(code) || /app.?check/i.test(message)) {
    return "Firebase App Check could not verify this request. Retry from an authorized Admin domain or contact a Treep administrator.";
  }
  if (code === "functions/permission-denied" || code === "permission-denied") {
    return "The server denied this operation because the current account or role is not authorized.";
  }
  if (code === "functions/invalid-argument") return "Some filter or review information is invalid. Check the fields and try again.";
  if (code === "functions/internal" || code === "functions/unknown" || code === "functions/deadline-exceeded") {
    return "The Treep Admin service could not complete this request. Try again shortly.";
  }
  if (/Google sign-in succeeded/i.test(message) || /current role does not include/i.test(message)) return message;
  if (code.startsWith("auth/")) return "Google sign-in could not be completed. Check your account and try again.";
  if (message && !code && message.length <= 220) return message;
  return "The request could not be completed. Try again or sign in again.";
}
