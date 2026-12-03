import { useEffect, useRef } from "react";
import { ShieldCheck } from "lucide-react";
import type { ReviewIntent } from "../types";

export default function ReviewConfirmationDialog({ intent, busy, onCancel, onConfirm }: {
  intent: ReviewIntent;
  busy: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;
    if (!dialog.open) dialog.showModal();
    return () => { if (dialog.open) dialog.close(); };
  }, []);

  const explanation = intent.action === "approveVerification"
    ? "The application will be marked approved and the decision will be added to its review history."
    : intent.action === "rejectVerification"
      ? "The application will be marked rejected and the decision will be added to its review history."
      : intent.action === "requestAdditionalInformation"
        ? "The applicant will be asked for the information described in your note."
        : "The operator will be suspended and the action will be recorded in the audit history.";

  const destructive = intent.action === "rejectVerification" || intent.action === "suspendOperator";

  return <dialog className="review-dialog" ref={dialogRef} aria-labelledby="review-dialog-title" aria-describedby="review-dialog-description" onCancel={(event) => { event.preventDefault(); onCancel(); }}>
    <span className="review-dialog__icon"><ShieldCheck aria-hidden="true" /></span>
    <p className="eyebrow"><span className="eyebrow__line" />CONFIRM REVIEW ACTION</p>
    <h2 id="review-dialog-title">{intent.label}?</h2>
    <p id="review-dialog-description">{explanation}</p>
    <div className="review-dialog__reason"><strong>Review reason</strong><p>{intent.reason}</p></div>
    <div className="review-dialog__actions"><button className="button button--tertiary" type="button" disabled={busy} onClick={onCancel}>Cancel</button><button className={destructive ? "button button--danger" : "button button--primary"} type="button" disabled={busy} onClick={onConfirm}>{busy ? "Recording…" : `Confirm ${intent.label.toLowerCase()}`}</button></div>
  </dialog>;
}
