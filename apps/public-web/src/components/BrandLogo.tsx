import { getPublicCopy } from "../i18n";

export function BrandLogo({ compact = false }: { compact?: boolean }) {
  const copy = getPublicCopy();
  return (
    <a className={`brand-lockup ${compact ? "brand-lockup--compact" : ""}`} href="/" aria-label={copy.navigation.brandHome}>
      <img src="/treep-logo.webp" alt="" width="44" height="44" />
      <span aria-hidden="true">treep</span>
    </a>
  );
}
