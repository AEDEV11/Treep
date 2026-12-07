import { enhanceJourney } from "./journey/enhanceJourney";

const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

function enhanceNavigation() {
  const header = document.querySelector<HTMLElement>(".site-header");
  const trigger = document.querySelector<HTMLButtonElement>(".menu-trigger");
  const backdrop = document.querySelector<HTMLElement>(".mobile-menu-backdrop");
  const dialog = backdrop?.querySelector<HTMLElement>(".mobile-menu");
  const closeButton = dialog?.querySelector<HTMLButtonElement>(".icon-button");
  if (!header || !trigger || !backdrop || !dialog || !closeButton) return;

  let closeTimer = 0;
  const setOpen = (open: boolean, restoreFocus = true) => {
    window.clearTimeout(closeTimer);
    trigger.setAttribute("aria-expanded", String(open));
    trigger.setAttribute("aria-label", open ? "Close navigation menu" : "Open navigation menu");
    trigger.innerHTML = open
      ? '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="m18 6-12 12"/><path d="m6 6 12 12"/></svg>'
      : '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><line x1="4" x2="20" y1="6" y2="6"/><line x1="4" x2="20" y1="12" y2="12"/><line x1="4" x2="20" y1="18" y2="18"/></svg>';
    if (open) {
      backdrop.hidden = false;
      window.requestAnimationFrame(() => backdrop.classList.add("mobile-menu-backdrop--visible"));
      document.body.classList.add("mobile-menu-open");
      closeButton.focus();
    } else {
      backdrop.classList.remove("mobile-menu-backdrop--visible");
      document.body.classList.remove("mobile-menu-open");
      closeTimer = window.setTimeout(() => { backdrop.hidden = true; }, prefersReducedMotion.matches ? 0 : 240);
      if (restoreFocus) trigger.focus();
    }
  };

  trigger.addEventListener("click", () => setOpen(trigger.getAttribute("aria-expanded") !== "true"));
  closeButton.addEventListener("click", () => setOpen(false));
  backdrop.addEventListener("click", (event) => {
    if (event.target === backdrop) setOpen(false);
  });
  dialog.querySelectorAll<HTMLAnchorElement>("a[href]").forEach((link) => {
    link.addEventListener("click", () => setOpen(false, false));
  });
  document.addEventListener("keydown", (event) => {
    if (trigger.getAttribute("aria-expanded") !== "true") return;
    if (event.key === "Escape") {
      event.preventDefault();
      setOpen(false);
      return;
    }
    if (event.key !== "Tab") return;
    const focusable = [...dialog.querySelectorAll<HTMLElement>('a[href], button:not([disabled])')];
    const first = focusable[0];
    const last = focusable.at(-1);
    if (event.shiftKey && document.activeElement === first) {
      event.preventDefault();
      last?.focus();
    } else if (!event.shiftKey && document.activeElement === last) {
      event.preventDefault();
      first?.focus();
    }
  });

  const updateHeader = () => header.classList.toggle("site-header--scrolled", window.scrollY > 12);
  updateHeader();
  window.addEventListener("scroll", updateHeader, { passive: true });

  const sectionLinks = [...document.querySelectorAll<HTMLAnchorElement>('.site-nav a[href^="/#"]')];
  const sections = sectionLinks
    .map((link) => document.getElementById(decodeURIComponent(new URL(link.href).hash.slice(1))))
    .filter((section): section is HTMLElement => section instanceof HTMLElement);
  if (sections.length && "IntersectionObserver" in window) {
    const observer = new IntersectionObserver((entries) => {
      const current = entries.filter((entry) => entry.isIntersecting)
        .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0]?.target.id;
      if (!current) return;
      sectionLinks.forEach((link) => {
        const active = new URL(link.href).hash.slice(1) === current;
        link.classList.toggle("is-active", active);
        if (active) link.setAttribute("aria-current", "location");
        else link.removeAttribute("aria-current");
      });
    }, { rootMargin: "-25% 0px -60% 0px", threshold: [0, 0.2, 0.5] });
    sections.forEach((section) => observer.observe(section));
  }
}

function enhanceHomeInteractions() {
  document.querySelectorAll<HTMLButtonElement>(".faq-item__trigger").forEach((button) => {
    button.addEventListener("click", () => {
      const expanded = button.getAttribute("aria-expanded") === "true";
      document.querySelectorAll<HTMLButtonElement>(".faq-item__trigger").forEach((item) => {
        const isOpen = item === button && !expanded;
        item.setAttribute("aria-expanded", String(isOpen));
        const panelId = item.getAttribute("aria-controls");
        const panel = panelId ? document.getElementById(panelId) : null;
        if (panel) (panel as HTMLElement).hidden = !isOpen;
        item.closest(".faq-item")?.classList.toggle("faq-item--open", isOpen);
      });
    });
  });

}

function enhanceLegalInteractions() {
  const toc = document.querySelector<HTMLElement>(".legal-toc");
  const tocButton = toc?.querySelector<HTMLButtonElement>(".legal-toc__toggle");
  const tocNav = toc?.querySelector<HTMLElement>(".legal-toc__nav");
  if (toc && tocButton && tocNav) {
    const setOpen = (open: boolean) => {
      tocButton.setAttribute("aria-expanded", String(open));
      tocNav.classList.toggle("legal-toc__nav--open", open);
    };
    tocButton.addEventListener("click", () => setOpen(tocButton.getAttribute("aria-expanded") !== "true"));
    tocNav.querySelectorAll<HTMLAnchorElement>("a[href^='#']").forEach((link) => {
      link.addEventListener("click", () => setOpen(false));
    });
    const links = [...tocNav.querySelectorAll<HTMLAnchorElement>("a[href^='#']")];
    const sections = links.map((link) => document.getElementById(decodeURIComponent(link.hash.slice(1))))
      .filter((section): section is HTMLElement => section instanceof HTMLElement);
    if (sections.length && "IntersectionObserver" in window) {
      const observer = new IntersectionObserver((entries) => {
        const current = entries.filter((entry) => entry.isIntersecting)
          .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0]?.target.id;
        if (!current) return;
        links.forEach((link) => {
          const active = link.hash.slice(1) === current;
          link.classList.toggle("is-active", active);
          if (active) link.setAttribute("aria-current", "location");
          else link.removeAttribute("aria-current");
        });
      }, { rootMargin: "-15% 0px -70% 0px", threshold: [0, 0.2, 0.55] });
      sections.forEach((section) => observer.observe(section));
    }
  }

  document.querySelectorAll<HTMLButtonElement>(".legal-section__copy").forEach((button) => {
    button.addEventListener("click", async () => {
      const section = button.closest<HTMLElement>(".legal-section");
      const announcement = button.querySelector<HTMLElement>("[aria-live]");
      if (!section || !announcement) return;
      try {
        await navigator.clipboard.writeText(`${window.location.origin}${window.location.pathname}#${section.id}`);
        announcement.textContent = "Section link copied";
      } catch {
        announcement.textContent = "Clipboard is unavailable";
      }
      window.setTimeout(() => { announcement.textContent = ""; }, 2200);
    });
  });

  const progress = document.querySelector<HTMLProgressElement>(".legal-reading-progress");
  if (progress) {
    const updateProgress = () => {
      const scrollable = document.documentElement.scrollHeight - window.innerHeight;
      progress.value = scrollable > 0 ? Math.min(100, Math.max(0, Math.round((window.scrollY / scrollable) * 100))) : 100;
    };
    updateProgress();
    window.addEventListener("scroll", updateProgress, { passive: true });
    window.addEventListener("resize", updateProgress);
  }
}

function enhanceBackToTop() {
  const button = document.querySelector<HTMLButtonElement>(".back-to-top");
  if (!button) return;
  const update = () => {
    const visible = window.scrollY > 500 || document.activeElement === button;
    button.classList.toggle("back-to-top--visible", visible);
    button.setAttribute("aria-hidden", String(!visible));
    button.tabIndex = visible ? 0 : -1;
  };
  update();
  window.addEventListener("scroll", update, { passive: true });
  button.addEventListener("blur", update);
  button.addEventListener("click", () => window.scrollTo({
    top: 0,
    behavior: prefersReducedMotion.matches ? "instant" : "smooth",
  }));
}

export function enhancePublicSite() {
  enhanceNavigation();
  if (document.querySelector(".home-page")) {
    enhanceHomeInteractions();
    enhanceJourney();
  }
  if (document.querySelector(".legal-page")) enhanceLegalInteractions();
  enhanceBackToTop();
  const root = document.getElementById("root");
  if (root) root.dataset.enhanced = "true";
}
