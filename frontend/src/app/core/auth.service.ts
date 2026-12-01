import { inject, Injectable, signal } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { switchMap, tap } from "rxjs";

export interface UserAccount {
  id: string;
  name: string;
  email: string;
}
interface CsrfToken {
  headerName: string;
  token: string;
}

@Injectable({ providedIn: "root" })
export class AuthService {
  private readonly http = inject(HttpClient);
  readonly user = signal<UserAccount | null>(null);

  currentUser() {
    return this.http
      .get<UserAccount>("/api/auth/me")
      .pipe(tap((user) => this.user.set(user)));
  }

  register(name: string, email: string, password: string) {
    return this.post<UserAccount>("/api/auth/register", {
      name: name.trim(),
      email: email.trim(),
      password,
    });
  }

  login(email: string, password: string) {
    const body = new URLSearchParams({ username: email.trim(), password });
    return this.post<void>(
      "/api/auth/login",
      body.toString(),
      "application/x-www-form-urlencoded",
    ).pipe(switchMap(() => this.currentUser()));
  }

  logout() {
    return this.post<void>("/api/auth/logout", {}).pipe(
      tap(() => this.user.set(null)),
    );
  }

  private post<T>(
    url: string,
    body: unknown,
    contentType = "application/json",
  ) {
    return this.http
      .get<CsrfToken>("/api/auth/csrf")
      .pipe(
        switchMap((csrf) =>
          this.http.post<T>(url, body, {
            headers: {
              [csrf.headerName]: csrf.token,
              "Content-Type": contentType,
            },
          }),
        ),
      );
  }
}
