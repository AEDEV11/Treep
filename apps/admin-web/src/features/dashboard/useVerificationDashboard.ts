import { useCallback, useEffect, useState, type MutableRefObject } from "react";
import type { User } from "firebase/auth";
import type { DashboardCounts, PlatformRole, RequestRow } from "../../types";
import { messageFor, hasVerificationReviewAccess } from "../../auth/adminAuthorization";
import type { AdminRepository } from "../../data/firebaseAdminRepository";

export function useVerificationDashboard({
  repository,
  user,
  role,
  currentAuthUid,
}: {
  repository: AdminRepository;
  user: User | null;
  role: PlatformRole | null;
  currentAuthUid: MutableRefObject<string | null>;
}) {
  const [counts, setCounts] = useState<DashboardCounts>({});
  const [dashboardLoading, setDashboardLoading] = useState(true);
  const [dashboardError, setDashboardError] = useState<string | null>(null);
  const [recentRows, setRecentRows] = useState<RequestRow[]>([]);
  const [recentLoading, setRecentLoading] = useState(true);
  const [recentError, setRecentError] = useState<string | null>(null);
  const canReview = hasVerificationReviewAccess(role);

  const loadDashboard = useCallback(async () => {
    if (!canReview) return;
    const uid = currentAuthUid.current;
    setDashboardLoading(true);
    setDashboardError(null);
    try {
      const data = await repository.call<{ counts: DashboardCounts }>("getVerificationDashboard");
      if (uid !== currentAuthUid.current) return;
      setCounts(data.counts);
    } catch (error) {
      if (uid !== currentAuthUid.current) return;
      setDashboardError(messageFor(error));
    } finally {
      if (uid === currentAuthUid.current) setDashboardLoading(false);
    }
  }, [canReview, currentAuthUid, repository]);

  const loadRecentApplications = useCallback(async () => {
    if (!canReview) return;
    const uid = currentAuthUid.current;
    setRecentLoading(true);
    setRecentError(null);
    try {
      const data = await repository.call<{ items: RequestRow[] }>("listVerificationRequests", {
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
  }, [canReview, currentAuthUid, repository]);

  const loadRecent = useCallback(() => {
    void loadDashboard();
    void loadRecentApplications();
  }, [loadDashboard, loadRecentApplications]);

  const reset = useCallback(() => {
    setCounts({});
    setRecentRows([]);
    setDashboardError(null);
    setRecentError(null);
    setDashboardLoading(true);
    setRecentLoading(true);
  }, []);

  useEffect(() => {
    if (user && role && canReview) loadRecent();
  }, [user, role, canReview, loadRecent]);

  return {
    counts,
    dashboardLoading,
    dashboardError,
    recentRows,
    recentLoading,
    recentError,
    loadDashboard,
    loadRecentApplications,
    loadRecent,
    reset,
  };
}
