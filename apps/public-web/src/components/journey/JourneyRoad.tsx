export function JourneyRoad() {
  const fallback = "M 800 320 C 800 470 150 470 150 620 C 150 760 850 760 850 900 C 850 1100 150 1100 150 1300 C 150 1500 850 1500 850 1700 C 850 1900 150 1900 150 2100 C 150 2300 850 2300 850 2500 C 850 2700 150 2700 150 2900 C 150 3100 850 3100 850 3300 C 850 3500 150 3500 150 3700 C 150 3900 850 3900 850 4100 C 850 4300 500 4300 500 4600";
  return (
    <div className="journey-road" aria-hidden="true">
      <svg className="journey-road__svg" viewBox="0 0 1000 5000" preserveAspectRatio="none">
        <path className="journey-road__edge" d={fallback} />
        <path className="journey-road__surface" d={fallback} />
        <path className="journey-road__lane" d={fallback} />
        <path className="journey-road__centerline" d={fallback} />
        <circle className="journey-road__origin" cx="800" cy="320" r="14" />
        <g className="journey-road__destination" transform="translate(500 4600)">
          <circle r="25" />
          <circle r="9" />
        </g>
        <g className="journey-road__van" transform="translate(800 320)">
          <ellipse cy="4" rx="23" ry="38" fill="#102447" opacity=".17" />
          <rect x="-21" y="-34" width="42" height="68" rx="13" fill="#fff" stroke="#0d3475" strokeWidth="3" />
          <path d="M-19-16h38v26h-38z" fill="#174fbb" />
          <path d="M-16-27h32l-3 12h-26zM-16 12h32l-3 12h-26z" fill="#b7d6f4" />
          <path d="M-17 3h34" stroke="#f2ae29" strokeWidth="3" />
          <text y="-2" textAnchor="middle" fill="white" fontSize="8" fontWeight="800" letterSpacing=".5">TREEP</text>
          <rect x="-25" y="-22" width="4" height="15" rx="2" fill="#172b47" />
          <rect x="21" y="-22" width="4" height="15" rx="2" fill="#172b47" />
          <rect x="-25" y="13" width="4" height="15" rx="2" fill="#172b47" />
          <rect x="21" y="13" width="4" height="15" rx="2" fill="#172b47" />
        </g>
      </svg>
    </div>
  );
}
