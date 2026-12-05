import type { ReactNode } from "react";
import { getPublicCopy } from "../i18n";
import { BackToTop } from "./BackToTop";
import { Footer } from "./Footer";
import { Navbar } from "./Navbar";

export { BackToTop } from "./BackToTop";
export { BrandLogo } from "./BrandLogo";
export { Footer } from "./Footer";
export { Navbar } from "./Navbar";

export function PublicPageShell({ children }: { children: ReactNode }) {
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
