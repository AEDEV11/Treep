import { useEffect, type ReactNode } from "react";
import { ArrowRight, Home } from "lucide-react";
import { Footer, Navbar, BackToTop } from "./components/PublicLayout";
import { HomePage } from "./pages/HomePage";
import { LegalPage } from "./pages/LegalPage";
import { getLegalDocument } from "./content/legalDocuments";
import { defaultPublicLocale, getPublicCopy } from "./i18n";

const siteUrl = "https://treep-c0e36.web.app";

function normalizePath(pathname: string) {
  return pathname.replace(/\/+$/, "") || "/";
}

export function getPageMetadata(pathname: string) {
  const path = normalizePath(pathname);
  if (path === "/") {
    return {
      title: "Treep — Your next trip, made simple",
      description: "Discover Treep, a Philippine van transportation platform being built to simplify trip discovery and door-to-door travel.",
      imageAlt: "Treep blue and gold road logo on a clean blue background",
      path,
    };
  }
  const legalDocument = getLegalDocument(path);
  if (legalDocument) {
    return {
      title: `${legalDocument.title} — Treep Development Draft`,
      description: legalDocument.description,
      imageAlt: `Treep — ${legalDocument.title}, development draft`,
      path,
    };
  }
  return {
    title: "Page not found — Treep",
    description: "The page you’re looking for is not available.",
    imageAlt: "Treep blue and gold road logo",
    path,
  };
}

function updateMeta(selector: string, content: string) {
  const element = window.document.querySelector<HTMLMetaElement>(selector);
  if (element) element.content = content;
}

function setMetadata(pathname: string) {
  const metadata = getPageMetadata(pathname);
  window.document.title = metadata.title;
  updateMeta('meta[name="description"]', metadata.description);
  updateMeta('meta[name="robots"]', "noindex, nofollow");
  updateMeta('meta[property="og:title"]', metadata.title);
  updateMeta('meta[property="og:description"]', metadata.description);
  updateMeta('meta[property="og:url"]', `${siteUrl}${metadata.path}`);
  updateMeta('meta[property="og:image:alt"]', metadata.imageAlt);
  updateMeta('meta[name="twitter:title"]', metadata.title);
  updateMeta('meta[name="twitter:description"]', metadata.description);
  const canonical = window.document.querySelector<HTMLLinkElement>('link[rel="canonical"]');
  if (canonical) canonical.href = `${siteUrl}${metadata.path}`;
}

function PublicPageShell({ children }: { children: ReactNode }) {
  const copy = getPublicCopy();
  return (
    <>
      <a className="skip-link" href="#main-content">{copy.accessibility.skipToContent}</a>
      <Navbar />
      {children}
      <Footer />
      <BackToTop />
    </>
  );
}

function NotFoundPage() {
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

export default function App({ pathname }: { pathname?: string } = {}) {
  const routePath = normalizePath(pathname ?? (typeof window === "undefined" ? "/" : window.location.pathname));
  const legalDocument = getLegalDocument(routePath);

  useEffect(() => {
    setMetadata(routePath);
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
