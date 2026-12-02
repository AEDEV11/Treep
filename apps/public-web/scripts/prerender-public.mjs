import { createServer } from "vite";
import { readFile, writeFile } from "node:fs/promises";
import { resolve } from "node:path";

const root = process.cwd();
const mode = process.argv[2] || "production";
const dist = resolve(root, "dist");
const siteUrl = "https://treep-c0e36.web.app";
const routes = [
  { path: "/", output: "index.html" },
  { path: "/privacy-policy", output: "privacy-policy.html" },
  { path: "/terms-of-service", output: "terms-of-service.html" },
  { path: "/account-deletion", output: "account-deletion.html" },
  { path: "/404", output: "404.html" },
];

function escapeHtml(value) {
  return value.replaceAll("&", "&amp;").replaceAll('"', "&quot;").replaceAll("<", "&lt;").replaceAll(">", "&gt;");
}

function applyMeta(html, route, metadata) {
  const url = `${siteUrl}${metadata.path}`;
  const canonical = route.output === "404.html" ? "" : `<link rel="canonical" href="${escapeHtml(url)}" />`;
  return html
    .replace(/<title>.*?<\/title>/s, `<title>${escapeHtml(metadata.title)}</title>`)
    .replace(/(<meta\s+name="description"\s+content=")[^"]*("\s*\/?>)/, `$1${escapeHtml(metadata.description)}$2`)
    .replace(/<link\s+rel="canonical"\s+href="[^"]*"\s*\/?>/, canonical)
    .replace(/(<meta\s+property="og:title"\s+content=")[^"]*("\s*\/?>)/, `$1${escapeHtml(metadata.title)}$2`)
    .replace(/(<meta\s+property="og:description"\s+content=")[^"]*("\s*\/?>)/, `$1${escapeHtml(metadata.description)}$2`)
    .replace(/(<meta\s+property="og:url"\s+content=")[^"]*("\s*\/?>)/, `$1${escapeHtml(url)}$2`)
    .replace(/(<meta\s+property="og:image:alt"\s+content=")[^"]*("\s*\/?>)/, `$1${escapeHtml(metadata.imageAlt)}$2`)
    .replace(/(<meta\s+name="twitter:title"\s+content=")[^"]*("\s*\/?>)/, `$1${escapeHtml(metadata.title)}$2`)
    .replace(/(<meta\s+name="twitter:description"\s+content=")[^"]*("\s*\/?>)/, `$1${escapeHtml(metadata.description)}$2`);
}

const server = await createServer({
  configFile: resolve(root, "vite.config.ts"),
  root,
  mode,
  server: { middlewareMode: true },
  appType: "custom",
});

try {
  const { renderPublicRoute } = await server.ssrLoadModule("/src/entry-server.tsx");
  const { getPageMetadata } = await server.ssrLoadModule("/src/App.tsx");
  const template = await readFile(resolve(dist, "index.html"), "utf8");
  for (const route of routes) {
    const metadata = getPageMetadata(route.path === "/404" ? "/missing-page" : route.path);
    const markup = renderPublicRoute(route.path);
    const html = applyMeta(template, route, metadata).replace(
      '<div id="root"></div>',
      `<div id="root" data-prerendered="true">${markup}</div>`,
    );
    await writeFile(resolve(dist, route.output), html);
  }
  console.log(`Prerendered ${routes.length - 1} public routes and a 404 page in ${mode} mode.`);
} finally {
  await server.close();
}
