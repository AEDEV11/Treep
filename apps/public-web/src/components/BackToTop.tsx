import { useEffect, useRef, useState } from "react";
import { ArrowUp } from "lucide-react";
import { getPublicCopy } from "../i18n";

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
