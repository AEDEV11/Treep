import { useEffect, useRef, useState } from "react";
import { ArrowUp, Menu, X } from "lucide-react";
import { getPublicCopy } from "../i18n";

const navigation = [
  { key: "home", href: "/", section: undefined },
  { key: "howItWorks", href: "/#how-it-works", section: "how-it-works" },
  { key: "passengers", href: "/#passengers", section: "passengers" },
  { key: "partners", href: "/#partners", section: "partners" },
  { key: "faq", href: "/#faq", section: "faq" },
] as const;

export function BrandLogo({ compact = false }: { compact?: boolean }) {
  const copy = getPublicCopy();
  return (
    <a className={`brand-lockup ${compact ? "brand-lockup--compact" : ""}`} href="/" aria-label={copy.navigation.brandHome}>
      <img src="/treep-logo.webp" alt="" width="44" height="44" />
      <span aria-hidden="true">treep</span>
    </a>
  );
}

export function Navbar() {
  const copy = getPublicCopy();
  const [scrolled, setScrolled] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const [activeSection, setActiveSection] = useState("");
  const menuRef = useRef<HTMLDivElement>(null);
  const closeRef = useRef<HTMLButtonElement>(null);
  const triggerRef = useRef<HTMLButtonElement>(null);
  const isHome = typeof window !== "undefined" && (window.location.pathname === "/" || window.location.pathname === "");

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 12);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  useEffect(() => {
    if (!isHome || !("IntersectionObserver" in window)) return undefined;
    const sections = navigation
      .map((item) => item.section && document.getElementById(item.section))
      .filter((section): section is HTMLElement => section instanceof HTMLElement);
    const observer = new IntersectionObserver((entries) => {
      const visible = entries
        .filter((entry) => entry.isIntersecting)
        .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0];
      if (visible?.target.id) setActiveSection(visible.target.id);
    }, { rootMargin: "-25% 0px -60% 0px", threshold: [0, 0.2, 0.5] });
    sections.forEach((section) => observer.observe(section));
    return () => observer.disconnect();
  }, [isHome]);

  useEffect(() => {
    if (!menuOpen) return undefined;
    const opener = triggerRef.current;
    document.body.classList.add("mobile-menu-open");
    closeRef.current?.focus();

    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        event.preventDefault();
        setMenuOpen(false);
        return;
      }
      if (event.key !== "Tab" || !menuRef.current) return;
      const focusable = [...menuRef.current.querySelectorAll<HTMLElement>(
        'a[href], button:not([disabled])',
      )].filter((element) => !element.hasAttribute("hidden"));
      if (!focusable.length) return;
      const first = focusable[0];
      const last = focusable[focusable.length - 1];
      if (event.shiftKey && document.activeElement === first) {
        event.preventDefault();
        last?.focus();
      } else if (!event.shiftKey && document.activeElement === last) {
        event.preventDefault();
        first?.focus();
      }
    };

    document.addEventListener("keydown", onKeyDown);
    return () => {
      document.removeEventListener("keydown", onKeyDown);
      document.body.classList.remove("mobile-menu-open");
      opener?.focus();
    };
  }, [menuOpen]);

  const closeMenu = () => setMenuOpen(false);
  const linkClass = (section?: string) =>
    section && activeSection === section ? "site-nav__link is-active" : "site-nav__link";

  return (
    <header className={`site-header ${scrolled ? "site-header--scrolled" : ""}`}>
      <div className="site-header__inner container">
        <BrandLogo />
        <nav className="site-nav site-nav--desktop" aria-label={copy.navigation.primaryNav}>
          {navigation.map((item) => (
            <a
              className={linkClass(item.section)}
              href={item.href}
              aria-current={item.section && activeSection === item.section ? "location" : undefined}
              key={item.key}
            >
              {copy.navigation[item.key]}
            </a>
          ))}
        </nav>
        <a className="button button--small button--blue site-header__cta" href="/#partners">
          Partner with Treep
        </a>
        <button
          className="menu-trigger"
          type="button"
          aria-label={menuOpen ? copy.navigation.closeMenu : copy.navigation.openMenu}
          aria-expanded={menuOpen}
          aria-controls="mobile-navigation"
          onClick={() => setMenuOpen((open) => !open)}
          ref={triggerRef}
        >
          {menuOpen ? <X aria-hidden="true" /> : <Menu aria-hidden="true" />}
        </button>
      </div>
      <div
        className={`mobile-menu-backdrop ${menuOpen ? "mobile-menu-backdrop--visible" : ""}`}
        hidden={!menuOpen}
        onMouseDown={(event) => {
          if (event.target === event.currentTarget) closeMenu();
        }}
      >
        <div
          className="mobile-menu"
          id="mobile-navigation"
          role="dialog"
          aria-modal="true"
          aria-label={copy.navigation.mobileMenuName}
          ref={menuRef}
        >
          <div className="mobile-menu__top">
            <BrandLogo compact />
            <button className="icon-button" type="button" aria-label={copy.navigation.closeMenu} onClick={closeMenu} ref={closeRef}>
              <X aria-hidden="true" />
            </button>
          </div>
          <nav className="site-nav site-nav--mobile" aria-label={copy.navigation.mobileNav}>
            {navigation.map((item) => (
              <a
                className={linkClass(item.section)}
                href={item.href}
                aria-current={item.section && activeSection === item.section ? "location" : undefined}
                key={item.key}
                onClick={closeMenu}
              >
                {copy.navigation[item.key]}
              </a>
            ))}
            <a className="button button--blue mobile-menu__cta" href="/#partners" onClick={closeMenu}>
              {copy.navigation.partnerCta}
            </a>
          </nav>
          <p className="mobile-menu__note">{copy.navigation.mobileMenuNote}</p>
        </div>
      </div>
    </header>
  );
}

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

export function BackToTop() {
  const copy = getPublicCopy();
  const [visible, setVisible] = useState(false);
  const buttonRef = useRef<HTMLButtonElement>(null);
  useEffect(() => {
    const onScroll = () => setVisible(window.scrollY > 500 || document.activeElement === buttonRef.current);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  return (
    <button
      className={`back-to-top ${visible ? "back-to-top--visible" : ""}`}
      type="button"
      aria-label={copy.accessibility.backToTop}
      onClick={() => window.scrollTo({ top: 0, behavior: window.matchMedia("(prefers-reduced-motion: reduce)").matches ? "instant" : "smooth" })}
      aria-hidden={!visible}
      tabIndex={visible ? 0 : -1}
      onBlur={() => setVisible(window.scrollY > 500)}
      ref={buttonRef}
    >
      <ArrowUp aria-hidden="true" />
    </button>
  );
}
