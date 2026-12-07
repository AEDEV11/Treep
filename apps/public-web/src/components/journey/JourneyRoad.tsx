export function JourneyRoad() {
  const fallback = "M 800 320 C 800 470 150 470 150 620 C 150 760 850 760 850 900 C 850 1100 150 1100 150 1300 C 150 1500 850 1500 850 1700 C 850 1900 150 1900 150 2100 C 150 2300 850 2300 850 2500 C 850 2700 150 2700 150 2900 C 150 3100 850 3100 850 3300 C 850 3500 150 3500 150 3700 C 150 3900 850 3900 850 4100 C 850 4300 500 4300 500 4600";
  return (
    <div className="journey-road" aria-hidden="true">
      <svg className="journey-road__svg" viewBox="0 0 1000 5000" preserveAspectRatio="none">
        <path className="journey-road__shadow" d={fallback} />
        <path className="journey-road__edge" d={fallback} />
        <path className="journey-road__shoulder" d={fallback} />
        <path className="journey-road__surface" d={fallback} />
        <path className="journey-road__lane" d={fallback} />
        <path className="journey-road__completed" d={fallback} />
        <path className="journey-road__centerline" d={fallback} />
        <g className="journey-road__checkpoints" />
        <circle className="journey-road__origin" cx="800" cy="320" r="14" />
        <g className="journey-road__destination" transform="translate(500 4600)">
          <circle r="25" />
          <circle r="9" />
        </g>
        <g className="journey-road__van" transform="translate(800 320)">
          <ellipse cy="5" rx="29" ry="43" fill="#102447" opacity=".18" />
          <rect x="-25" y="-38" width="50" height="76" rx="15" fill="#f8fbff" stroke="#0d3475" strokeWidth="3" />
          <path d="M-22-22Q0-31 22-22v31Q0 17-22 9z" fill="#174fbb" />
          <path d="M-18-27h36l-4 11H-14z" fill="#d9ecff" />
          <path d="M-18 12h36l-4 14H-14z" fill="#c2daf1" />
          <path d="M-21-2h42" stroke="#ffb000" strokeWidth="4" />
          <rect x="-16" y="-34" width="32" height="7" rx="3.5" fill="#edf5ff" />
          <circle cx="-17" cy="-18" r="3" fill="#fff2b8" />
          <circle cx="17" cy="-18" r="3" fill="#fff2b8" />
          <circle cx="-17" cy="25" r="3" fill="#ff6b61" />
          <circle cx="17" cy="25" r="3" fill="#ff6b61" />
          <rect x="-29" y="-19" width="5" height="17" rx="2.5" fill="#172b47" />
          <rect x="24" y="-19" width="5" height="17" rx="2.5" fill="#172b47" />
          <rect x="-29" y="13" width="5" height="17" rx="2.5" fill="#172b47" />
          <rect x="24" y="13" width="5" height="17" rx="2.5" fill="#172b47" />
          <text y="-1" textAnchor="middle" fill="white" fontSize="8" fontWeight="800" letterSpacing=".5">TREEP</text>
        </g>
      </svg>
    </div>
  );
}
