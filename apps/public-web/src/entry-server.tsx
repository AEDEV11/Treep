import { StrictMode } from "react";
import { renderToString } from "react-dom/server";
import App from "./App";

export function renderPublicRoute(pathname: string) {
  return renderToString(
    <StrictMode>
      <App pathname={pathname} />
    </StrictMode>,
  );
}
