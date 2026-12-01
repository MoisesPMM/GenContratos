export interface ContractField {
  readonly key: string;
  readonly label: string;
  readonly placeholder: string;
  readonly multiline?: boolean;
  readonly maxLength: number;
}

export interface ContractSection {
  readonly heading: string;
  readonly body: string;
}

export interface ContractTemplate {
  readonly id: string;
  readonly title: string;
  readonly category: string;
  readonly description: string;
  readonly layout: "classic" | "modern" | "formal";
  readonly fields: readonly ContractField[];
  readonly sections: readonly ContractSection[];
}

export interface ContractDocument {
  readonly title: string;
  readonly layout: ContractTemplate["layout"];
  readonly sections: readonly ContractSection[];
  readonly notice: string;
}

export type ContractValues = Readonly<Record<string, string>>;

export class DocumentValidationError extends Error {
  constructor(
    readonly fields: readonly string[],
    message: string,
  ) {
    super(message);
  }
}
