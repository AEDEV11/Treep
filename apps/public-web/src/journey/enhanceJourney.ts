import { journeyPath } from "./journeyGeometry";
import { journeyProgress } from "./journeyProgress";

const journeyCleanups = new WeakMap<HTMLElement, () => void>();

export function enhanceJourney(): () => void {
  const home = document.querySelector<HTMLElement>(".home-page");
  if (home) journeyCleanups.get(home)?.();
  const svg = home?.querySelector<SVGSVGElement>(".journey-road__svg");
  const line = svg?.querySelector<SVGPathElement>(".journey-road__centerline");
  const van = svg?.querySelector<SVGGElement>(".journey-road__van");
  if (!home || !svg || !line || !van) return () => {};

  const sections = [...home.querySelectorAll<HTMLElement>(":scope > section")];
  const paths = [...svg.querySelectorAll<SVGPathElement>(":scope > path")];
  const origin = svg.querySelector<SVGCircleElement>(".journey-road__origin");
  const destination = svg.querySelector<SVGGElement>(".journey-road__destination");
  const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
  let pathLength = 0;
  let vanScale = 1;
  let start = 0;
  let end = 0;
  let frame = 0;
  let visible = !document.hidden;

  const draw = () => {
    frame = 0;
    if (!visible || !pathLength) return;
    const distance = reducedMotion.matches ? 0 : pathLength * journeyProgress(window.scrollY, window.innerHeight, start, end);
    const point = line.getPointAtLength(distance);
    const ahead = line.getPointAtLength(Math.min(pathLength, distance + 3));
    const behind = line.getPointAtLength(Math.max(0, distance - 3));
    const angle = Math.atan2(ahead.y - behind.y, ahead.x - behind.x) * 180 / Math.PI - 90;
    van.setAttribute("transform", `translate(${point.x} ${point.y}) rotate(${angle}) scale(${vanScale})`);
  };
  const schedule = () => { if (!frame && visible) frame = window.requestAnimationFrame(draw); };
  const measure = () => {
    const box = home.getBoundingClientRect();
    const width = home.clientWidth;
    vanScale = width < 720 ? 0.68 : width < 1024 ? 0.82 : 1;
    const height = home.scrollHeight;
    const stops = sections.map((section) => {
      const rect = section.getBoundingClientRect();
      return { top: rect.top - box.top, height: rect.height };
    });
    const d = journeyPath(width, stops);
    svg.setAttribute("viewBox", `0 0 ${width} ${height}`);
    paths.forEach((path) => path.setAttribute("d", d));
    pathLength = line.getTotalLength();
    const first = line.getPointAtLength(0);
    const last = line.getPointAtLength(pathLength);
    origin?.setAttribute("cx", String(first.x));
    origin?.setAttribute("cy", String(first.y));
    destination?.setAttribute("transform", `translate(${last.x} ${last.y})`);
    start = box.top + window.scrollY + first.y;
    end = box.top + window.scrollY + last.y;
    home.dataset.journeyReady = "true";
    schedule();
  };
  const observer = new ResizeObserver(measure);
  observer.observe(home);
  sections.forEach((section) => observer.observe(section));
  const onVisibility = () => { visible = !document.hidden; if (!visible) { window.cancelAnimationFrame(frame); frame = 0; } else schedule(); };
  window.addEventListener("scroll", schedule, { passive: true });
  window.addEventListener("resize", measure);
  document.addEventListener("visibilitychange", onVisibility);
  reducedMotion.addEventListener("change", schedule);
  measure();
  const cleanup = () => {
    journeyCleanups.delete(home);
    observer.disconnect();
    window.cancelAnimationFrame(frame);
    window.removeEventListener("scroll", schedule);
    window.removeEventListener("resize", measure);
    document.removeEventListener("visibilitychange", onVisibility);
    reducedMotion.removeEventListener("change", schedule);
  };
  journeyCleanups.set(home, cleanup);
  return cleanup;
}
