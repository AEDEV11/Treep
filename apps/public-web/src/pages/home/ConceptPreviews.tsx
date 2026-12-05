import { ArrowRight, CalendarDays, Check, MapPin, Navigation } from "lucide-react";

export function ConceptPhone() {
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

export function PartnerPreview() {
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
