import { Component } from "@angular/core";
import { FormsModule } from "@angular/forms";

@Component({
  selector: "app-novo-contrato",
  imports: [FormsModule],
  templateUrl: "./novo-contrato.component.html",
  styles: `
    .panel { padding: 24px; min-width: 0; overflow-wrap: anywhere; }
    .clausula { border-top: 1px solid #cfdbd3; padding: 16px 0; }
    p { white-space: pre-wrap; }
    select { font: inherit; }
  `,
})
export class NovoContratoComponent {
  readonly tipos = [
    "Objeto", "Pagamento", "Vigência", "Obrigações", "Garantias",
    "Confidencialidade", "Penalidades", "Rescisão", "Foro", "Outros",
  ];
  readonly campos = [
    { chave: "descricao", label: "Descrição" },
    { chave: "partes", label: "Partes" },
    { chave: "pagamento", label: "Pagamento" },
    { chave: "encerramento", label: "Encerramento" },
    { chave: "assinaturas", label: "Assinaturas" },
  ] as const;
  titulo = "";
  dados = { descricao: "", partes: "", pagamento: "", encerramento: "", assinaturas: "" };
  clausulas: { titulo: string; tipo: string; conteudo: string }[] = [];
  tituloClausula = "";
  tipo = this.tipos[0];
  conteudo = "";
  previa = false;

  adicionarClausula() {
    const titulo = this.tituloClausula.trim();
    const conteudo = this.conteudo.trim();
    if (!titulo || !conteudo || !this.tipos.includes(this.tipo)) return;
    this.clausulas.push({ titulo, tipo: this.tipo, conteudo });
    this.tituloClausula = "";
    this.conteudo = "";
    this.tipo = this.tipos[0];
  }

  criar() {
    if (this.titulo.trim() && !this.tituloClausula.trim() && !this.conteudo.trim()) {
      this.previa = true;
    }
  }
}
