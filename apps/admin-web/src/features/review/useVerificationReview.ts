import { useCallback, useEffect, useRef, useState, type MutableRefObject } from "react";
import type { AdminFilters, RequestRow, ReviewIntent, VerificationDetail } from "../../types";
import type { AdminRepository } from "../../data/firebaseAdminRepository";
import { messageFor } from "../../auth/adminAuthorization";

export function useVerificationReview({
  repository,
  currentAuthUid,
  rows,
  recentRows,
  loadDashboard,
  loadRecentApplications,
  loadList,
  cursorStack,
  pageIndex,
  filters,
}: {
  repository: AdminRepository;
  currentAuthUid: MutableRefObject<string | null>;
  rows: RequestRow[];
  recentRows: RequestRow[];
  loadDashboard: () => Promise<void>;
  loadRecentApplications: () => Promise<void>;
  loadList: (cursor: string | null, filters: AdminFilters) => Promise<void>;
  cursorStack: Array<string | null>;
  pageIndex: number;
  filters: AdminFilters;
}) {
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
  const [busy, setBusy] = useState(false);
  const objectUrls = useRef<string[]>([]);
  const detailRequestSequence = useRef(0);
  const actionRequestSequence = useRef(0);
  const activeRequestId = useRef<string | null>(null);
  const detailOpenerRef = useRef<HTMLElement | null>(null);

  const clearDocumentUrls = useCallback(() => {
    objectUrls.current.forEach((url) => URL.revokeObjectURL(url));
    objectUrls.current = [];
    setDocumentUrls({});
  }, []);

  const loadDetail = useCallback(async (requestId: string, startReview = true, captureOpener = true) => {
    const uid = currentAuthUid.current;
    const sequence = ++detailRequestSequence.current;
    if (activeRequestId.current !== requestId) clearDocumentUrls();
    activeRequestId.current = requestId;
    const isCurrentRequest = () => sequence === detailRequestSequence.current
      && uid === currentAuthUid.current
      && activeRequestId.current === requestId;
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
        await repository.call("startVerificationReview", { requestId });
      }
      if (!isCurrentRequest()) return;
      const current = await repository.call<VerificationDetail>("getVerificationDetail", { requestId });
      if (!isCurrentRequest()) return;
      setDetail(current);
      setReviewNote("");
    } catch (error) {
      if (!isCurrentRequest()) return;
      setDetailError(messageFor(error));
    } finally {
      if (isCurrentRequest()) setDetailLoading(false);
    }
  }, [clearDocumentUrls, currentAuthUid, recentRows, repository, rows]);

  const previewDocument = useCallback(async (document: VerificationDetail["documents"][number]) => {
    const uid = currentAuthUid.current;
    const requestId = activeRequestId.current;
    if (!requestId) return;
    const isCurrentRequest = () => uid === currentAuthUid.current && requestId === activeRequestId.current;
    setOpeningDocumentId(document.documentId);
    setActionError(null);
    try {
      const bytes = await repository.readPrivateDocument(document.storagePath, 10 * 1024 * 1024);
      if (!isCurrentRequest()) return;
      const url = URL.createObjectURL(new Blob([bytes], { type: document.contentType }));
      objectUrls.current.push(url);
      setDocumentUrls((current) => {
        const previous = current[document.documentId];
        if (previous) URL.revokeObjectURL(previous);
        return { ...current, [document.documentId]: url };
      });
    } catch (error) {
      if (!isCurrentRequest()) return;
      setActionError(messageFor(error));
    } finally {
      if (isCurrentRequest()) setOpeningDocumentId(null);
    }
  }, [currentAuthUid, repository]);

  const beginReviewAction = useCallback((action: string, label: string) => {
    const reason = reviewNote.trim();
    if (!reason) {
      setActionError("Enter a review reason before continuing.");
      return;
    }
    setActionError(null);
    setPendingReview({ action, label, reason });
  }, [reviewNote]);

  const confirmReviewAction = useCallback(async () => {
    if (!pendingReview || !detail || busy) return;
    const uid = currentAuthUid.current;
    const requestId = detail.request.requestId;
    const sequence = ++actionRequestSequence.current;
    const isCurrentAction = () => sequence === actionRequestSequence.current
      && uid === currentAuthUid.current
      && activeRequestId.current === requestId;
    setBusy(true);
    setActionError(null);
    setActionMessage(null);
    try {
      const reasonPayload = pendingReview.action === "requestAdditionalInformation"
        ? { additionalInformation: pendingReview.reason }
        : { reason: pendingReview.reason };
      await repository.call(pendingReview.action, { requestId, ...reasonPayload });
      if (!isCurrentAction()) return;
      setPendingReview(null);
      await Promise.all([
        loadDashboard(),
        loadRecentApplications(),
        loadList(cursorStack[pageIndex] ?? null, filters),
      ]);
      if (!isCurrentAction()) return;
      await loadDetail(requestId, false, false);
      if (isCurrentAction()) setActionMessage(`${pendingReview.label} was recorded.`);
    } catch (error) {
      if (isCurrentAction()) setActionError(messageFor(error));
    } finally {
      if (isCurrentAction()) setBusy(false);
    }
  }, [busy, currentAuthUid, cursorStack, detail, filters, loadDashboard, loadDetail, loadList, loadRecentApplications, pageIndex, pendingReview, repository]);

  const reset = useCallback(() => {
    detailRequestSequence.current += 1;
    actionRequestSequence.current += 1;
    activeRequestId.current = null;
    clearDocumentUrls();
    setSelectedId(null);
    setDetail(null);
    setDetailLoading(false);
    setDetailError(null);
    setReviewNote("");
    setActionMessage(null);
    setActionError(null);
    setPendingReview(null);
    setOpeningDocumentId(null);
    setBusy(false);
  }, [clearDocumentUrls]);

  useEffect(() => () => objectUrls.current.forEach((url) => URL.revokeObjectURL(url)), []);

  const closeDetail = useCallback(() => {
    detailRequestSequence.current += 1;
    actionRequestSequence.current += 1;
    activeRequestId.current = null;
    clearDocumentUrls();
    setSelectedId(null);
    setDetail(null);
    setDetailLoading(false);
    setDetailError(null);
    setActionError(null);
    setPendingReview(null);
    setOpeningDocumentId(null);
    setBusy(false);
  }, [clearDocumentUrls]);

  return {
    selectedId,
    detail,
    detailLoading,
    detailError,
    reviewNote,
    setReviewNote,
    actionMessage,
    setActionMessage,
    actionError,
    setActionError,
    pendingReview,
    setPendingReview,
    documentUrls,
    openingDocumentId,
    busy,
    detailOpenerRef,
    loadDetail,
    previewDocument,
    beginReviewAction,
    confirmReviewAction,
    closeDetail,
    reset,
  };
}
