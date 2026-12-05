import { lazy, Suspense, useMemo, useRef, useState } from "react";
import { RefreshCw } from "lucide-react";
import type { TreepWebFirebaseServices } from "@treep/firebase-web";
import { AdminShell, type AdminView } from "./components/AdminShell";
import { InlineAlert } from "./components/AdminUI";
import { LoadingScreen, SignInScreen } from "./components/AuthScreens";
import { hasVerificationReviewAccess } from "./auth/adminAuthorization";
import { useAdminSession } from "./auth/useAdminSession";
import { FirebaseAdminRepository } from "./data/firebaseAdminRepository";
import { createOperationsRepository } from "./features/operations/operationsRepository";
import { useVerificationDashboard } from "./features/dashboard/useVerificationDashboard";
import { useVerificationQueue } from "./features/verification/useVerificationQueue";
import { useVerificationReview } from "./features/review/useVerificationReview";
import type { PlatformRole } from "./types";
import "@treep/branding/tokens.css";
import "./admin.css";

const OverviewPage = lazy(() => import("./pages/OverviewPage"));
const OperationsPage = lazy(() => import("./pages/OperationsPage"));
const VerificationQueuePage = lazy(() => import("./pages/VerificationQueuePage"));
const VerificationDrawer = lazy(() => import("./components/VerificationDrawer"));
const ReviewConfirmationDialog = lazy(() => import("./components/ReviewConfirmationDialog"));

type Props = { firebase: TreepWebFirebaseServices | null; configError: string | null };

export default function App({ firebase, configError }: Props) {
  const sessionDataReset = useRef<() => void>(() => {});
  const repository = useMemo(
    () => new FirebaseAdminRepository(firebase, configError),
    [firebase, configError],
  );
  const operationsRepository = useMemo(
    () => createOperationsRepository(repository),
    [repository],
  );
  const session = useAdminSession(firebase, configError, sessionDataReset);
  const dashboard = useVerificationDashboard({
    repository,
    user: session.user,
    role: session.role,
    currentAuthUid: session.currentAuthUid,
  });
  const queue = useVerificationQueue({
    repository,
    user: session.user,
    role: session.role,
  });
  const review = useVerificationReview({
    repository,
    currentAuthUid: session.currentAuthUid,
    rows: queue.rows,
    recentRows: dashboard.recentRows,
    loadDashboard: dashboard.loadDashboard,
    loadRecentApplications: dashboard.loadRecentApplications,
    loadList: queue.loadList,
    cursorStack: queue.cursorStack,
    pageIndex: queue.pageIndex,
    filters: queue.filters,
  });
  sessionDataReset.current = () => {
    dashboard.reset();
    queue.reset();
    review.reset();
  };

  const [view, setView] = useState<AdminView>("overview");
  if (!session.authReady) return <LoadingScreen />;
  if (!session.user || !session.role || !hasVerificationReviewAccess(session.role)) {
    return (
      <SignInScreen
        authError={session.authError}
        configError={configError}
        liveDevelopment={session.liveDevelopment}
        busy={session.busy}
        firebaseReady={Boolean(firebase)}
        email={session.email}
        password={session.password}
        onEmailChange={session.setEmail}
        onPasswordChange={session.setPassword}
        onSubmit={session.signIn}
      />
    );
  }

  const refreshQueue = () => {
    void queue.loadCurrentPage();
    dashboard.loadRecent();
  };
  const workspaceView = view === "operations" && session.role !== "SUPER_ADMIN" ? "overview" : view;

  return (
    <>
      <AdminShell
        user={session.user}
        role={session.role}
        view={workspaceView}
        onNavigate={setView}
        onSignOut={() => void session.signOutAdmin()}
        inert={Boolean(review.selectedId)}
      >
        {workspaceView !== "operations" && (
          <div className="page-intro">
            <div>
              <p className="eyebrow"><span className="eyebrow__line" />VERIFICATION OPERATIONS</p>
              <h2>{view === "overview" ? "A clear view of verification" : "Review applications with confidence"}</h2>
              <p>{view === "overview"
                ? "Monitor application progress and move directly to the next review."
                : "Review submitted details, inspect documents, and record each decision."}</p>
            </div>
            {view === "verifications" && (
              <button className="button button--secondary" type="button" onClick={refreshQueue} disabled={queue.queueLoading}>
                <RefreshCw className={queue.queueLoading ? "icon-spin" : ""} aria-hidden="true" />Refresh queue
              </button>
            )}
          </div>
        )}

        {review.actionError && !review.selectedId && (
          <InlineAlert tone="error" onDismiss={() => review.setActionError(null)}>{review.actionError}</InlineAlert>
        )}
        {review.actionMessage && (
          <InlineAlert tone="success" onDismiss={() => review.setActionMessage(null)}>{review.actionMessage}</InlineAlert>
        )}

        <Suspense fallback={<div className="page-loading-placeholder" role="status">Loading workspace…</div>}>
          {workspaceView === "operations" ? (
            <OperationsPage key={session.user.uid} repository={operationsRepository} />
          ) : workspaceView === "overview" ? (
            <OverviewPage
              counts={dashboard.counts}
              dashboardLoading={dashboard.dashboardLoading}
              dashboardError={dashboard.dashboardError}
              onRetryDashboard={() => void dashboard.loadDashboard()}
              recentRows={dashboard.recentRows}
              recentLoading={dashboard.recentLoading}
              recentError={dashboard.recentError}
              onRetryRecent={() => void dashboard.loadRecentApplications()}
              onOpenDetail={(id) => void review.loadDetail(id)}
              onViewAll={() => setView("verifications")}
              detailLoading={review.detailLoading}
            />
          ) : (
            <VerificationQueuePage
              rows={queue.rows}
              loading={queue.queueLoading}
              error={queue.listError}
              filters={queue.draftFilters}
              appliedFilters={queue.filters}
              nextCursor={queue.nextCursor}
              pageIndex={queue.pageIndex}
              detailLoading={review.detailLoading}
              onFilterChange={(key, value) => queue.setDraftFilters((current) => ({ ...current, [key]: value }))}
              onApplyFilters={queue.applyFilters}
              onRetry={() => void queue.loadCurrentPage()}
              onOpenDetail={(id) => void review.loadDetail(id)}
              onChangePage={queue.changePage}
            />
          )}
        </Suspense>
      </AdminShell>

      {review.selectedId && (
        <Suspense fallback={null}>
          <VerificationDrawer
            requestId={review.selectedId}
            openerElement={review.detailOpenerRef.current}
            actionMessage={review.actionMessage}
            detail={review.detail}
            loading={review.detailLoading}
            error={review.detailError}
            actionError={review.actionError}
            role={session.role as PlatformRole}
            user={session.user}
            reviewNote={review.reviewNote}
            busy={review.busy}
            documentUrls={review.documentUrls}
            openingDocumentId={review.openingDocumentId}
            onReviewNoteChange={review.setReviewNote}
            onPreviewDocument={(document) => void review.previewDocument(document)}
            onRetry={() => void review.loadDetail(review.selectedId!, false, false)}
            onClose={review.closeDetail}
            onReviewAction={review.beginReviewAction}
          />
        </Suspense>
      )}

      {review.pendingReview && (
        <Suspense fallback={null}>
          <ReviewConfirmationDialog
            intent={review.pendingReview}
            busy={review.busy}
            onCancel={() => review.setPendingReview(null)}
            onConfirm={() => void review.confirmReviewAction()}
          />
        </Suspense>
      )}
    </>
  );
}
