import { getLegalDocument } from "./content/legalDocuments";

export const publicSiteUrl = "https://treep-c0e36.web.app";

export type PageMetadata = {
  title: string;
  description: string;
  imageAlt: string;
  path: string;
};

export function normalizePublicPath(pathname: string) {
  return pathname.replace(/\/+$/, "") || "/";
}

export function getPageMetadata(pathname: string): PageMetadata {
  const path = normalizePublicPath(pathname);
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

function updateMeta(document: Document, selector: string, content: string) {
  const element = document.querySelector<HTMLMetaElement>(selector);
  if (element) element.content = content;
}

export function applyPageMetadata(document: Document, pathname: string) {
  const metadata = getPageMetadata(pathname);
  document.title = metadata.title;
  updateMeta(document, 'meta[name="description"]', metadata.description);
  updateMeta(document, 'meta[name="robots"]', "noindex, nofollow");
  updateMeta(document, 'meta[property="og:title"]', metadata.title);
  updateMeta(document, 'meta[property="og:description"]', metadata.description);
  updateMeta(document, 'meta[property="og:url"]', `${publicSiteUrl}${metadata.path}`);
  updateMeta(document, 'meta[property="og:image:alt"]', metadata.imageAlt);
  updateMeta(document, 'meta[name="twitter:title"]', metadata.title);
  updateMeta(document, 'meta[name="twitter:description"]', metadata.description);
  const canonical = document.querySelector<HTMLLinkElement>('link[rel="canonical"]');
  if (canonical) canonical.href = `${publicSiteUrl}${metadata.path}`;
}
