import type { FormEvent } from "react";
import { AlertCircle, ArrowRight, CalendarDays, Search } from "lucide-react";
import type { AdminFilters, RequestRow, Status } from "../types";
import { EmptyState, humanize } from "../components/AdminUI";
import { VerificationTable, TableLoading } from "../components/VerificationTable";

const statusOptions: Array<"ALL" | Status> = ["ALL", "SUBMITTED", "UNDER_REVIEW", "ADDITIONAL_INFORMATION_REQUIRED", "APPROVED", "REJECTED", "SUSPENDED"];
const partnerTypes: AdminFilters["partnerType"][] = ["ALL", "INDEPENDENT_DRIVER", "FLEET_OPERATOR"];

export default function VerificationQueuePage({
  rows,
  loading,
  error,
  filters,
  appliedFilters,
  nextCursor,
  pageIndex,
  detailLoading,
  onFilterChange,
  onApplyFilters,
  onRetry,
  onOpenDetail,
  onChangePage,
}: {
  rows: RequestRow[];
  loading: boolean;
  error: string | null;
  filters: AdminFilters;
  appliedFilters: AdminFilters;
  nextCursor: string | null;
  pageIndex: number;
  detailLoading: boolean;
  onFilterChange: (key: keyof AdminFilters, value: string) => void;
  onApplyFilters: (event: FormEvent<HTMLFormElement>) => void;
  onRetry: () => void;
  onOpenDetail: (id: string) => void;
  onChangePage: (direction: "previous" | "next") => void;
}) {
  const hasFilters = appliedFilters.status !== "ALL"
    || appliedFilters.partnerType !== "ALL"
    || Boolean(appliedFilters.search)
    || Boolean(appliedFilters.submittedAfter)
    || Boolean(appliedFilters.submittedBefore);

  return (
    <section className="content-card queue-section" aria-labelledby="queue-title">
      <div className="section-heading queue-heading"><div><p className="eyebrow"><span className="eyebrow__line" />REVIEW QUEUE</p><h3 id="queue-title">Verification applications</h3><p>Filter and review applicant information, submitted documents, and decisions.</p></div><span className="queue-count">{loading ? "Loading" : `${rows.length} on this page`}</span></div>

      <form className="filter-bar" onSubmit={onApplyFilters}>
        <label className="filter-field"><span>Status</span><select value={filters.status} onChange={(event) => onFilterChange("status", event.target.value)}>{statusOptions.map((item) => <option key={item} value={item}>{item === "ALL" ? "All statuses" : humanize(item)}</option>)}</select></label>
        <label className="filter-field"><span>Partner type</span><select value={filters.partnerType} onChange={(event) => onFilterChange("partnerType", event.target.value)}>{partnerTypes.map((item) => <option key={item} value={item}>{item === "ALL" ? "All partner types" : humanize(item)}</option>)}</select></label>
        <label className="filter-field filter-field--search"><span>Applicant name</span><span className="input-with-icon"><Search aria-hidden="true" /><input value={filters.search} maxLength={60} onChange={(event) => onFilterChange("search", event.target.value)} placeholder="Search applicant" aria-describedby="search-hint" /></span><small id="search-hint">2–60 characters. Can’t be combined with dates.</small></label>
        <label className="filter-field"><span>Submitted after</span><span className="input-with-icon"><CalendarDays aria-hidden="true" /><input type="date" value={filters.submittedAfter} onChange={(event) => onFilterChange("submittedAfter", event.target.value)} /></span></label>
        <label className="filter-field"><span>Submitted before</span><span className="input-with-icon"><CalendarDays aria-hidden="true" /><input type="date" value={filters.submittedBefore} onChange={(event) => onFilterChange("submittedBefore", event.target.value)} /></span></label>
        <button className="button button--primary filter-submit" type="submit" disabled={loading}><Search aria-hidden="true" />Apply filters</button>
      </form>

      {error ? <EmptyState icon={AlertCircle} title="Applications couldn’t load" description={error} action={<button className="button button--secondary" type="button" onClick={onRetry}>Try again</button>} />
        : loading ? <TableLoading rows={5} />
          : rows.length === 0 ? <EmptyState
            title={hasFilters ? "No matching applications" : "No verification applications yet"}
            description={hasFilters ? "Try adjusting the filters and search again." : "Applications will appear here when they are submitted."}
          />
            : <VerificationTable rows={rows} onOpen={onOpenDetail} disabled={detailLoading} />}

      {!error && !loading && rows.length > 0 && <nav className="pagination" aria-label="Verification request pages">
        <button className="button button--tertiary" type="button" onClick={() => onChangePage("previous")} disabled={pageIndex === 0}><ArrowRight className="pagination__previous" aria-hidden="true" />Previous</button>
        <span>Page <strong>{pageIndex + 1}</strong><span className="pagination__separator">·</span>20 per page</span>
        <button className="button button--tertiary" type="button" onClick={() => onChangePage("next")} disabled={!nextCursor}>Next<ArrowRight aria-hidden="true" /></button>
      </nav>}
    </section>
  );
}
