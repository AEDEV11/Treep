import {
  ArrowRight,
  CalendarDays,
  Check,
  CircleHelp,
  Compass,
  FileCheck2,
  MapPin,
  Navigation,
  Search,
  ShieldCheck,
  TicketCheck,
  WalletCards,
} from "lucide-react";
import { FAQAccordion } from "../components/FAQAccordion";
import { Reveal } from "../components/Reveal";
import { JourneyLine, RouteIllustration } from "../components/RouteIllustration";

const tripSteps = [
  {
    number: "01",
    icon: Compass,
    title: "Find your ride",
    body: "Explore available van trips by where you’re starting, where you’re going, and when you want to travel.",
    label: "Planned",
  },
  {
    number: "02",
    icon: TicketCheck,
    title: "Reserve your seat",
    body: "Review the trip, pickup details, full fare, and any applicable online booking fee before confirming.",
    label: "Planned",
  },
  {
    number: "03",
    icon: Navigation,
    title: "Enjoy the journey",
    body: "Get your booking details and coordinate your pickup with the transportation partner.",
    label: "Planned",
  },
];

const passengerBenefits = [
  { icon: Search, title: "A clearer way to discover", body: "A future trip view is designed to bring origin, destination, date, and partner details together." },
  { icon: TicketCheck, title: "Booking details in one place", body: "The planned passenger app will keep reservations and confirmations organized." },
  { icon: MapPin, title: "Pickup that fits the trip", body: "Pickup and drop-off options will depend on each partner’s supported area and arrangements." },
];

const partnerBenefits = [
  "Publish available trips and schedules",
  "Organize passenger reservations and seats",
  "Coordinate pickup and trip details",
  "Manage vehicles and drivers where applicable",
];

const businessRules = [
  "No monthly subscription",
  "No registration or listing fee",
  "No driver wallet or required top-up",
  "No Treep commission on manual bookings",
];

function ConceptPhone() {
  return (
    <div className="concept-phone" role="img" aria-label="Concept preview of a future Treep Passenger screen">
      <div className="concept-phone__notch" aria-hidden="true" />
      <div className="concept-phone__screen">
        <p className="concept-phone__greeting">Good day</p>
        <h3>Where would you like to go?</h3>
        <div className="concept-field">
          <span className="concept-field__icon concept-field__icon--blue"><MapPin aria-hidden="true" /></span>
          <span><small>FROM</small>Your starting point</span>
        </div>
        <div className="concept-field">
          <span className="concept-field__icon concept-field__icon--gold"><Navigation aria-hidden="true" /></span>
          <span><small>TO</small>Your destination</span>
        </div>
        <div className="concept-field concept-field--date">
          <span className="concept-field__icon concept-field__icon--slate"><CalendarDays aria-hidden="true" /></span>
          <span><small>WHEN</small>Choose a travel date</span>
        </div>
        <div className="concept-search">Explore trips <ArrowRight aria-hidden="true" /></div>
      </div>
      <p className="concept-phone__caption">Passenger app concept · Not a live booking screen</p>
    </div>
  );
}

function PartnerPreview() {
  return (
    <div className="partner-preview" aria-hidden="true">
      <div className="partner-preview__topline"><span /> Treep Partner <span className="partner-preview__draft">Concept</span></div>
      <div className="partner-preview__title">Your trips, together.</div>
      <div className="partner-preview__route">
        <span className="partner-preview__marker" />
        <div><small>AVAILABLE JOURNEY</small><strong>Share a trip when you’re ready</strong></div>
        <ArrowRight />
      </div>
      <div className="partner-preview__list">
        <span><Check /> Simple trip setup</span>
        <span><Check /> Clear booking details</span>
      </div>
      <p>Illustrative concept · Partner tools are not live</p>
    </div>
  );
}

export function HomePage() {
  return (
    <main id="main-content" className="home-page">
      <section className="hero-section" aria-labelledby="hero-title">
        <div className="container hero-grid">
          <div className="hero-copy">
            <p className="eyebrow"><span className="eyebrow__line" /> VAN JOURNEYS ACROSS THE PHILIPPINES</p>
            <h1 id="hero-title">Your next trip.<br /><span>Made simple.</span></h1>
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
              <span>Made for journeys between places that matter.</span>
              <span className="hero-footnote__rule" aria-hidden="true" />
            </div>
          </div>
          <Reveal className="hero-visual" delay="short">
            <RouteIllustration />
          </Reveal>
        </div>
        <div className="hero-bottom-band" aria-hidden="true">
          <span>Start where you are</span><span>Go where you’re headed</span><span>Travel with a local partner</span>
        </div>
      </section>

      <section className="section section--journey" id="how-it-works" aria-labelledby="journey-title">
        <div className="container">
          <Reveal className="section-heading section-heading--center">
            <p className="eyebrow">THE JOURNEY AHEAD</p>
            <h2 id="journey-title">A simpler trip, from<br className="desktop-break" /> start to arrival.</h2>
            <p>Treep is being built around the details that make getting there feel easier.</p>
          </Reveal>
          <div className="journey-steps">
            <JourneyLine />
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

      <section className="section section--passenger" id="passengers" aria-labelledby="passenger-title">
        <div className="container passenger-grid">
          <Reveal className="passenger-copy">
            <p className="eyebrow">FOR THE WAY YOU TRAVEL</p>
            <h2 id="passenger-title">One less thing<br />to figure out.</h2>
            <p className="section-lede">
              Treep Passenger is designed to make provincial and intercity van travel easier to explore and organize.
            </p>
            <ul className="benefit-list">
              {passengerBenefits.map(({ icon: Icon, title, body }) => (
                <li key={title}>
                  <span className="benefit-list__icon"><Icon aria-hidden="true" /></span>
                  <span><strong>{title}</strong><span>{body}</span></span>
                </li>
              ))}
            </ul>
            <a className="text-link text-link--blue" href="#apps">Meet Treep Passenger <ArrowRight aria-hidden="true" /></a>
          </Reveal>
          <Reveal className="passenger-preview" delay="short">
            <div className="preview-note"><span /> A glimpse of what’s ahead</div>
            <ConceptPhone />
            <div className="preview-orbit preview-orbit--one" aria-hidden="true" />
            <div className="preview-orbit preview-orbit--two" aria-hidden="true" />
          </Reveal>
        </div>
      </section>

      <section className="section section--door" id="door-to-door" aria-labelledby="door-title">
        <div className="container door-grid">
          <Reveal className="door-visual">
            <div className="door-route-card">
              <p className="eyebrow">A JOURNEY, CONNECTED</p>
              <div className="door-route-card__row">
                <span className="door-route-card__pin door-route-card__pin--start"><MapPin aria-hidden="true" /></span>
                <div><small>PICKUP</small><strong>Where your trip begins</strong></div>
              </div>
              <div className="door-route-card__connector"><span /></div>
              <div className="door-route-card__van"><span className="van-glyph"><span /><span /></span><span>Along the way</span></div>
              <div className="door-route-card__connector"><span /></div>
              <div className="door-route-card__row">
                <span className="door-route-card__pin door-route-card__pin--end"><Navigation aria-hidden="true" /></span>
                <div><small>DROP-OFF</small><strong>Where you’re headed</strong></div>
              </div>
              <p className="door-route-card__caption">Illustrative example · Not a live trip</p>
            </div>
          </Reveal>
          <Reveal className="door-copy" delay="short">
            <p className="eyebrow">CLOSER TO WHERE YOU’RE GOING</p>
            <h2 id="door-title">Travel that starts<br />closer to home.</h2>
            <p className="section-lede">
              Treep is designed for trips that can begin with a coordinated pickup and end nearer to your destination.
            </p>
            <p className="body-copy">
              Every journey will depend on the transportation partner’s supported service area, route, and pickup arrangements. Treep has no live routes or location coverage to show yet.
            </p>
            <a className="button button--outline" href="#faq">See what’s planned <ArrowRight aria-hidden="true" /></a>
          </Reveal>
        </div>
      </section>

      <section className="partner-section" id="partners" aria-labelledby="partner-title">
        <div className="container partner-grid">
          <Reveal className="partner-copy">
            <p className="eyebrow eyebrow--light">FOR INDEPENDENT DRIVERS & FLEET OPERATORS</p>
            <h2 id="partner-title">More passengers.<br /><span>More opportunity.</span></h2>
            <p className="partner-lede">
              Treep Partner is being designed to help transportation partners organize trips and passenger reservations in one place.
            </p>
            <ul className="partner-benefits">
              {partnerBenefits.map((benefit) => <li key={benefit}><Check aria-hidden="true" />{benefit}</li>)}
            </ul>
            <a className="button button--gold" href="#partner-model">
              Explore the partner model <ArrowRight aria-hidden="true" />
            </a>
            <p className="partner-status"><span /> Partner applications are not open yet</p>
          </Reveal>
          <Reveal className="partner-visual" delay="short">
            <PartnerPreview />
          </Reveal>
        </div>
        <div className="partner-section__deco" aria-hidden="true"><span /><span /><span /></div>
      </section>

      <section className="section section--model" id="partner-model" aria-labelledby="model-title">
        <div className="container model-grid">
          <Reveal className="model-heading">
            <p className="eyebrow">SIMPLE BY DESIGN</p>
            <h2 id="model-title">Built around a<br />clearer partnership.</h2>
            <p>Treep’s approved business model keeps partner costs straightforward.</p>
          </Reveal>
          <Reveal className="model-list" delay="short">
            {businessRules.map((rule, index) => (
              <div className="model-list__item" key={rule}>
                <span>0{index + 1}</span>
                <p>{rule}</p>
                <Check aria-hidden="true" />
              </div>
            ))}
            <p className="model-list__footnote">
              Treep plans to earn through applicable online booking fees. No fee amount is published yet. Manual bookings are not subject to Treep’s online booking commission.
            </p>
          </Reveal>
        </div>
      </section>

      <section className="section section--trust" id="trust" aria-labelledby="trust-title">
        <div className="container trust-grid">
          <Reveal className="trust-intro">
            <p className="eyebrow">CLEAR FROM THE START</p>
            <h2 id="trust-title">Confidence begins<br />with clear details.</h2>
            <p className="section-lede">
              Before a journey becomes available, the important information should be easy to understand.
            </p>
          </Reveal>
          <div className="trust-points">
            <Reveal className="trust-point">
              <span className="trust-point__icon"><FileCheck2 aria-hidden="true" /></span>
              <div><h3>Partner review in progress</h3><p>A partner onboarding and document-review workflow is being built. Applicable requirements still need owner and legal review.</p></div>
              <span className="trust-point__status">In development</span>
            </Reveal>
            <Reveal className="trust-point" delay="short">
              <span className="trust-point__icon trust-point__icon--gold"><WalletCards aria-hidden="true" /></span>
              <div><h3>Fees before confirmation</h3><p>The planned booking flow will show the full fare, booking fee, and balance payable directly to the transportation partner.</p></div>
              <span className="trust-point__status">Planned</span>
            </Reveal>
            <Reveal className="trust-point" delay="medium">
              <span className="trust-point__icon trust-point__icon--navy"><ShieldCheck aria-hidden="true" /></span>
              <div><h3>Privacy built into the flow</h3><p>Account and verification data use restricted access in the current architecture. Live workflows and retention policies still need review.</p></div>
              <span className="trust-point__status">Under review</span>
            </Reveal>
          </div>
        </div>
        <p className="container trust-disclaimer">A review does not guarantee a specific trip’s safety, quality, availability, or regulatory status.</p>
      </section>

      <section className="section section--apps" id="apps" aria-labelledby="apps-title">
        <div className="container">
          <Reveal className="section-heading section-heading--center">
            <p className="eyebrow">TWO APPS. ONE JOURNEY.</p>
            <h2 id="apps-title">Treep for the road<br className="desktop-break" /> ahead.</h2>
            <p>Separate experiences for the people who travel and the partners who make each trip possible.</p>
          </Reveal>
          <div className="apps-showcase">
            <Reveal className="app-showcase-card app-showcase-card--passenger">
              <div className="app-showcase-card__copy">
                <span className="app-showcase-card__number">01 / PASSENGER</span>
                <h3>For travelers</h3>
                <p>A simpler way to explore van trips and organize your next journey.</p>
                <span className="availability-tag"><span /> In development</span>
              </div>
              <div className="app-showcase-card__visual"><ConceptPhone /></div>
            </Reveal>
            <Reveal className="app-showcase-card app-showcase-card--partner" delay="short">
              <div className="app-showcase-card__copy">
                <span className="app-showcase-card__number">02 / PARTNER</span>
                <h3>For transport partners</h3>
                <p>Thoughtful tools for independent drivers, fleet operators, and invited drivers.</p>
                <span className="availability-tag"><span /> In development</span>
              </div>
              <div className="app-showcase-card__visual"><PartnerPreview /></div>
            </Reveal>
          </div>
          <p className="showcase-note">Concept previews · Not application screenshots · No app-store downloads are available yet</p>
        </div>
      </section>

      <section className="section section--faq" id="faq" aria-labelledby="faq-title">
        <div className="container faq-grid">
          <Reveal className="faq-intro">
            <p className="eyebrow">GOOD TO KNOW</p>
            <h2 id="faq-title">A few things<br />you might wonder.</h2>
            <p>We’ll share more as Treep gets closer to welcoming its first journeys.</p>
            <span className="faq-intro__icon"><CircleHelp aria-hidden="true" /></span>
          </Reveal>
          <Reveal className="faq-content" delay="short">
            <FAQAccordion />
          </Reveal>
        </div>
      </section>

      <section className="closing-section" aria-labelledby="closing-title">
        <div className="container closing-inner">
          <div>
            <p className="eyebrow eyebrow--light">THE ROAD AHEAD</p>
            <h2 id="closing-title">Better journeys<br />start with Treep.</h2>
            <p>For the next trip you’re planning, or the trips you help make happen.</p>
          </div>
          <div className="closing-actions">
            <a className="button button--gold" href="#how-it-works">For passengers <ArrowRight aria-hidden="true" /></a>
            <a className="button button--light-outline" href="#partners">For transport partners <ArrowRight aria-hidden="true" /></a>
          </div>
          <div className="closing-route" aria-hidden="true"><span /><span /><span /></div>
        </div>
      </section>
    </main>
  );
}
