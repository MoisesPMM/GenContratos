import {
  Component,
  computed,
  inject,
  input,
  output,
  signal,
} from "@angular/core";
import { FormsModule } from "@angular/forms";
import { DOCUMENT_ENGINE } from "../../documents/document-engine.provider";
import {
  ContractTemplate,
  DocumentValidationError,
} from "../../documents/domain/models";

@Component({
  selector: "app-editor",
  imports: [FormsModule],
  template: `
    <div class="editor-heading no-print">
      <div>
        <button class="text-button back" (click)="closed.emit()">
          Voltar aos modelos
        </button>
        <h1>{{ template().title }}</h1>
        <p>Preencha os campos e acompanhe sua minuta.</p>
      </div>
      <span class="pill">Somente neste navegador</span>
    </div>
    <div class="editor-layout">
      <form class="panel fields no-print" (ngSubmit)="export()" novalidate>
        <div class="section-heading">
          <h2>Dados do contrato</h2>
          <span>{{ filled() }}/{{ template().fields.length }}</span>
        </div>
        <p class="muted">Todos os campos são necessários para exportar.</p>
        @for (field of template().fields; track field.key) {
          <label [for]="field.key">{{ field.label }}</label>
          @if (field.multiline) {
            <textarea
              [id]="field.key"
              [name]="field.key"
              [ngModel]="values()[field.key] || ''"
              (ngModelChange)="update(field.key, $event)"
              [placeholder]="field.placeholder"
              [maxlength]="field.maxLength"
              [attr.aria-invalid]="invalid().includes(field.key)"
              rows="3"
              required
            ></textarea>
          } @else {
            <input
              [id]="field.key"
              [name]="field.key"
              [ngModel]="values()[field.key] || ''"
              (ngModelChange)="update(field.key, $event)"
              [placeholder]="field.placeholder"
              [maxlength]="field.maxLength"
              [attr.aria-invalid]="invalid().includes(field.key)"
              autocomplete="off"
              required
            />
          }
        }
        @if (message()) {
          <p
            class="feedback"
            [class.error]="invalid().length > 0"
            role="status"
          >
            {{ message() }}
          </p>
        }
        <button class="primary full" type="submit">
          Baixar minuta em HTML
        </button>
        <button class="secondary full" type="button" (click)="print()">
          Imprimir / salvar PDF
        </button>
        <p class="privacy-note">
          Os dados são descartados ao sair desta tela ou recarregar a página.
          Baixe sua minuta antes de sair.
        </p>
      </form>
      <section class="preview-area" aria-label="Prévia do contrato">
        <div class="preview-caption no-print">
          <span>PRÉVIA DO DOCUMENTO</span><span>Formato A4</span>
        </div>
        <article
          class="document-paper"
          [class]="'document-paper ' + document().layout"
        >
          <div class="document-mark">MINUTA · PARA REVISÃO</div>
          <h2>{{ document().title }}</h2>
          @for (section of document().sections; track section.heading) {
            <section>
              <h3>{{ section.heading }}</h3>
              <p>{{ section.body }}</p>
            </section>
          }
          <aside>{{ document().notice }}</aside>
        </article>
      </section>
    </div>
  `,
})
export class EditorComponent {
  private readonly engine = inject(DOCUMENT_ENGINE);
  readonly template = input.required<ContractTemplate>();
  readonly closed = output();
  readonly values = signal<Record<string, string>>({});
  readonly invalid = signal<readonly string[]>([]);
  readonly message = signal("");
  readonly document = computed(() =>
    this.engine.generate(this.template().id, this.values(), true),
  );
  readonly filled = computed(
    () =>
      this.template().fields.filter((field) => this.values()[field.key]?.trim())
        .length,
  );

  update(key: string, value: string) {
    this.values.update((values) => ({ ...values, [key]: value }));
    this.invalid.update((fields) => fields.filter((field) => field !== key));
    this.message.set("");
  }

  export() {
    this.run(() => {
      this.engine.export(this.template().id, this.values());
      this.message.set(
        "Minuta preparada para download. Revise o arquivo antes de utilizá-lo.",
      );
    });
  }
  print() {
    this.run(() => {
      this.engine.generate(this.template().id, this.values());
      window.print();
    });
  }

  private run(action: () => void) {
    this.invalid.set([]);
    this.message.set("");
    try {
      action();
    } catch (error) {
      if (error instanceof DocumentValidationError) {
        this.invalid.set(error.fields);
        this.message.set(error.message);
      } else
        this.message.set(
          "Não foi possível gerar o documento. Tente novamente.",
        );
    }
  }
}
