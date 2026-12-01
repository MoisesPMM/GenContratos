import {
  ContractDocument,
  ContractValues,
  DocumentValidationError,
} from "../domain/models";
import {
  DocumentRenderer,
  FileDownload,
  TemplateRepository,
} from "../ports/document-ports";

export class DocumentEngine {
  constructor(
    private readonly templates: TemplateRepository,
    private readonly renderer: DocumentRenderer,
    private readonly download: FileDownload,
  ) {}

  listTemplates() {
    return this.templates.list();
  }

  generate(
    templateId: string,
    values: ContractValues,
    preview = false,
  ): ContractDocument {
    const template = this.templates.findById(templateId);
    if (!template) throw new Error("Modelo não encontrado.");
    const invalid = template.fields.filter((field) => {
      const value = (values[field.key] ?? "").trim();
      return (!preview && !value) || value.length > field.maxLength;
    });
    if (invalid.length) {
      throw new DocumentValidationError(
        invalid.map((field) => field.key),
        "Revise os campos destacados antes de exportar.",
      );
    }
    const interpolate = (text: string) =>
      text.replace(/\{\{(\w+)\}\}/g, (_, key: string) => {
        const field = template.fields.find((item) => item.key === key);
        if (!field) throw new Error(`Campo desconhecido no modelo: ${key}`);
        return values[key]?.trim() || `[${field.label}]`;
      });
    return {
      title: template.title,
      layout: template.layout,
      sections: template.sections.map((section) => ({
        heading: section.heading,
        body: interpolate(section.body),
      })),
      notice:
        "Minuta demonstrativa. Revise o conteúdo e obtenha orientação jurídica antes de utilizar ou assinar.",
    };
  }

  export(templateId: string, values: ContractValues): void {
    const document = this.generate(templateId, values);
    this.download.save(
      this.renderer.render(document),
      `${templateId}.html`,
      "text/html;charset=utf-8",
    );
  }
}
