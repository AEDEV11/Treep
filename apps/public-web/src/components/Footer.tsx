import { getPublicCopy } from "../i18n";
import { BrandLogo } from "./BrandLogo";

export function Footer() {
  const copy = getPublicCopy();
  return (
    <footer className="site-footer">
      <div className="container site-footer__main">
        <div className="site-footer__brand">
          <BrandLogo />
          <p>{copy.footer.makingJourneysEasier}</p>
          <p className="site-footer__status">{copy.footer.inDevelopment}</p>
        </div>
        <div className="site-footer__group">
          <h2>{copy.footer.explore}</h2>
          <a href="/">{copy.footer.home}</a>
          <a href="/#how-it-works">{copy.footer.howItWorks}</a>
          <a href="/#passengers">{copy.footer.passengers}</a>
          <a href="/#partners">{copy.footer.partners}</a>
          <a href="/#faq">{copy.footer.frequentlyAskedQuestions}</a>
        </div>
        <div className="site-footer__group">
          <h2>{copy.footer.legalDrafts}</h2>
          <a href="/privacy-policy">{copy.footer.privacyPolicy} <span>{copy.footer.draft}</span></a>
          <a href="/terms-of-service">{copy.footer.termsOfService} <span>{copy.footer.draft}</span></a>
          <a href="/account-deletion">{copy.footer.accountDeletion} <span>{copy.footer.draft}</span></a>
        </div>
        <div className="site-footer__group">
          <h2>{copy.footer.support}</h2>
          <p>{copy.footer.noSupportChannel}</p>
        </div>
      </div>
      <div className="container site-footer__bottom">
        <p>© 2026 Treep. {copy.footer.copyright}</p>
        <p>{copy.footer.brandLine}</p>
      </div>
    </footer>
  );
}
