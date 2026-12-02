import { Component, inject, output, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { HttpErrorResponse } from "@angular/common/http";
import { finalize } from "rxjs";
import { AuthService } from "../../core/auth.service";

@Component({
  selector: "app-account",
  imports: [FormsModule],
  template: `
    <section class="account-layout">
      <div class="account-story">
        <span class="eyebrow">SEUS ACORDOS, COM MAIS CLAREZA</span>
        <h1>Um bom começo<br />para cada contrato.</h1>
        <p>
          Uma conta para acessar a plataforma.<br />O conteúdo dos seus
          contratos continua com você.
        </p>
        <div class="account-art" aria-hidden="true">
          <span>cláusula.</span>
          <div></div>
          <div></div>
          <div></div>
          <em>Feito para o seu próximo acordo.</em>
        </div>
      </div>
      <div class="account-form panel">
        @if (auth.user(); as user) {
          <span class="eyebrow">MINHA CONTA</span>
          <h2>Olá, {{ user.nome }}.</h2>
          <p>{{ user.email }}</p>
          <p>
            Seu cadastro está ativo. Escolha um modelo para preparar uma minuta.
          </p>
          <button class="primary" (click)="completed.emit()">
            Explorar modelos
          </button>
        } @else {
          <div class="segmented">
            <button
              [class.active]="mode() === 'login'"
              (click)="changeMode('login')"
            >
              Entrar</button
            ><button
              [class.active]="mode() === 'register'"
              (click)="changeMode('register')"
            >
              Criar conta
            </button>
          </div>
          <h2>
            {{
              mode() === "login" ? "Bom ter você por aqui." : "Vamos começar?"
            }}
          </h2>
          <p>
            {{
              mode() === "login"
                ? "Entre com seu e-mail e senha."
                : "Preencha os dados para criar sua conta."
            }}
          </p>
          <form #form="ngForm" (ngSubmit)="form.valid && submit()">
            @if (mode() === "register") {
              <label for="name">Seu nome</label
              ><input
                id="name"
                name="name"
                [(ngModel)]="name"
                required
                minlength="2"
                maxlength="120"
                autocomplete="name"
                placeholder="Como podemos chamar você?"
              />
            }
            <label for="email">E-mail</label
            ><input
              id="email"
              name="email"
              type="email"
              [(ngModel)]="email"
              required
              email
              maxlength="254"
              autocomplete="email"
              placeholder="voce@exemplo.com"
            />
            <label for="password">Senha</label
            ><input
              id="password"
              name="password"
              type="password"
              [(ngModel)]="password"
              required
              [minlength]="mode() === 'register' ? 12 : 1"
              maxlength="72"
              [autocomplete]="
                mode() === 'register' ? 'new-password' : 'current-password'
              "
              aria-describedby="password-help"
            />
            <small id="password-help">{{
              mode() === "register"
                ? "Use entre 12 e 72 caracteres (até 72 bytes UTF-8)."
                : "Use a senha definida no seu cadastro."
            }}</small>
            @if (mode() === 'register') {
              <label for="confirmacaoSenha">Confirme a senha</label>
              <input id="confirmacaoSenha" name="confirmacaoSenha" type="password"
                [(ngModel)]="confirmacaoSenha" required minlength="12" maxlength="72" autocomplete="new-password" />
              @if (confirmacaoSenha && confirmacaoSenha !== password) {
                <p class="feedback error" role="status">As senhas não conferem.</p>
              }
            }
            @if (message()) {
              <p [class.error]="failed()" class="feedback" role="status">
                {{ message() }}
              </p>
            }
            <button
              class="primary full"
              type="submit"
              [disabled]="busy() || auth.restaurando() || !form.valid || (mode() === 'register' && confirmacaoSenha !== password)"
            >
              {{
                busy()
                  ? "Aguarde…"
                  : mode() === "login"
                    ? "Entrar na minha conta"
                    : "Criar minha conta"
              }}
            </button>
          </form>
          <p class="privacy-note">
            Guardamos os dados da sua conta. Os campos preenchidos nas minutas
            não são enviados ao servidor.
          </p>
        }
      </div>
    </section>
  `,
})
export class AccountComponent {
  readonly auth = inject(AuthService);
  readonly completed = output();
  readonly mode = signal<"login" | "register">("login");
  readonly busy = signal(false);
  readonly message = signal("");
  readonly failed = signal(false);
  name = "";
  email = "";
  password = "";
  confirmacaoSenha = "";

  changeMode(mode: "login" | "register") {
    if (this.busy()) return;
    this.mode.set(mode);
    this.message.set("");
    this.password = "";
    this.confirmacaoSenha = "";
  }

  submit() {
    if (this.busy() || this.auth.restaurando() || (this.mode() === 'register' && this.confirmacaoSenha !== this.password)) return;
    this.busy.set(true);
    this.message.set("");
    this.failed.set(false);
    const register = this.mode() === "register";
    const request = register
      ? this.auth.register(this.name, this.email, this.password, this.confirmacaoSenha)
      : this.auth.login(this.email, this.password);
    request
      .pipe(
        finalize(() => {
          this.busy.set(false);
          this.password = "";
          this.confirmacaoSenha = "";
        }),
      )
      .subscribe({
        next: () => {
          this.completed.emit();
        },
        error: (error: HttpErrorResponse) => {
          this.failed.set(true);
          this.message.set(
            error.status === 401
              ? "E-mail ou senha incorretos."
              : error.status === 409
                ? "Não foi possível cadastrar este e-mail. Tente entrar na sua conta."
                : error.status === 400
                  ? "Confira seu nome, e-mail e o tamanho da senha."
                  : error.status === 403
                    ? "A sessão expirou. Tente novamente."
                    : "Não foi possível conectar ao servidor. Tente novamente em instantes.",
          );
        },
      });
  }
}
