import { useId } from "react";
import logoUrl from "@treep/branding/treep_logo.png";
import "@treep/branding/tokens.css";

export default function App() {
  const titleId = useId();

  return (
    <main className="treep-foundation" aria-labelledby={titleId}>
      <img className="treep-foundation__logo" src={logoUrl} alt="Treep" />
      <h1 className="treep-foundation__title" id={titleId}>Treep Admin</h1>
    </main>
  );
}
