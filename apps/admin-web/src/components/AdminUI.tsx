import type { ReactNode } from "react";
import { AlertCircle, CheckCircle2, Circle, Clock3, FileCheck2, HelpCircle, ShieldAlert, XCircle, type LucideIcon } from "lucide-react";
import type { Status } from "../types";

type StatusBadgeProps = { status: Status | string };

const statusDetails: Record<string, { label: string; tone: string; icon: LucideIcon }> = {
  DRAFT: { label: "Draft", tone: "neutral", icon: Circle },
  SUBMITTED: { label: "Submitted", tone: "warning", icon: Clock3 },
  UNDER_REVIEW: { label: "Under review", tone: "info", icon: FileCheck2 },
  ADDITIONAL_INFORMATION_REQUIRED: { label: "Needs information", tone: "warning", icon: HelpCircle },
  APPROVED: { label: "Approved", tone: "success", icon: CheckCircle2 },
  REJECTED: { label: "Rejected", tone: "danger", icon: XCircle },
  SUSPENDED: { label: "Suspended", tone: "danger", icon: ShieldAlert },
  EXPIRED: { label: "Expired", tone: "neutral", icon: AlertCircle },
};

export function StatusBadge({ status }: StatusBadgeProps) {
  const details = statusDetails[status] ?? { label: humanize(status), tone: "neutral", icon: Circle };
  const Icon = details.icon;
  return <span className={`status-badge status-badge--${details.tone}`}><Icon aria-hidden="true" />{details.label}</span>;
}

type MetricCardProps = {
  label: string;
  value: number;
  description: string;
  tone: "blue" | "gold" | "violet" | "green" | "red" | "slate";
  icon: LucideIcon;
  loading?: boolean;
};

export function MetricCard({ label, value, description, tone, icon: Icon, loading = false }: MetricCardProps) {
  return (
    <article className={`metric-card metric-card--${tone}`} aria-label={`${label}: ${loading ? "loading" : value}`}>
      <span className="metric-card__icon"><Icon aria-hidden="true" /></span>
      <div className="metric-card__copy">
        <span className="metric-card__label">{label}</span>
        {loading ? <span className="skeleton metric-card__skeleton" aria-label="Loading count" /> : <strong>{value.toLocaleString("en-PH")}</strong>}
        <span className="metric-card__description">{description}</span>
      </div>
    </article>
  );
}

export function EmptyState({ icon: Icon = FileCheck2, title, description, action }: {
  icon?: LucideIcon;
  title: string;
  description: string;
  action?: ReactNode;
}) {
  return (
    <div className="empty-state">
      <span className="empty-state__icon"><Icon aria-hidden="true" /></span>
      <strong>{title}</strong>
      <p>{description}</p>
      {action && <div className="empty-state__action">{action}</div>}
    </div>
  );
}

export function InlineAlert({ tone, children, onDismiss }: {
  tone: "error" | "success" | "info";
  children: ReactNode;
  onDismiss?: () => void;
}) {
  return (
    <div className={`inline-alert inline-alert--${tone}`} role={tone === "error" ? "alert" : "status"}>
      {children}
      {onDismiss && <button className="inline-alert__dismiss" type="button" aria-label="Dismiss message" onClick={onDismiss}>×</button>}
    </div>
  );
}

export function humanize(value: string): string {
  return value.replace(/([a-z])([A-Z])/g, "$1 $2").replaceAll("_", " ").replace(/^./, (character) => character.toUpperCase());
}
