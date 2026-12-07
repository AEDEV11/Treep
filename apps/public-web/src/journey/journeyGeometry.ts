export type JourneyStop = { top: number; height: number };

export function journeyPath(width: number, stops: JourneyStop[]): string {
  if (!stops.length || width <= 0) return "";
  const mobile = width < 720;
  const edge = mobile ? Math.max(36, width * 0.13) : Math.max(90, width * 0.12);
  const left = edge;
  const right = width - edge;
  const points = stops.flatMap((stop, index) => {
    const side = index === stops.length - 1 || index % 2 === 0 ? right : left;
    return [
      { x: side, y: stop.top + stop.height * (index === 0 ? 0.72 : 0.12) },
      { x: side, y: stop.top + stop.height * (index === 0 ? 0.88 : 0.85) },
    ];
  });
  return points.reduce((path, point, index) => {
    if (!index) return `M ${point.x.toFixed(1)} ${point.y.toFixed(1)}`;
    const previous = points[index - 1];
    const midpoint = (previous.y + point.y) / 2;
    return `${path} C ${previous.x.toFixed(1)} ${midpoint.toFixed(1)}, ${point.x.toFixed(1)} ${midpoint.toFixed(1)}, ${point.x.toFixed(1)} ${point.y.toFixed(1)}`;
  }, "");
}
