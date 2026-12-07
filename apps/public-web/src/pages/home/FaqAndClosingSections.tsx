import { ArrowRight, CircleHelp } from "lucide-react";
import { FAQAccordion } from "../../components/FAQAccordion";
import { Reveal } from "../../components/Reveal";

export function FAQSection() {
  return (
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
  );
}

export function ClosingSection() {
  return (
    <section className="closing-section" id="destination" aria-labelledby="closing-title">
      <div className="container closing-inner">
        <div>
          <p className="eyebrow eyebrow--light">ARRIVAL · CONCEPT</p>
          <h2 id="closing-title">Your next journey<br />starts with Treep.</h2>
          <p>For the next trip you’re planning, or the trips you help make happen.</p>
        </div>
        <div className="closing-actions">
          <a className="button button--gold" href="#how-it-works">For passengers <ArrowRight aria-hidden="true" /></a>
          <a className="button button--light-outline" href="#partners">For transport partners <ArrowRight aria-hidden="true" /></a>
        </div>
        <div className="arrival-marker" aria-label="Illustrative destination marker">
          <span className="arrival-marker__ring" />
          <span className="arrival-marker__pin" />
          <small>Destination</small>
        </div>
      </div>
    </section>
  );
}
