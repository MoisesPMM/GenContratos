import { TestBed } from "@angular/core/testing";
import { provideHttpClient, withInterceptors, HttpClient } from "@angular/common/http";
import { HttpTestingController, provideHttpClientTesting } from "@angular/common/http/testing";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { AuthService } from "./auth.service";
import { autenticacaoInterceptor } from "./autenticacao.interceptor";

const API = "/api/v1/auth";
const jwt = { token: "token-ficticio", expiration: "2099-01-01T00:00:00", usuario: { idUsuario: 1, nome: "Ana", email: "ana@example.test" } };

describe("Autenticação JWT", () => {
  let auth: AuthService;
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(withInterceptors([autenticacaoInterceptor])), provideHttpClientTesting()] });
    auth = TestBed.inject(AuthService); http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());
  function csrf() {
    http.expectOne(API + "/csrf").flush({ data: { headerName: "X-XSRF-TOKEN", token: "csrf-ficticio" } });
  }
  function login() {
    auth.login("ana@example.test", "senha-de-teste-longa").subscribe();
    csrf(); http.expectOne(API + "/login").flush({ data: jwt });
  }

  it("cadastra enviando confirmação e armazena o acesso somente na instância do serviço", () => {
    auth.register(" Ana ", " ana@example.test ", "senha-de-teste-longa", "senha-de-teste-longa").subscribe();
    csrf();
    const req = http.expectOne(API + "/register");
    expect(req.request.headers.get("X-XSRF-TOKEN")).toBe("csrf-ficticio");
    expect(req.request.body).toEqual({ nome: "Ana", email: "ana@example.test", senha: "senha-de-teste-longa", confirmacaoSenha: "senha-de-teste-longa" });
    req.flush({ data: jwt });
    expect(auth.user()?.nome).toBe("Ana");
  });

  it("envia Bearer para a API protegida sem vazar o token para terceiros", () => {
    login();
    auth.currentUser().subscribe();
    const me = http.expectOne(API + "/me");
    expect(me.request.headers.get("Authorization")).toBe("Bearer token-ficticio");
    me.flush({ data: jwt.usuario });
    TestBed.inject(HttpClient).get("https://example.test/api/v1/dados").subscribe();
    const externo = http.expectOne("https://example.test/api/v1/dados");
    expect(externo.request.headers.has("Authorization")).toBe(false);
    externo.flush({});
  });

  it("recupera sessão por renovação e compartilha uma única requisição concorrente", () => {
    auth.restaurar().subscribe();
    auth.renovar().subscribe();
    csrf();
    const renovar = http.expectOne(API);
    expect(renovar.request.method).toBe("PUT");
    expect(renovar.request.headers.has("Authorization")).toBe(false);
    renovar.flush({ data: jwt });
    expect(auth.user()?.idUsuario).toBe(1);
    expect(auth.restaurando()).toBe(false);
  });

  it("tenta renovar uma vez após 401 e repete a consulta com o token novo", () => {
    login(); auth.currentUser().subscribe();
    http.expectOne(API + "/me").flush({}, { status: 401, statusText: "Unauthorized" });
    csrf(); http.expectOne(API).flush({ data: { ...jwt, token: "novo-token" } });
    const retry = http.expectOne(API + "/me");
    expect(retry.request.headers.get("Authorization")).toBe("Bearer novo-token");
    retry.flush({ data: jwt.usuario });
  });

  it("limpa acesso quando a renovação expira e ao concluir logout", () => {
    login(); auth.logout().subscribe();
    csrf(); const logout = http.expectOne(API + "/logout");
    expect(auth.user()).not.toBeNull();
    logout.flush({});
    expect(auth.user()).toBeNull();
    auth.restaurar().subscribe({ error: () => undefined });
    csrf(); http.expectOne(API).flush({}, { status: 401, statusText: "Unauthorized" });
    expect(auth.user()).toBeNull();
  });

  it("aguarda rotação em andamento antes de fazer logout", () => {
    login(); auth.renovar().subscribe(); auth.logout().subscribe();
    csrf(); http.expectOne(API).flush({ data: jwt });
    csrf(); http.expectOne(API + "/logout").flush({});
    expect(auth.user()).toBeNull();
  });
});
