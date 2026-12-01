import { ContractDocument, ContractTemplate } from "../domain/models";

export interface TemplateRepository {
  list(): readonly ContractTemplate[];
  findById(id: string): ContractTemplate | undefined;
}

export interface DocumentRenderer {
  render(document: ContractDocument): string;
}

export interface FileDownload {
  save(contents: string, filename: string, mimeType: string): void;
}
