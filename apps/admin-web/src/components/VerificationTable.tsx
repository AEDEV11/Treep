import { ArrowUpRight, FileText } from "lucide-react";
import type { RequestRow } from "../types";
import { StatusBadge } from "./AdminUI";
import { formatDate, initialsFor } from "../utils/presentation";

export function VerificationTable({ rows, onOpen, disabled, compact = false }: {
  rows: RequestRow[];
  onOpen: (id: string) => void;
  disabled: boolean;
  compact?: boolean;
}) {
  return (
    <div className={`table-wrap ${compact ? "table-wrap--compact" : ""}`}>
      <table className="requests-table">
        <thead><tr><th scope="col">Applicant</th><th scope="col">Partner type</th><th scope="col">Documents</th><th scope="col">Submitted</th><th scope="col">Status</th><th scope="col"><span className="visually-hidden">Actions</span></th></tr></thead>
        <tbody>{rows.map((row) => (
          <tr key={row.requestId}>
            <td data-label="Applicant"><span className="applicant-cell"><span className="avatar avatar--applicant" aria-hidden="true">{initialsFor(row.applicantName)}</span><span><strong>{row.applicantName || "Name not provided"}</strong><small>{row.applicantEmail || humanizePartner(row.partnerType)}</small></span></span></td>
            <td data-label="Partner type">{humanizePartner(row.partnerType)}</td>
            <td data-label="Documents"><span className="document-count"><FileText aria-hidden="true" />{row.documentCount}</span></td>
            <td data-label="Submitted">{formatDate(row.submittedAt)}</td>
            <td data-label="Status"><StatusBadge status={row.status} /></td>
            <td data-label="Action"><button className="table-action" type="button" data-detail-request-id={row.requestId} onClick={() => onOpen(row.requestId)} disabled={disabled}>View details<ArrowUpRight aria-hidden="true" /></button></td>
          </tr>
        ))}</tbody>
      </table>
    </div>
  );
}

function humanizePartner(value: string): string {
  return value.replaceAll("_", " ").replace(/^./, (character) => character.toUpperCase());
}

export function TableLoading({ rows }: { rows: number }) {
  return <div className="table-loading" role="status" aria-label="Loading applications">{Array.from({ length: rows }, (_, index) => <div className="table-loading__row" key={index}><span className="skeleton" /><span className="skeleton" /><span className="skeleton" /></div>)}</div>;
}
