import { TestBed } from "@angular/core/testing";
import { provideHttpClient } from "@angular/common/http";
import {
  HttpTestingController,
  provideHttpClientTesting,
} from "@angular/common/http/testing";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { AuthService } from "./auth.service";

describe("AuthService", () => {
  let auth: AuthService;
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it("obtém CSRF antes do cadastro e envia apenas os dados da conta", () => {
    auth
      .register(" Ana ", " ana@example.com ", "senha-de-teste-longa")
      .subscribe();
    http
      .expectOne("/api/auth/csrf")
      .flush({ headerName: "X-CSRF-TOKEN", token: "csrf-test" });
    const request = http.expectOne("/api/auth/register");
    expect(request.request.headers.get("X-CSRF-TOKEN")).toBe("csrf-test");
    expect(request.request.body).toEqual({
      name: "Ana",
      email: "ana@example.com",
      password: "senha-de-teste-longa",
    });
    request.flush({ id: "123", name: "Ana", email: "ana@example.com" });
    expect(auth.user()).toBeNull();
  });

  it("codifica a senha para form login e recupera o usuário autenticado", () => {
    auth.login("ana@example.com", "senha&+segura").subscribe();
    http
      .expectOne("/api/auth/csrf")
      .flush({ headerName: "X-CSRF-TOKEN", token: "login-token" });
    const request = http.expectOne("/api/auth/login");
    expect(request.request.body).toContain("password=senha%26%2Bsegura");
    request.flush(null, { status: 204, statusText: "No Content" });
    http
      .expectOne("/api/auth/me")
      .flush({ id: "123", name: "Ana", email: "ana@example.com" });
    expect(auth.user()?.name).toBe("Ana");
  });

  it("só limpa o usuário depois que o servidor encerra a sessão", () => {
    auth.user.set({ id: "123", name: "Ana", email: "ana@example.com" });
    auth.logout().subscribe();
    http
      .expectOne("/api/auth/csrf")
      .flush({ headerName: "X-CSRF-TOKEN", token: "logout-token" });
    const request = http.expectOne("/api/auth/logout");
    expect(auth.user()).not.toBeNull();
    request.flush(null, { status: 204, statusText: "No Content" });
    expect(auth.user()).toBeNull();
  });
});
