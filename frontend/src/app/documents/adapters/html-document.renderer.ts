import { ContractDocument } from "../domain/models";
import { DocumentRenderer } from "../ports/document-ports";

export function escapeHtml(value: string): string {
  return value.replace(
    /[&<>"']/g,
    (character) =>
      ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[
        character
      ]!,
  );
}

export class HtmlDocumentRenderer implements DocumentRenderer {
  render(document: ContractDocument): string {
    const sections = document.sections
      .map(
        (section) =>
          `<section><h2>${escapeHtml(section.heading)}</h2><p>${escapeHtml(section.body)}</p></section>`,
      )
      .join("\n");
    return `<!doctype html>
<html lang="pt-BR"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; base-uri 'none'; form-action 'none'">
<title>${escapeHtml(document.title)}</title>
<style>body{max-width:760px;margin:48px auto;padding:24px;color:#202c3b;font:16px/1.7 Georgia,serif}h1{font-size:30px}h2{font-size:18px;margin-top:28px}p{white-space:pre-wrap;overflow-wrap:anywhere}aside{font:13px/1.5 Arial,sans-serif;border-top:1px solid #ccd4dd;padding-top:20px}section{break-inside:avoid}.modern{font-family:Arial,sans-serif;border-top:6px solid #156b57}.formal h1{text-align:center;text-transform:uppercase}.classic h1{border-bottom:1px solid;padding-bottom:20px}@page{size:A4;margin:20mm}@media print{body{margin:0;padding:0}}</style>
</head><body class="${document.layout}"><h1>${escapeHtml(document.title)}</h1>${sections}<aside>${escapeHtml(document.notice)}</aside></body></html>`;
  }
}
