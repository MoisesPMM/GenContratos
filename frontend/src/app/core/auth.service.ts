import { inject, Injectable, signal } from "@angular/core";
import { HttpClient, HttpErrorResponse } from "@angular/common/http";
import { Observable, catchError, finalize, map, of, shareReplay, switchMap, tap, throwError } from "rxjs";

export interface Usuario { idUsuario: number; nome: string; email: string; }
interface ApiResponse<T> { data: T; }
interface JwtDTO { token: string; expiration: string; usuario: Usuario; }
interface CsrfDTO { headerName: string; token: string; }
const API = "/api/v1/auth";

@Injectable({ providedIn: "root" })
export class AuthService {
  private readonly http = inject(HttpClient);
  readonly user = signal<Usuario | null>(null);
  readonly restaurando = signal(false);
  private token: string | null = null;
  private expiracao = 0;
  private renovacao?: Observable<JwtDTO>;
  private encerrando = false;

  restaurar() {
    this.restaurando.set(true);
    return this.renovar().pipe(finalize(() => this.restaurando.set(false)));
  }

  currentUser() {
    return this.http.get<ApiResponse<Usuario>>(API + "/me").pipe(
      map(response => response.data), tap(usuario => this.user.set(usuario)));
  }

  register(nome: string, email: string, senha: string, confirmacaoSenha: string) {
    return this.mutar<JwtDTO>("POST", API + "/register", { nome: nome.trim(), email: email.trim(), senha, confirmacaoSenha })
      .pipe(tap(jwt => this.aceitar(jwt)));
  }

  login(email: string, senha: string) {
    return this.mutar<JwtDTO>("POST", API + "/login", { email: email.trim(), senha })
      .pipe(tap(jwt => this.aceitar(jwt)));
  }

  obterToken(): Observable<string> {
    if (this.encerrando) return throwError(() => new Error("Sessão sendo encerrada."));
    if (this.token && this.expiracao > Date.now() + 10000) return of(this.token);
    return this.renovar().pipe(map(jwt => jwt.token));
  }

  renovar(): Observable<JwtDTO> {
    if (this.encerrando) return throwError(() => new Error("Sessão sendo encerrada."));
    if (!this.renovacao) {
      this.renovacao = this.mutar<JwtDTO>("PUT", API, {}).pipe(
        tap(jwt => this.aceitar(jwt)),
        catchError((error: HttpErrorResponse) => {
          if (error.status === 401 || error.status === 403) this.limpar();
          return throwError(() => error);
        }),
        finalize(() => { this.renovacao = undefined; }),
        shareReplay({ bufferSize: 1, refCount: false }),
      );
    }
    return this.renovacao;
  }

  logout() {
    this.encerrando = true;
    // Aguarda eventual rotação para revogar o cookie mais recente.
    const pendente: Observable<JwtDTO | null> = this.renovacao ?? of(null);
    return pendente.pipe(
      catchError(() => of(null)),
      switchMap(() => this.mutar<void>("POST", API + "/logout", {})),
      tap(() => this.limpar()),
      finalize(() => { this.encerrando = false; }),
    );
  }

  limpar() { this.token = null; this.expiracao = 0; this.user.set(null); }

  private aceitar(jwt: JwtDTO) {
    this.token = jwt.token;
    const expiration = jwt.expiration.endsWith("Z") ? jwt.expiration : jwt.expiration + "Z";
    this.expiracao = Date.parse(expiration);
    this.user.set(jwt.usuario);
  }

  private mutar<T>(method: "POST" | "PUT", url: string, body: unknown) {
    return this.http.get<ApiResponse<CsrfDTO>>(API + "/csrf").pipe(
      switchMap(({ data: csrf }) => this.http.request<ApiResponse<T>>(method, url, {
        body, headers: { [csrf.headerName]: csrf.token },
      })),
      map(response => response.data),
    );
  }
}
