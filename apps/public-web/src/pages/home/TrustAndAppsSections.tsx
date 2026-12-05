import { FileCheck2, ShieldCheck, WalletCards } from "lucide-react";
import { Reveal } from "../../components/Reveal";
import { ConceptPhone, PartnerPreview } from "./ConceptPreviews";

export function TrustSection() {
  return (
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
  );
}

export function AppsShowcaseSection() {
  return (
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
  );
}
