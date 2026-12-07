export function journeyProgress(scrollY: number, viewportHeight: number, start: number, end: number): number {
  const travel = end - start - viewportHeight * 0.45;
  if (travel <= 0) return 1;
  return Math.max(0, Math.min(1, (scrollY + viewportHeight * 0.38 - start) / travel));
}
