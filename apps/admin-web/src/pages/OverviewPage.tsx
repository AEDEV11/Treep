import { AlertCircle, ArrowUpRight, CheckCircle2, Clock3, FileCheck2, LockKeyhole, RefreshCw, ShieldCheck, type LucideIcon } from "lucide-react";
import type { DashboardCounts, RequestRow } from "../types";
import { EmptyState, MetricCard } from "../components/AdminUI";
import { VerificationTable, TableLoading } from "../components/VerificationTable";

type Metric = { label: string; value: number; description: string; tone: "blue" | "gold" | "violet" | "green" | "red" | "slate"; icon: LucideIcon };

export default function OverviewPage({
  counts,
  dashboardLoading,
  dashboardError,
  onRetryDashboard,
  recentRows,
  recentLoading,
  recentError,
  onRetryRecent,
  onOpenDetail,
  onViewAll,
  detailLoading,
}: {
  counts: DashboardCounts;
  dashboardLoading: boolean;
  dashboardError: string | null;
  onRetryDashboard: () => void;
  recentRows: RequestRow[];
  recentLoading: boolean;
  recentError: string | null;
  onRetryRecent: () => void;
  onOpenDetail: (id: string) => void;
  onViewAll: () => void;
  detailLoading: boolean;
}) {
  const cards: Metric[] = [
    { label: "Awaiting review", value: counts.SUBMITTED ?? 0, description: "Submitted and ready for review", tone: "blue", icon: Clock3 },
    { label: "Under review", value: counts.UNDER_REVIEW ?? 0, description: "Currently being assessed", tone: "violet", icon: FileCheck2 },
    { label: "Needs information", value: counts.ADDITIONAL_INFORMATION_REQUIRED ?? 0, description: "Waiting on applicant details", tone: "gold", icon: AlertCircle },
    { label: "Approved", value: counts.APPROVED ?? 0, description: "Verification approved", tone: "green", icon: CheckCircle2 },
    { label: "Rejected", value: counts.REJECTED ?? 0, description: "Not approved after review", tone: "red", icon: ShieldCheck },
    { label: "Suspended", value: counts.SUSPENDED ?? 0, description: "Operator access suspended", tone: "slate", icon: LockKeyhole },
  ];

  return (
    <div className="overview-page">
      <section className="metrics-section" aria-labelledby="metrics-title">
        <div className="section-heading section-heading--compact"><div><h3 id="metrics-title">Verification status</h3><p>Current counts from the verification service.</p></div><button className="icon-button icon-button--subtle" type="button" onClick={onRetryDashboard} disabled={dashboardLoading} aria-label="Refresh verification status"><RefreshCw className={dashboardLoading ? "icon-spin" : ""} aria-hidden="true" /></button></div>
        {dashboardError ? (
          <div className="section-error"><EmptyState icon={AlertCircle} title="Status counts couldn’t load" description={dashboardError} action={<button className="button button--secondary" type="button" onClick={onRetryDashboard}>Try again</button>} /></div>
        ) : (
          <div className="dashboard-grid">
            {cards.map((card) => <MetricCard key={card.label} {...card} loading={dashboardLoading} />)}
          </div>
        )}
      </section>

      <section className="content-card recent-section" aria-labelledby="recent-title">
        <div className="section-heading"><div><p className="eyebrow"><span className="eyebrow__line" />LATEST ACTIVITY</p><h3 id="recent-title">Recent applications</h3><p>The latest verification requests in the review queue.</p></div><button className="button button--secondary" type="button" onClick={onViewAll}>View all applications<ArrowUpRight aria-hidden="true" /></button></div>
        {recentError ? <EmptyState icon={AlertCircle} title="Recent applications couldn’t load" description={recentError} action={<button className="button button--secondary" type="button" onClick={onRetryRecent}>Try again</button>} />
          : recentLoading ? <TableLoading rows={3} />
            : recentRows.length === 0 ? <EmptyState title="No verification applications yet" description="New applications will appear here when they are submitted." />
              : <VerificationTable rows={recentRows} onOpen={onOpenDetail} disabled={detailLoading} compact />}
      </section>
    </div>
  );
}
