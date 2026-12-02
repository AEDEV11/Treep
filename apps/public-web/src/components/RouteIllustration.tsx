import { ArrowDownRight, MapPin } from "lucide-react";

export function RouteIllustration() {
  return (
    <div className="route-illustration" role="img" aria-label="Illustration of a van journey from pickup to destination. Not a live route or map.">
      <svg className="route-illustration__map" viewBox="0 0 760 660" aria-hidden="true">
        <defs>
          <pattern id="route-grid" width="56" height="56" patternUnits="userSpaceOnUse">
            <path d="M56 0H0V56" fill="none" stroke="currentColor" strokeOpacity=".08" strokeWidth="1" />
          </pattern>
          <filter id="route-shadow" x="-30%" y="-30%" width="160%" height="160%">
            <feDropShadow dx="0" dy="14" stdDeviation="18" floodColor="#0f172a" floodOpacity=".12" />
          </filter>
        </defs>
        <rect width="760" height="660" rx="38" fill="#eef4ff" />
        <rect width="760" height="660" rx="38" fill="url(#route-grid)" />
        <path className="map-contour map-contour--one" d="M-22 153C99 74 134 223 249 201S407 78 533 129s156 5 249-42" />
        <path className="map-contour map-contour--two" d="M-8 526c88-110 202-33 285-81s106-161 223-140 169 63 284-8" />
        <path className="map-road-shadow" d="M99 491c78-117 175-60 232-118 74-75 58-155 177-159 61-2 89-23 141-74" />
        <path className="map-road" d="M99 491c78-117 175-60 232-118 74-75 58-155 177-159 61-2 89-23 141-74" />
        <path className="map-road-center" d="M99 491c78-117 175-60 232-118 74-75 58-155 177-159 61-2 89-23 141-74" />
        <path className="map-route" d="M113 473c69-87 145-55 206-93 92-57 94-131 189-143 68-9 91-16 135-67" />
        <circle cx="111" cy="475" r="17" fill="#fff" stroke="#1455d9" strokeWidth="8" />
        <circle cx="644" cy="169" r="17" fill="#ffb000" stroke="#fff" strokeWidth="7" />
        <g className="route-van" filter="url(#route-shadow)" transform="translate(357 250) rotate(-13)">
          <rect x="0" y="13" width="123" height="59" rx="17" fill="#fff" />
          <path d="M78 14h22c7 0 12 2 16 8l15 21v16c0 7-5 13-12 13h-9" fill="#fff" />
          <path d="M92 19h9c4 0 7 2 9 5l12 17H92z" fill="#bfdbfe" />
          <path d="M14 26h58v25H14z" fill="#bfdbfe" />
          <path d="M14 57h85v8H14z" fill="#1455d9" />
          <circle cx="31" cy="72" r="12" fill="#0f172a" />
          <circle cx="103" cy="72" r="12" fill="#0f172a" />
          <circle cx="31" cy="72" r="5" fill="#e2e8f0" />
          <circle cx="103" cy="72" r="5" fill="#e2e8f0" />
        </g>
        <g filter="url(#route-shadow)">
          <rect x="48" y="52" width="196" height="82" rx="22" fill="#fff" />
          <circle cx="78" cy="93" r="15" fill="#eaf1ff" />
          <circle cx="78" cy="93" r="6" fill="#1455d9" />
          <text x="105" y="85" className="route-label">PICKUP</text>
          <text x="105" y="108" className="route-value">Your starting point</text>
          <rect x="487" y="526" width="224" height="82" rx="22" fill="#fff" />
          <circle cx="519" cy="567" r="15" fill="#fff3d7" />
          <circle cx="519" cy="567" r="6" fill="#f3a900" />
          <text x="547" y="559" className="route-label">DESTINATION</text>
          <text x="547" y="582" className="route-value">Where you’re headed</text>
        </g>
        <title id="route-art-title">A van journey connected by a curved route</title>
        <desc id="route-art-description">An illustrative route connects a pickup point to a destination. It is not a live route or map.</desc>
      </svg>
      <div className="route-illustration__caption">
        <span className="route-illustration__caption-dot" aria-hidden="true" />
        <p>Every journey starts somewhere.</p>
        <span>Illustration only · Not a live route</span>
      </div>
      <div className="route-illustration__stamp" aria-hidden="true">
        <MapPin />
        <span>From your door<br />to your destination</span>
        <ArrowDownRight />
      </div>
    </div>
  );
}

export function JourneyLine() {
  return (
    <div className="journey-line" aria-hidden="true">
      <span className="journey-line__point" />
      <span className="journey-line__path" />
      <span className="journey-line__point journey-line__point--gold" />
    </div>
  );
}
