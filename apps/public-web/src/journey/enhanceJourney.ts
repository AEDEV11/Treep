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
  const completed = svg.querySelector<SVGPathElement>(".journey-road__completed");
  const checkpointGroup = svg.querySelector<SVGGElement>(".journey-road__checkpoints");
  const tracker = home.querySelector<HTMLElement>(".journey-tracker");
  const stopName = tracker?.querySelector<HTMLElement>("[data-stop-name]");
  const progressText = tracker?.querySelector<HTMLElement>("[data-progress]");
  const progressFill = tracker?.querySelector<HTMLElement>("[data-progress-fill]");
  const trackerStops = [...(tracker?.querySelectorAll<HTMLElement>("[data-stop-index]") ?? [])];
  const stopNames = ["Pickup", "How it works", "Passenger", "Door to door", "Partner", "Business model", "Trust", "Apps", "FAQ", "Destination"];
  const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
  let pathLength = 0;
  let vanScale = 1;
  let start = 0;
  let end = 0;
  let stopPositions: number[] = [];
  let stationaryPoint = { x: 0, y: 0 };
  let frame = 0;
  let visible = !document.hidden;

  const draw = () => {
    frame = 0;
    if (!visible || !pathLength) return;
    if (reducedMotion.matches) {
      van.setAttribute("transform", `translate(${stationaryPoint.x} ${stationaryPoint.y}) rotate(0) scale(${vanScale})`);
      return;
    }
    const progress = journeyProgress(window.scrollY, window.innerHeight, start, end);
    const distance = pathLength * progress;
    const point = line.getPointAtLength(distance);
    const ahead = line.getPointAtLength(Math.min(pathLength, distance + 3));
    const behind = line.getPointAtLength(Math.max(0, distance - 3));
    const angle = Math.atan2(ahead.y - behind.y, ahead.x - behind.x) * 180 / Math.PI - 90;
    van.setAttribute("transform", `translate(${point.x} ${point.y}) rotate(${angle}) scale(${vanScale})`);
    if (completed) {
      completed.style.strokeDasharray = `${pathLength} ${pathLength}`;
      completed.style.strokeDashoffset = String(pathLength * (1 - progress));
    }
    const percent = Math.round(progress * 100);
    if (progressText) progressText.textContent = `${percent}%`;
    if (progressFill) progressFill.style.width = `${percent}%`;
    home.style.setProperty("--journey-progress", String(progress));
    home.dataset.journeyProgress = String(percent);
    const threshold = window.scrollY + window.innerHeight * 0.42;
    let stopIndex = 0;
    for (let index = 0; index < stopPositions.length; index++) {
      if (stopPositions[index] <= threshold) stopIndex = index;
      else break;
    }
    if (stopName) stopName.textContent = stopNames[stopIndex] ?? "Destination";
    trackerStops.forEach((item, index) => item.classList.toggle("is-active", index === stopIndex));
    sections.forEach((section, index) => section.classList.toggle("journey-stop-active", index === stopIndex));
    svg.querySelectorAll<SVGCircleElement>(".journey-road__checkpoint").forEach((checkpoint, index) => {
      checkpoint.classList.toggle("is-active", index === stopIndex);
      checkpoint.classList.toggle("is-passed", index < stopIndex);
    });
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
    stopPositions = stops.map((stop) => box.top + window.scrollY + stop.top + stop.height * 0.28);
    const d = journeyPath(width, stops);
    svg.setAttribute("viewBox", `0 0 ${width} ${height}`);
    paths.forEach((path) => path.setAttribute("d", d));
    pathLength = line.getTotalLength();
    const first = line.getPointAtLength(0);
    const last = line.getPointAtLength(pathLength);
    stationaryPoint = { x: first.x, y: first.y };
    origin?.setAttribute("cx", String(first.x));
    origin?.setAttribute("cy", String(first.y));
    destination?.setAttribute("transform", `translate(${last.x} ${last.y})`);
    if (checkpointGroup) {
      checkpointGroup.replaceChildren();
      for (let index = 0; index < stops.length; index++) {
        const targetY = stops[index].top + stops[index].height * 0.28;
        let closest = line.getPointAtLength(0);
        let closestDistance = Number.POSITIVE_INFINITY;
        const samples = 160;
        for (let sample = 0; sample <= samples; sample++) {
          const point = line.getPointAtLength(pathLength * sample / samples);
          const distance = Math.abs(point.y - targetY);
          if (distance < closestDistance) {
            closest = point;
            closestDistance = distance;
          }
        }
        const ring = document.createElementNS("http://www.w3.org/2000/svg", "circle");
        ring.setAttribute("cx", String(closest.x));
        ring.setAttribute("cy", String(closest.y));
        ring.setAttribute("r", index === 0 ? "10" : "7");
        ring.setAttribute("class", "journey-road__checkpoint");
        ring.setAttribute("data-checkpoint-index", String(index));
        checkpointGroup.append(ring);
      }
    }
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
