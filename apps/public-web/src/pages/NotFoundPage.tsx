import { ArrowRight, Home } from "lucide-react";
import { getPublicCopy } from "../i18n";

export function NotFoundPage() {
  const copy = getPublicCopy().notFound;
  return (
    <main className="not-found-page" id="main-content">
      <div className="not-found-page__mark"><Home aria-hidden="true" /></div>
      <p className="eyebrow">{copy.eyebrow}</p>
      <h1>{copy.heading}<br />{copy.headingLineTwo}</h1>
      <p>{copy.message}</p>
      <a className="button button--blue" href="/">{copy.homeLink} <ArrowRight aria-hidden="true" /></a>
    </main>
  );
}
