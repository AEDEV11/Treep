import "@treep/branding/tokens.css";
import "./styles.css";
import "./journey.css";

const root = document.getElementById("root");

if (root?.dataset.prerendered === "true" && root.hasChildNodes()) {
  void import("./enhancePublicSite").then(({ enhancePublicSite }) => enhancePublicSite());
} else if (root) {
  // Vite's local authoring server has no prerendered body; keep its React preview.
  void import("react-dom/client").then(({ createRoot }) =>
    import("./App").then(({ default: App }) => {
      createRoot(root).render(<App pathname={window.location.pathname} />);
    }),
  );
}
