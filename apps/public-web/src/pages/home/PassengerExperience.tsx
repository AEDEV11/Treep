import { ArrowRight, MapPin, Navigation } from "lucide-react";
import { Reveal } from "../../components/Reveal";
import { ConceptPhone } from "./ConceptPreviews";
import { passengerBenefits } from "./content";

export function PassengerSection() {
  return (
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
  );
}

export function DoorToDoorSection() {
  return (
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
  );
}
