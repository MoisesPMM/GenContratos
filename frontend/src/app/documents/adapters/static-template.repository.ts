import { ContractField, ContractTemplate } from "../domain/models";
import { TemplateRepository } from "../ports/document-ports";

const parties: readonly ContractField[] = [
  {
    key: "partyA",
    label: "Primeira parte",
    placeholder: "Nome ou razão social",
    maxLength: 180,
  },
  {
    key: "partyB",
    label: "Segunda parte",
    placeholder: "Nome ou razão social",
    maxLength: 180,
  },
];
const place: ContractField = {
  key: "placeDate",
  label: "Local e data",
  placeholder: "São Paulo, 26 de novembro de 2026",
  maxLength: 180,
};

const templates: readonly ContractTemplate[] = [
  {
    id: "prestacao-servicos",
    title: "Prestação de serviços",
    category: "Serviços",
    layout: "modern",
    description:
      "Organize escopo, entregas e condições do seu próximo projeto.",
    fields: [
      ...parties,
      {
        key: "scope",
        label: "Serviços e entregas",
        placeholder: "Descreva o serviço, as entregas e os critérios de aceite",
        multiline: true,
        maxLength: 3000,
      },
      {
        key: "payment",
        label: "Valor e pagamento",
        placeholder: "Valor total, parcelas e datas de pagamento",
        multiline: true,
        maxLength: 1500,
      },
      {
        key: "term",
        label: "Prazo e encerramento",
        placeholder: "Início, término e condições de encerramento",
        multiline: true,
        maxLength: 1500,
      },
      place,
    ],
    sections: [
      {
        heading: "Partes",
        body: "{{partyA}}, como contratante, e {{partyB}}, como prestador(a), registram os seguintes termos para revisão.",
      },
      { heading: "Objeto e entregas", body: "{{scope}}" },
      { heading: "Condições de pagamento", body: "{{payment}}" },
      { heading: "Prazo e encerramento", body: "{{term}}" },
      {
        heading: "Formalização",
        body: "{{placeDate}}\n\nContratante: {{partyA}}\n\nPrestador(a): {{partyB}}",
      },
    ],
  },
  {
    id: "compra-venda",
    title: "Compra e venda",
    category: "Negócios",
    layout: "classic",
    description:
      "Registre o bem negociado, o pagamento e as condições de entrega.",
    fields: [
      ...parties,
      {
        key: "asset",
        label: "Bem negociado",
        placeholder: "Descrição, identificação e estado de conservação",
        multiline: true,
        maxLength: 3000,
      },
      {
        key: "payment",
        label: "Preço e pagamento",
        placeholder: "Preço acordado e forma de pagamento",
        multiline: true,
        maxLength: 1500,
      },
      {
        key: "delivery",
        label: "Condições de entrega",
        placeholder: "Data, local e responsabilidades na entrega",
        multiline: true,
        maxLength: 1500,
      },
      place,
    ],
    sections: [
      {
        heading: "Identificação das partes",
        body: "Vendedor(a): {{partyA}}. Comprador(a): {{partyB}}.",
      },
      { heading: "Descrição do bem", body: "{{asset}}" },
      { heading: "Preço e condições", body: "{{payment}}" },
      { heading: "Entrega", body: "{{delivery}}" },
      {
        heading: "Formalização",
        body: "{{placeDate}}\n\nVendedor(a): {{partyA}}\n\nComprador(a): {{partyB}}",
      },
    ],
  },
  {
    id: "confidencialidade",
    title: "Confidencialidade",
    category: "Parcerias",
    layout: "formal",
    description:
      "Defina as informações compartilhadas e os limites de utilização.",
    fields: [
      ...parties,
      {
        key: "information",
        label: "Informações confidenciais",
        placeholder:
          "Quais informações serão compartilhadas e quais são as exceções?",
        multiline: true,
        maxLength: 3000,
      },
      {
        key: "purpose",
        label: "Finalidade e obrigações",
        placeholder: "Uso permitido, acesso e medidas de proteção acordadas",
        multiline: true,
        maxLength: 1500,
      },
      {
        key: "term",
        label: "Prazo e devolução",
        placeholder: "Duração do compromisso e destinação das informações",
        multiline: true,
        maxLength: 1500,
      },
      place,
    ],
    sections: [
      {
        heading: "Partes envolvidas",
        body: "{{partyA}} e {{partyB}} registram as condições de compartilhamento para revisão.",
      },
      { heading: "Informações abrangidas", body: "{{information}}" },
      { heading: "Finalidade e obrigações", body: "{{purpose}}" },
      { heading: "Prazo e destinação", body: "{{term}}" },
      {
        heading: "Formalização",
        body: "{{placeDate}}\n\nPrimeira parte: {{partyA}}\n\nSegunda parte: {{partyB}}",
      },
    ],
  },
];

export class StaticTemplateRepository implements TemplateRepository {
  list(): readonly ContractTemplate[] {
    return templates;
  }
  findById(id: string) {
    return templates.find((template) => template.id === id);
  }
}
