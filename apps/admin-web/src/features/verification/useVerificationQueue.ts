import { useCallback, useEffect, useRef, useState, type FormEvent } from "react";
import type { User } from "firebase/auth";
import type { AdminFilters, PlatformRole, RequestRow } from "../../types";
import { hasVerificationReviewAccess, messageFor } from "../../auth/adminAuthorization";
import type { AdminRepository } from "../../data/firebaseAdminRepository";

const emptyFilters: AdminFilters = { status: "ALL", partnerType: "ALL", search: "", submittedAfter: "", submittedBefore: "" };

export function useVerificationQueue({
  repository,
  user,
  role,
}: {
  repository: AdminRepository;
  user: User | null;
  role: PlatformRole | null;
}) {
  const [rows, setRows] = useState<RequestRow[]>([]);
  const [queueLoading, setQueueLoading] = useState(true);
  const [listError, setListError] = useState<string | null>(null);
  const [draftFilters, setDraftFilters] = useState<AdminFilters>(emptyFilters);
  const [filters, setFilters] = useState<AdminFilters>(emptyFilters);
  const [nextCursor, setNextCursor] = useState<string | null>(null);
  const [cursorStack, setCursorStack] = useState<Array<string | null>>([null]);
  const [pageIndex, setPageIndex] = useState(0);
  const [queryVersion, setQueryVersion] = useState(0);
  const listRequestSequence = useRef(0);
  const canReview = hasVerificationReviewAccess(role);

  const loadList = useCallback(async (cursor: string | null, selectedFilters: AdminFilters) => {
    if (!canReview) return;
    const sequence = ++listRequestSequence.current;
    setQueueLoading(true);
    setListError(null);
    try {
      const data = await repository.call<{ items: RequestRow[]; nextCursor: string | null }>("listVerificationRequests", {
        pageSize: 20,
        cursor,
        status: selectedFilters.status,
        partnerType: selectedFilters.partnerType,
        search: selectedFilters.search.trim(),
        ...(selectedFilters.submittedAfter ? { submittedAfter: new Date(`${selectedFilters.submittedAfter}T00:00:00`).getTime() } : {}),
        ...(selectedFilters.submittedBefore ? { submittedBefore: new Date(`${selectedFilters.submittedBefore}T23:59:59`).getTime() } : {}),
      });
      if (sequence !== listRequestSequence.current) return;
      setRows(data.items);
      setNextCursor(data.nextCursor);
    } catch (error) {
      if (sequence !== listRequestSequence.current) return;
      setRows([]);
      setNextCursor(null);
      setListError(messageFor(error));
    } finally {
      if (sequence === listRequestSequence.current) setQueueLoading(false);
    }
  }, [canReview, repository]);

  useEffect(() => {
    if (user && role && canReview) {
      void loadList(cursorStack[pageIndex] ?? null, filters);
    }
  }, [user, role, canReview, loadList, cursorStack, pageIndex, filters, queryVersion]);

  const applyFilters = useCallback((event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setCursorStack([null]);
    setPageIndex(0);
    setFilters({ ...draftFilters, search: draftFilters.search.trim() });
    setQueryVersion((version) => version + 1);
  }, [draftFilters]);

  const changePage = useCallback((direction: "previous" | "next") => {
    if (direction === "previous") {
      setPageIndex((current) => Math.max(0, current - 1));
      return;
    }
    if (!nextCursor) return;
    setCursorStack((current) => [...current.slice(0, pageIndex + 1), nextCursor]);
    setPageIndex((current) => current + 1);
  }, [nextCursor, pageIndex]);

  const loadCurrentPage = useCallback(() => loadList(cursorStack[pageIndex] ?? null, filters), [
    cursorStack,
    filters,
    loadList,
    pageIndex,
  ]);

  const reset = useCallback(() => {
    listRequestSequence.current += 1;
    setRows([]);
    setNextCursor(null);
    setCursorStack([null]);
    setPageIndex(0);
    setListError(null);
    setQueueLoading(true);
  }, []);

  return {
    rows,
    queueLoading,
    listError,
    draftFilters,
    setDraftFilters,
    filters,
    nextCursor,
    cursorStack,
    pageIndex,
    loadList,
    loadCurrentPage,
    applyFilters,
    changePage,
    reset,
  };
}
