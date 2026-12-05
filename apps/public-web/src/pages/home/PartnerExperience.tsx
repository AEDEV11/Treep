import { ArrowRight, Check } from "lucide-react";
import { Reveal } from "../../components/Reveal";
import { PartnerPreview } from "./ConceptPreviews";
import { businessRules, partnerBenefits } from "./content";

export function PartnerSection() {
  return (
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
  );
}

export function PartnerModelSection() {
  return (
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
  );
}
