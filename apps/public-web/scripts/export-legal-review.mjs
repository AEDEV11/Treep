import { createServer } from "vite";
import { mkdir, writeFile } from "node:fs/promises";
import { resolve } from "node:path";

const root = process.cwd();
const output = resolve(root, "../../docs/legal-drafts");
const server = await createServer({
  configFile: resolve(root, "vite.config.ts"),
  root,
  mode: "production",
  server: { middlewareMode: true },
  appType: "custom",
});

function renderBlock(block) {
  if (block.kind === "paragraph") return `${block.text}\n`;
  if (block.kind === "list") return `${block.items.map((item) => `- ${item}`).join("\n")}\n`;
  return `> **${block.title}**\n>\n> ${block.text}\n`;
}

function renderDocument(document) {
  const metadata = [
    `**Status:** ${document.status === "development-draft" ? "DEVELOPMENT DRAFT — NOT APPROVED" : document.status}`,
    `**Version:** ${document.version}`,
    `**Last updated:** ${document.lastUpdated}`,
    "**Effective date:** None assigned",
    `**Public route:** ${document.path}`,
  ].join("\n");
  const sections = document.sections.map((section) => [
    `## ${section.title}`,
    `<!-- section-id: ${section.id} -->`,
    ...section.blocks.map(renderBlock),
  ].join("\n")).join("\n\n");
  const references = document.references.length
    ? `\n\n## Reference materials\n\nThese sources are provided for review and do not establish that Treep complies with every applicable requirement.\n\n${document.references.map((reference) => `- [${reference.label}](${reference.href})`).join("\n")}`
    : "";
  return `# ${document.title}\n\n${document.description}\n\n${metadata}\n\n> This generated review copy is rendered from apps/public-web/src/content/legalDocuments.ts. It is a development draft only. Do not publish it as approved legal text or activate it as a consent document.\n\n${sections}${references}\n`.trimEnd() + "\n";
}

try {
  const { legalDocuments } = await server.ssrLoadModule("/src/content/legalDocuments.ts");
  const filenames = new Map([
    ["/privacy-policy", "privacy-policy-draft.md"],
    ["/terms-of-service", "terms-of-service-draft.md"],
    ["/account-deletion", "account-deletion-draft.md"],
  ]);
  await mkdir(output, { recursive: true });
  for (const document of legalDocuments) {
    const filename = filenames.get(document.path);
    if (!filename) throw new Error(`No legal-review filename configured for ${document.path}`);
    await writeFile(resolve(output, filename), renderDocument(document), "utf8");
    console.log(`Exported ${filename}`);
  }
} finally {
  await server.close();
}
