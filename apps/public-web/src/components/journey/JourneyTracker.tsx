const stops = [
  { label: "Pickup", href: "#main-content" },
  { label: "How it works", href: "#how-it-works" },
  { label: "Passenger", href: "#passengers" },
  { label: "Door to door", href: "#door-to-door" },
  { label: "Partner", href: "#partners" },
  { label: "Business model", href: "#partner-model" },
  { label: "Trust", href: "#trust" },
  { label: "Apps", href: "#apps" },
  { label: "FAQ", href: "#faq" },
];

export function JourneyTracker() {
  return (
    <nav className="journey-tracker" aria-label="Journey progress">
      <div className="journey-tracker__status">
        <span className="journey-tracker__eyebrow">Your journey</span>
        <strong className="journey-tracker__name" data-stop-name>Pickup</strong>
        <span className="journey-tracker__percent" data-progress>0%</span>
      </div>
      <div className="journey-tracker__track" aria-hidden="true">
        <span className="journey-tracker__fill" data-progress-fill />
      </div>
      <div className="journey-tracker__stops">
        {stops.map((stop, index) => (
          <a
            className="journey-tracker__stop"
            href={stop.href}
            data-stop-index={index}
            aria-label={`Go to ${stop.label}`}
            key={stop.label}
          >
            <span />
            <b>{String(index + 1).padStart(2, "0")}</b>
            <em>{stop.label}</em>
          </a>
        ))}
      </div>
    </nav>
  );
}
