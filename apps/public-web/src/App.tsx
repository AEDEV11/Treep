import { useEffect } from "react";
import { getLegalDocument } from "./content/legalDocuments";
import { PublicPageShell } from "./components/PublicLayout";
import { defaultPublicLocale } from "./i18n";
import { LegalPage } from "./pages/LegalPage";
import { NotFoundPage } from "./pages/NotFoundPage";
import { HomePage } from "./pages/HomePage";
import { applyPageMetadata, normalizePublicPath } from "./metadata";

export { getPageMetadata } from "./metadata";

export default function App({ pathname }: { pathname?: string } = {}) {
  const routePath = normalizePublicPath(pathname ?? (typeof window === "undefined" ? "/" : window.location.pathname));
  const legalDocument = getLegalDocument(routePath);

  useEffect(() => {
    applyPageMetadata(window.document, routePath);
    window.document.documentElement.lang = defaultPublicLocale;
  }, [routePath]);

  if (routePath === "/") {
    return <PublicPageShell><HomePage /></PublicPageShell>;
  }
  if (legalDocument) {
    return <PublicPageShell><LegalPage document={legalDocument} /></PublicPageShell>;
  }
  return <PublicPageShell><NotFoundPage /></PublicPageShell>;
}
