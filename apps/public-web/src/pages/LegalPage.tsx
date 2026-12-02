import { useEffect, useState } from "react";
import { ArrowLeft, Check, ChevronDown, Link2 } from "lucide-react";
import type { LegalBlock, LegalDocument, LegalSection } from "../content/legalDocuments";
import { getPublicCopy } from "../i18n";

function Paragraph({ text }: { text: string }) {
  const parts = text.split(/(\[[^\]]+\]\((?:https?:\/\/|\/)[^)\s]+\))/g);
  return (
    <p>
      {parts.map((part, index) => {
        const match = part.match(/^\[([^\]]+)\]\((https?:\/\/[^)\s]+|\/[^)\s]+)\)$/);
        if (!match) return <span key={index}>{part}</span>;
        const href = match[2];
        const external = href.startsWith("https://") || href.startsWith("http://");
        return (
          <a
            href={href}
            key={index}
            {...(external ? { target: "_blank", rel: "noreferrer noopener" } : {})}
          >
            {match[1]}
          </a>
        );
      })}
    </p>
  );
}

function Block({ block }: { block: LegalBlock }) {
  if (block.kind === "paragraph") return <Paragraph text={block.text} />;
  if (block.kind === "list") {
    return <ul>{block.items.map((item) => <li key={item}>{item}</li>)}</ul>;
  }
  return (
    <aside className="legal-inline-notice" aria-label={block.title}>
      <strong>{block.title}</strong>
      <p>{block.text}</p>
    </aside>
  );
}

function CopySectionLink({ section, pathname }: { section: LegalSection; pathname: string }) {
  const copy = getPublicCopy().legal;
  const [status, setStatus] = useState<"idle" | "copied" | "unavailable">("idle");
  const copyLink = async () => {
    const link = `https://treep-c0e36.web.app${pathname}#${section.id}`;
    try {
      await navigator.clipboard.writeText(link);
      setStatus("copied");
      window.setTimeout(() => setStatus("idle"), 1800);
    } catch {
      setStatus("unavailable");
      window.setTimeout(() => setStatus("idle"), 2400);
    }
  };
  return (
    <button className="legal-section__copy" type="button" onClick={copyLink} aria-label={`${copy.copySectionLink} ${section.title}`}>
      {status === "copied" ? <Check aria-hidden="true" /> : <Link2 aria-hidden="true" />}
      <span className="visually-hidden" aria-live="polite">
        {status === "copied" ? copy.linkCopied : status === "unavailable" ? copy.clipboardUnavailable : ""}
      </span>
    </button>
  );
}

function TableOfContents({ document }: { document: LegalDocument }) {
  const copy = getPublicCopy().legal;
  const [activeId, setActiveId] = useState(document.sections[0]?.id ?? "");
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    const targets = document.sections
      .map((section) => window.document.getElementById(section.id))
      .filter((element): element is HTMLElement => element instanceof HTMLElement);
    if (!targets.length || !("IntersectionObserver" in window)) return undefined;
    const observer = new IntersectionObserver((entries) => {
      const current = entries
        .filter((entry) => entry.isIntersecting)
        .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0];
      if (current?.target.id) setActiveId(current.target.id);
    }, { rootMargin: "-15% 0px -70% 0px", threshold: [0, 0.2, 0.55] });
    targets.forEach((target) => observer.observe(target));
    return () => observer.disconnect();
  }, [document]);

  return (
    <aside className="legal-toc" aria-label="Document contents">
      <button
        className="legal-toc__toggle"
        type="button"
        aria-expanded={mobileOpen}
        aria-controls="legal-toc-list"
        onClick={() => setMobileOpen((open) => !open)}
      >
        <span>{copy.onThisPage}</span><ChevronDown aria-hidden="true" />
      </button>
      <p className="legal-toc__label">ON THIS PAGE</p>
      <nav id="legal-toc-list" className={mobileOpen ? "legal-toc__nav legal-toc__nav--open" : "legal-toc__nav"} aria-label={copy.sectionNavigation}>
        {document.sections.map((section) => (
          <a
            className={activeId === section.id ? "legal-toc__link is-active" : "legal-toc__link"}
            href={`#${section.id}`}
            aria-current={activeId === section.id ? "location" : undefined}
            key={section.id}
            onClick={() => setMobileOpen(false)}
          >
            {section.title.replace(/^\d+\.\s*/, "")}
          </a>
        ))}
      </nav>
    </aside>
  );
}

function ReadingProgress({ document }: { document: LegalDocument }) {
  const copy = getPublicCopy().legal;
  const [progress, setProgress] = useState(0);
  useEffect(() => {
    const update = () => {
      const scrollable = window.document.documentElement.scrollHeight - window.innerHeight;
      setProgress(scrollable > 0 ? Math.min(100, Math.max(0, Math.round((window.scrollY / scrollable) * 100))) : 100);
    };
    update();
    window.addEventListener("scroll", update, { passive: true });
    window.addEventListener("resize", update);
    return () => {
      window.removeEventListener("scroll", update);
      window.removeEventListener("resize", update);
    };
  }, []);
  return <progress className="legal-reading-progress" max="100" value={progress} aria-label={`${copy.readingProgress} ${document.title}`} />;
}

export function LegalPage({ document }: { document: LegalDocument }) {
  const copy = getPublicCopy().legal;
  return (
    <>
      <ReadingProgress document={document} />
      <main id="main-content" className={`legal-page legal-page--${document.id}`}>
        <header className="legal-hero">
          <div className="container legal-hero__inner">
            <a className="legal-back-link" href="/"><ArrowLeft aria-hidden="true" /> {copy.backToTreep}</a>
            <p className="eyebrow">{document.id === "treep-privacy" ? "YOUR INFORMATION" : document.id === "treep-account-deletion" ? "YOUR ACCOUNT" : "USING TREEP"}</p>
            <h1>{document.title}</h1>
            <p className="legal-hero__description">{document.description}</p>
            <div className="legal-document-meta">
              <span className="draft-status"><span aria-hidden="true" /> {copy.draftStatus}</span>
              <span>Version {document.version}</span>
              <span>Last updated {document.lastUpdated}</span>
              <span>{copy.noEffectiveDate}</span>
            </div>
          </div>
        </header>
        <div className="container legal-page__notice">
          <strong>{copy.notActiveHeading}</strong>
          <span>{copy.reviewNotice}</span>
        </div>
        <div className="container legal-layout">
          <TableOfContents document={document} />
          <article className="legal-document" aria-label={document.title}>
            {document.sections.map((section) => (
              <section className="legal-section" id={section.id} key={section.id} aria-labelledby={`${section.id}-title`}>
                <div className="legal-section__heading">
                  <h2 id={`${section.id}-title`}>{section.title}</h2>
                  <CopySectionLink section={section} pathname={document.path} />
                </div>
                <div className="legal-section__content">
                  {section.blocks.map((block, index) => <Block block={block} key={`${section.id}-block-${index}`} />)}
                </div>
              </section>
            ))}
            {document.references.length > 0 && (
              <section className="legal-references" aria-labelledby="legal-references-title">
                <h2 id="legal-references-title">{copy.references}</h2>
                <p>{copy.referencesNotice}</p>
                <ul>
                  {document.references.map((reference) => (
                    <li key={reference.href}><a href={reference.href} target="_blank" rel="noreferrer noopener">{reference.label}</a></li>
                  ))}
                </ul>
              </section>
            )}
          </article>
        </div>
      </main>
    </>
  );
}
