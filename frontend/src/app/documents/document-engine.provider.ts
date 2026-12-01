import { InjectionToken } from "@angular/core";
import { DocumentEngine } from "./application/document-engine";
import { StaticTemplateRepository } from "./adapters/static-template.repository";
import { HtmlDocumentRenderer } from "./adapters/html-document.renderer";
import { BrowserFileDownload } from "./adapters/browser-file.download";

export const DOCUMENT_ENGINE = new InjectionToken<DocumentEngine>(
  "DOCUMENT_ENGINE",
  {
    providedIn: "root",
    factory: () =>
      new DocumentEngine(
        new StaticTemplateRepository(),
        new HtmlDocumentRenderer(),
        new BrowserFileDownload(),
      ),
  },
);
