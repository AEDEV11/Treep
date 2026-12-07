import { useId, useState, type ReactNode } from "react";
import { BusFront, CalendarDays, CarFront, Search } from "lucide-react";

export type OperationsRow = Record<string, unknown>;

function nestedRecord(value: unknown): OperationsRow | null {
  return typeof value === "object" && value !== null && !Array.isArray(value)
    ? value as OperationsRow
    : null;
}

function timestamp(value: unknown) {
  if (typeof value === "number" && Number.isFinite(value)) return value;
  if (typeof value !== "string" || !value.trim()) return null;
  const parsed = Date.parse(value);
  return Number.isFinite(parsed) ? parsed : null;
}

export function formatDateTime(value: unknown) {
  const time = timestamp(value);
  if (time === null) return typeof value === "string" ? value : "Time not available";
  return new Intl.DateTimeFormat("en-PH", {
    timeZone: "Asia/Manila",
    weekday: "short",
    month: "short",
    day: "numeric",
    year: "numeric",
    hour: "numeric",
    minute: "2-digit",
  }).format(time);
}

function readableStatus(value: string) {
  return value
    .replaceAll(/[_-]+/g, " ")
    .toLowerCase()
    .replace(/\b\w/g, (letter) => letter.toUpperCase());
}

function phpFromCentavos(value: unknown) {
  if (typeof value !== "number" || !Number.isSafeInteger(value) || value < 0) return "—";
  return new Intl.NumberFormat("en-PH", {
    style: "currency",
    currency: "PHP",
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(value / 100);
}

function routeStopName(value: unknown) {
  const stop = nestedRecord(value);
  return String(stop?.localityName ?? stop?.name ?? stop?.label ?? "—");
}

function valueForColumn(key: string, row: OperationsRow) {
  if (key === "origin") {
    const stops = Array.isArray(row.stops) ? row.stops : [];
    return routeStopName(row.origin ?? stops[0]);
  }
  if (key === "destination") {
    const stops = Array.isArray(row.stops) ? row.stops : [];
    return routeStopName(row.destination ?? stops.at(-1));
  }
  if (key === "fare") {
    const fares = Array.isArray(row.fares) ? row.fares : [];
    return phpFromCentavos(nestedRecord(fares[0])?.centavos ?? row.fare);
  }
  if (key === "totalFareCentavos") return phpFromCentavos(row[key]);
  if (key === "departureAt" || key === "arrivalAt" || key === "cutoffAt") return formatDateTime(row[key]);
  const value = row[key];
  if (value === null || value === undefined || value === "") return "—";
  if (typeof value === "boolean") return value ? "Yes" : "No";
  if (key === "status" && typeof value === "string") return readableStatus(value);
  if (Array.isArray(value)) return value.map((item) => String(item)).join(", ");
  if (typeof value === "object") return "—";
  return String(value);
}

function statusKind(value: unknown) {
  const normalized = String(value ?? "").toUpperCase();
  if (["ACTIVE", "APPROVED", "PUBLISHED", "ELIGIBLE", "CONFIRMED"].includes(normalized)) return "success";
  if (["DRAFT", "SUBMITTED", "UNDER_REVIEW", "BOOKING_CLOSED", "PENDING"].includes(normalized)) return "warning";
  if (["INACTIVE", "REVOKED", "SUSPENDED", "REJECTED", "CANCELLED", "EXPIRED"].includes(normalized)) return "danger";
  return "neutral";
}

export function StatusBadge({ value }: { value: unknown }) {
  const label = typeof value === "string" ? readableStatus(value) : String(value ?? "Unknown");
  return <span className={`status-badge status-badge--${statusKind(value)}`}>{label}</span>;
}

export function EmptyState({ title, message }: { title: string; message: string }) {
  return (
    <div className="empty-state">
      <span className="empty-state-icon"><CalendarDays aria-hidden="true" /></span>
      <h3>{title}</h3>
      <p>{message}</p>
    </div>
  );
}

export function DataTable({
  title,
  columns,
  rows,
  action,
  emptyMessage,
  className = "",
}: {
  title: string;
  columns: Array<[string, string]>;
  rows: OperationsRow[];
  action?: (row: OperationsRow) => ReactNode;
  emptyMessage?: string;
  className?: string;
}) {
  const headingId = useId();
  const searchId = useId();
  const statusId = useId();
  const [query, setQuery] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const statusValues = [...new Set(rows
    .map((row) => row.status)
    .filter((status): status is string => typeof status === "string"))].sort();
  const normalizedQuery = query.trim().toLocaleLowerCase();
  const visibleRows = rows.filter((row) => {
    const matchesText = !normalizedQuery
      || columns.some(([key]) => valueForColumn(key, row).toLocaleLowerCase().includes(normalizedQuery));
    const matchesStatus = statusFilter === "ALL" || row.status === statusFilter;
    return matchesText && matchesStatus;
  });

  return (
    <section className={`data-panel ${className}`}>
      <div className="data-panel-heading">
        <div><p className="eyebrow">RECORDS</p><h2 id={headingId}>{title}</h2></div>
        <span className="record-count">{visibleRows.length} {visibleRows.length === 1 ? "record" : "records"}</span>
      </div>
      {rows.length > 0 && (
        <search className="table-controls" aria-label={`Search and filter ${title.toLowerCase()}`}>
          <label className="table-search" htmlFor={searchId}>
            <Search aria-hidden="true" />
            <span className="visually-hidden">Search {title.toLowerCase()}</span>
            <input id={searchId} type="search" autoComplete="off" value={query} onChange={(event) => setQuery(event.target.value)} placeholder={`Search ${title.toLowerCase()}`} />
          </label>
          {statusValues.length > 0 && (
            <label className="table-status-filter" htmlFor={statusId}>
              <span>Status</span>
              <select id={statusId} value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
                <option value="ALL">All statuses</option>
                {statusValues.map((status) => <option value={status} key={status}>{readableStatus(status)}</option>)}
              </select>
            </label>
          )}
        </search>
      )}
      {rows.length === 0 ? (
        <EmptyState title={`No ${title.toLowerCase()} yet`} message={emptyMessage ?? "When records are available, they will appear here."} />
      ) : visibleRows.length === 0 ? (
        <EmptyState title={`No matching ${title.toLowerCase()}`} message="Change the search text or status filter to see more records." />
      ) : (
        <>
          <p className="table-scroll-hint">On smaller screens, scroll this table horizontally to see every column.</p>
          <div className="table-scroll" role="region" aria-labelledby={headingId} tabIndex={0}>
            <table>
              <caption className="visually-hidden">{title}</caption>
              <thead>
                <tr>
                  {columns.map(([, label]) => <th scope="col" key={label}>{label}</th>)}
                  {action && <th scope="col">Action</th>}
                </tr>
              </thead>
              <tbody>
                {visibleRows.map((row, index) => (
                  <tr key={String(row.id ?? row.uid ?? index)}>
                    {columns.map(([key, label], columnIndex) => {
                      const value = key === "status"
                        ? <StatusBadge value={row[key]} />
                        : valueForColumn(key, row);
                      return columnIndex === 0
                        ? <th scope="row" data-label={label} key={key}>{value}</th>
                        : <td data-label={label} key={key}>{value}</td>;
                    })}
                    {action && <td data-label="Action">{action(row)}</td>}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </section>
  );
}

export function TripSchedule({
  rows,
  action,
  title = "Trip schedule",
  emptyTitle = "No trips scheduled",
  emptyMessage = "Trips will appear here when they are available for this Partner workspace.",
  highlightNext = false,
}: {
  rows: OperationsRow[];
  action?: (row: OperationsRow) => ReactNode;
  title?: string;
  emptyTitle?: string;
  emptyMessage?: string;
  highlightNext?: boolean;
}) {
  const [query, setQuery] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const statuses = [...new Set(rows
    .map((row) => row.status)
    .filter((status): status is string => typeof status === "string"))].sort();
  const normalizedQuery = query.trim().toLocaleLowerCase();
  const visibleRows = rows
    .filter((row) => {
      const searchable = ["routeName", "driverName", "plate", "status"]
        .map((key) => valueForColumn(key, row))
        .join(" ")
        .toLocaleLowerCase();
      return (!normalizedQuery || searchable.includes(normalizedQuery))
        && (statusFilter === "ALL" || row.status === statusFilter);
    })
    .sort((left, right) => (timestamp(left.departureAt) ?? Number.MAX_SAFE_INTEGER)
      - (timestamp(right.departureAt) ?? Number.MAX_SAFE_INTEGER));

  return (
    <section className="trip-schedule" aria-labelledby="trip-schedule-title">
      <div className="trip-schedule-heading">
        <div><p className="eyebrow">DEPARTURES</p><h2 id="trip-schedule-title">{title}</h2></div>
        {rows.length > 0 && <span className="record-count">{visibleRows.length} {visibleRows.length === 1 ? "trip" : "trips"}</span>}
      </div>
      {rows.length > 0 && (
        <search className="table-controls" aria-label="Search and filter trips">
          <label className="table-search" htmlFor="trip-search">
            <Search aria-hidden="true" /><span className="visually-hidden">Search trips</span>
            <input id="trip-search" type="search" autoComplete="off" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search trips" />
          </label>
          {statuses.length > 0 && (
            <label className="table-status-filter" htmlFor="trip-status-filter">
              <span>Status</span>
              <select id="trip-status-filter" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
                <option value="ALL">All statuses</option>
                {statuses.map((status) => <option value={status} key={status}>{readableStatus(status)}</option>)}
              </select>
            </label>
          )}
        </search>
      )}
      {rows.length === 0 ? (
        <EmptyState title={emptyTitle} message={emptyMessage} />
      ) : visibleRows.length === 0 ? (
        <EmptyState title="No matching trips" message="Change the search text or status filter to see more trips." />
      ) : (
        <ol className="trip-card-list">
          {visibleRows.map((row, index) => {
            const departure = timestamp(row.departureAt);
            const isNext = highlightNext && index === 0;
            return (
              <li key={String(row.id ?? index)}>
                <article className={`trip-card${isNext ? " trip-card--next" : ""}`}>
                  <div className="trip-card-main">
                    {isNext && <p className="next-departure-label">Next upcoming departure</p>}
                    <div className="trip-card-route">
                      <span className="trip-route-icon"><BusFront aria-hidden="true" /></span>
                      <div><p className="eyebrow">ROUTE</p><h3>{String(row.routeName ?? "Route details unavailable")}</h3></div>
                    </div>
                    <StatusBadge value={row.status} />
                    <dl className="trip-card-details">
                      <div><dt><CalendarDays aria-hidden="true" />Departure</dt><dd>
                        {departure === null
                          ? "Time not available"
                          : <time dateTime={new Date(departure).toISOString()}>{formatDateTime(departure)}</time>}
                      </dd></div>
                      <div><dt><CarFront aria-hidden="true" />Vehicle</dt><dd>{String(row.plate ?? "Not assigned")}</dd></div>
                      {typeof row.driverName === "string" && row.driverName.length > 0 && (
                        <div><dt>Driver</dt><dd>{row.driverName}</dd></div>
                      )}
                    </dl>
                  </div>
                  {action && <div className="trip-card-actions">{action(row)}</div>}
                </article>
              </li>
            );
          })}
        </ol>
      )}
    </section>
  );
}

export function VehicleCards({ rows }: { rows: OperationsRow[] }) {
  if (rows.length === 0) {
    return <EmptyState title="No vehicles registered" message="Register a vehicle to see its plate, passenger capacity, and current status here." />;
  }
  return (
    <section className="vehicle-card-list" aria-label="Vehicles">
      {rows.map((row, index) => (
        <article className="vehicle-card" key={String(row.id ?? index)}>
          <span className="vehicle-card-icon"><CarFront aria-hidden="true" /></span>
          <div className="vehicle-card-title"><h3>{String(row.label ?? "Vehicle")}</h3><span>{String(row.plate ?? "Plate not available")}</span></div>
          <StatusBadge value={row.status} />
          <dl>
            <div><dt>Passenger seats</dt><dd>{typeof row.seatCapacity === "number" ? row.seatCapacity : "—"}</dd></div>
            <div><dt>Record revision</dt><dd>{typeof row.revision === "number" ? row.revision : "—"}</dd></div>
          </dl>
        </article>
      ))}
    </section>
  );
}
