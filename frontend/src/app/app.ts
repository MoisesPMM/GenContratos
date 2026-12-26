import { NovoContratoComponent } from "./features/novo-contrato/novo-contrato.component";
import { Component, computed, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { AuthService } from "./core/auth.service";
import { DOCUMENT_ENGINE } from "./documents/document-engine.provider";
import { ContractTemplate } from "./documents/domain/models";
import { AccountComponent } from "./features/account/account.component";
import { EditorComponent } from "./features/editor/editor.component";

@Component({
  selector: "app-root",
  imports: [FormsModule, AccountComponent, EditorComponent, NovoContratoComponent],
  templateUrl: "./app.html",
})
export class App {
  readonly auth = inject(AuthService);
  private readonly engine = inject(DOCUMENT_ENGINE);
  readonly view = signal<"library" | "novo" | "account" | "editor">("library");
  readonly selected = signal<ContractTemplate | null>(null);
  readonly query = signal("");
  readonly category = signal("Todos");
  readonly feedback = signal("");
  readonly categories = ["Todos", "Serviços", "Negócios", "Parcerias"];
  readonly templates = this.engine.listTemplates();
  readonly filtered = computed(() =>
    this.templates.filter(
      (template) =>
        (this.category() === "Todos" ||
          template.category === this.category()) &&
        this.normalize(template.title + " " + template.description).includes(
          this.normalize(this.query()),
        ),
    ),
  );

  constructor() {
    this.auth
      .restaurar()
      .subscribe({ error: () => this.auth.user.set(null) });
  }

  open(template: ContractTemplate) {
    this.selected.set(template);
    this.view.set("editor");
  }
  navigate(view: "library" | "novo" | "account") {
    this.view.set(view);
    this.selected.set(null);
    this.feedback.set("");
  }
  logout() {
    this.auth.logout().subscribe({
      next: () => this.navigate("library"),
      error: () =>
        this.feedback.set(
          "Não foi possível encerrar a sessão. Tente novamente.",
        ),
    });
  }
  private normalize(value: string) {
    return value
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .toLowerCase()
      .trim();
  }
}
