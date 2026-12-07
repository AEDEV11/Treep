import { ArrowDown, ArrowRight, House, MapPin } from "lucide-react";
import { Reveal } from "../../components/Reveal";
import { tripSteps } from "./content";

export function HomeHero() {
  return (
    <section className="hero-section" aria-labelledby="hero-title">
      <div className="container hero-grid">
        <div className="hero-copy">
          <p className="eyebrow"><span className="eyebrow__line" /> VAN JOURNEYS ACROSS THE PHILIPPINES</p>
          <h1 id="hero-title">Your destination.<br />Your journey.<br /><span>Your Treep.</span></h1>
          <p className="hero-lede">
            A more considered way to find van rides and plan the journey from pickup to drop-off is on the way.
          </p>
          <div className="hero-actions">
            <a className="button button--blue" href="#how-it-works">
              See how Treep works <ArrowRight aria-hidden="true" />
            </a>
            <a className="text-link" href="#partners">For drivers and operators <ArrowRight aria-hidden="true" /></a>
          </div>
          <p className="availability-note">
            <span className="availability-note__dot" aria-hidden="true" />
            In development · Trips and bookings are not available yet
          </p>
          <div className="hero-footnote">
            <ArrowDown aria-hidden="true" /><span>Scroll to begin the journey</span>
          </div>
        </div>
        <Reveal className="hero-visual" delay="short">
          <div className="pickup-scene" role="img" aria-label="Illustrative pickup point beside a home. No live routes are shown.">
            <div className="pickup-scene__sun" />
            <div className="pickup-scene__hill pickup-scene__hill--back" />
            <div className="pickup-scene__hill pickup-scene__hill--front" />
            <svg className="pickup-scene__landscape" viewBox="0 0 520 500" aria-hidden="true">
              <path d="M-30 390C94 326 178 352 278 309c94-40 171-10 272-62v253H-30z" fill="#91c59f" />
              <path d="M-20 420C110 374 218 394 314 352c72-32 139-29 226-56" fill="none" stroke="#d9e6dd" strokeWidth="58" />
              <path d="M-20 420C110 374 218 394 314 352c72-32 139-29 226-56" fill="none" stroke="#f7faf8" strokeWidth="44" />
              <path d="M-20 420C110 374 218 394 314 352c72-32 139-29 226-56" fill="none" stroke="#efb64a" strokeWidth="2" strokeDasharray="12 16" />
              <g fill="#3e8065">
                <circle cx="420" cy="204" r="32" /><rect x="415" y="224" width="10" height="58" rx="5" />
                <circle cx="464" cy="250" r="24" /><rect x="460" y="268" width="8" height="44" rx="4" />
              </g>
              <g fill="#fff" stroke="#b9cad8" strokeWidth="3">
                <path d="M48 288h135v112H48z" /><path d="M36 288l80-69 80 69z" fill="#edf4ff" />
              </g>
              <rect x="88" y="316" width="52" height="84" rx="5" fill="#dbe7f5" />
              <circle cx="129" cy="356" r="4" fill="#1455d9" />
            </svg>
            <div className="pickup-scene__house"><House aria-hidden="true" /><span>Every journey starts somewhere.</span></div>
            <div className="pickup-scene__pin"><MapPin aria-hidden="true" /><span>PICKUP</span></div>
            <span className="pickup-scene__note">An illustration, not a live route</span>
          </div>
        </Reveal>
      </div>
      <div className="hero-bottom-band" aria-hidden="true">
        <span>Start where you are</span><span>Go where you’re headed</span><span>Travel with a local partner</span>
      </div>
    </section>
  );
}

export function JourneySection() {
  return (
    <section className="section section--journey" id="how-it-works" aria-labelledby="journey-title">
      <div className="container">
        <Reveal className="section-heading section-heading--center">
          <p className="eyebrow">THE JOURNEY AHEAD</p>
          <h2 id="journey-title">A simpler trip, from<br className="desktop-break" /> start to arrival.</h2>
          <p>Treep is being built around the details that make getting there feel easier.</p>
        </Reveal>
        <div className="journey-steps">
          {tripSteps.map(({ number, icon: Icon, title, body, label }) => (
            <Reveal className="journey-step" key={number} delay={number === "01" ? "none" : number === "02" ? "short" : "medium"}>
              <div className="journey-step__top">
                <span className="journey-step__number">{number}</span>
                <span className="journey-step__icon"><Icon aria-hidden="true" /></span>
                <span className="journey-step__label">{label}</span>
              </div>
              <h3>{title}</h3>
              <p>{body}</p>
            </Reveal>
          ))}
        </div>
        <p className="planned-note"><span className="planned-note__marker" />These passenger features are planned and not yet available.</p>
      </div>
    </section>
  );
}
