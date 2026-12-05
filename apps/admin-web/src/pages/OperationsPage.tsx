import { useEffect, useState } from "react";
import { EmptyState, humanize, StatusBadge } from "../components/AdminUI";

type Call = <Response>(name: string, data: Record<string, unknown>) => Promise<Response>;
type Row = {
  id: string;
  label: string;
  status: string | null;
  detail: string | null;
  kind: string | null;
  time: number | null;
};
type Page = { rows: Row[]; next: string | null };
const sections = [
  ["vehicles", "Vehicles"], ["drivers", "Drivers"], ["routes", "Routes"], ["trips", "Trips"], ["audit", "Audit history"],
] as const;
type Section = typeof sections[number][0];
const manilaTime = new Intl.DateTimeFormat("en-PH", {
  dateStyle: "medium", timeStyle: "short", timeZone: "Asia/Manila",
});

export default function OperationsPage({ call }: { call: Call }) {
  const [operator, setOperator] = useState<Row | null>(null);
  const [section, setSection] = useState<Section>("vehicles");
  const [cursor, setCursor] = useState<string | null>(null);
  const [page, setPage] = useState<Page | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);
  const [reload, setReload] = useState(0);

  useEffect(() => {
    let current = true;
    const request = operator
      ? call<Page>("listAdminOperatorRecords", { operatorId: operator.id, section, after: cursor })
      : call<Page>("listAdminOperators", { after: cursor });
    void request.then(result => {
      if (current) setPage(result);
    }).catch(() => {
      if (current) setError(true);
    }).finally(() => {
      if (current) setLoading(false);
    });
    return () => { current = false; };
  }, [call, operator, section, cursor, reload]);

  function reset() {
    setPage(null);
    setError(false);
    setLoading(true);
  }

  function showOperator(value: Row | null) {
    reset();
    setOperator(value);
    setSection("vehicles");
    setCursor(null);
  }

  function select(section: Section) {
    reset();
    setSection(section);
    setCursor(null);
  }

  const sectionName = sections.find(option => option[0] === section)?.[1];
  return (
    <section className="content-card queue-section" aria-labelledby="operations-title">
      <div className="section-heading queue-heading">
        <div>
          <h3 id="operations-title">{operator ? operator.label : "Operator directory"}</h3>
          {operator && <p>{humanize(operator.status ?? "Unknown")} · {humanize(operator.detail ?? "Unknown")}</p>}
        </div>
        {operator && <button className="button button--secondary" type="button" onClick={() => showOperator(null)}>All operators</button>}
      </div>

      {operator && <div className="filter-bar">
        <label className="filter-field">
          <span>Operational records</span>
          <select value={section} onChange={event => select(event.target.value as Section)}>
            {sections.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
          </select>
        </label>
      </div>}

      {loading && <p className="page-loading-placeholder" role="status">Loading operational records…</p>}
      {error && <EmptyState title="Operational records couldn’t load" description="Check your access and try again."
        action={<button className="button button--secondary" type="button" onClick={() => {
          reset();
          setReload(value => value + 1);
        }}>Try again</button>} />}
      {!loading && !error && page && page.rows.length === 0 &&
        <EmptyState title={operator ? `No ${sectionName?.toLowerCase()} on this page` : "No operators found"}
          description={page.next ? "Continue to the next page for more records." : "Operational records will appear here as they are added."} />}

      {!loading && !error && page && page.rows.length > 0 && <div className="table-wrap">
        <table className="requests-table" aria-label={operator ? sectionName : "Operators"}>
          <thead>
            <tr>
              <th scope="col">{operator ? "Record" : "Operator"}</th>
              <th scope="col">Status</th><th scope="col">Details</th>
              {operator && (section === "audit" || section === "trips") && <th scope="col">Philippine time</th>}
              {!operator && <th scope="col"><span className="visually-hidden">Actions</span></th>}
            </tr>
          </thead>
          <tbody>{page.rows.map(row => (
            <tr key={row.id}>
              <td data-label={operator ? "Record" : "Operator"}>
                <span className="applicant-cell"><span>
                  <strong>{section === "audit" && operator ? humanize(row.label) : row.label}</strong>
                  {row.kind && <small>{humanize(row.kind)}</small>}
                </span></span>
              </td>
              <td data-label="Status">{row.status ? <StatusBadge status={row.status} /> : "—"}</td>
              <td data-label="Details">{row.detail ? (!operator || section === "drivers" ? humanize(row.detail) : row.detail) : "—"}</td>
              {operator && (section === "audit" || section === "trips") &&
                <td data-label="Philippine time">{row.time === null ? "—" : manilaTime.format(row.time)}</td>}
              {!operator && <td data-label="Action">
                <button className="table-action" type="button" aria-label={`View ${row.label}`} onClick={() => showOperator(row)}>View records</button>
              </td>}
            </tr>
          ))}</tbody>
        </table>
      </div>}
      {!loading && !error && (cursor || page?.next) && <nav className="pagination" aria-label="Operational record pages">
        <button className="button button--tertiary" type="button" disabled={!cursor} onClick={() => { reset(); setCursor(null); }}>First page</button>
        <button className="button button--tertiary" type="button" disabled={!page?.next} onClick={() => {
          const next = page?.next;
          if (next) { reset(); setCursor(next); }
        }}>Next page</button>
      </nav>}
    </section>
  );
}
