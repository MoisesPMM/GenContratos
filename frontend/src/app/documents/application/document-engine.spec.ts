import { describe, expect, it, vi } from "vitest";
import { DocumentEngine } from "./document-engine";
import { StaticTemplateRepository } from "../adapters/static-template.repository";
import { HtmlDocumentRenderer } from "../adapters/html-document.renderer";
import { DocumentValidationError } from "../domain/models";

const repository = new StaticTemplateRepository();
const renderer = new HtmlDocumentRenderer();
const download = { save: vi.fn() };
const engine = new DocumentEngine(repository, renderer, download);

describe("DocumentEngine", () => {
  it("permite visualizar sem campos preenchidos, mas impede exportar", () => {
    expect(
      engine.generate("prestacao-servicos", {}, true).sections[0].body,
    ).toContain("[Primeira parte]");
    expect(() => engine.export("prestacao-servicos", {})).toThrow(
      DocumentValidationError,
    );
    expect(download.save).not.toHaveBeenCalled();
  });

  it.each(repository.list())(
    "preenche e exporta o modelo $id sem placeholders restantes",
    (template) => {
      const values = Object.fromEntries(
        template.fields.map((field) => [field.key, `Conteúdo ${field.key}`]),
      );
      const document = engine.generate(template.id, values);
      expect(
        document.sections.map((section) => section.body).join(),
      ).not.toMatch(/\{\{|\[Primeira/);
      engine.export(template.id, values);
      expect(download.save).toHaveBeenLastCalledWith(
        expect.stringContaining("Conteúdo partyA"),
        `${template.id}.html`,
        "text/html;charset=utf-8",
      );
    },
  );

  it("trata HTML e placeholders fornecidos pelo usuário como texto", () => {
    const template = repository.list()[0];
    const values = Object.fromEntries(
      template.fields.map((field) => [
        field.key,
        "<script>alert(1)</script>{{partyB}}",
      ]),
    );
    const html = renderer.render(engine.generate(template.id, values));
    expect(html).not.toContain("<script>");
    expect(html).toContain("&lt;script&gt;alert(1)&lt;/script&gt;{{partyB}}");
  });

  it("recusa modelo inexistente e campos acima do limite mesmo na prévia", () => {
    expect(() => engine.generate("inexistente", {})).toThrow(
      "Modelo não encontrado",
    );
    expect(() =>
      engine.generate("prestacao-servicos", { partyA: "x".repeat(181) }, true),
    ).toThrow(DocumentValidationError);
  });

  it("detecta um placeholder inválido no modelo", () => {
    const template = {
      ...repository.list()[0],
      sections: [{ heading: "Erro", body: "{{inexistente}}" }],
    };
    const custom = new DocumentEngine(
      { list: () => [template], findById: () => template },
      renderer,
      download,
    );
    expect(() => custom.generate(template.id, {}, true)).toThrow(
      "Campo desconhecido",
    );
  });
});
