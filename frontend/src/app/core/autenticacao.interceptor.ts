import { inject } from "@angular/core";
import { HttpErrorResponse, HttpInterceptorFn } from "@angular/common/http";
import { catchError, switchMap, throwError } from "rxjs";
import { AuthService } from "./auth.service";

const PUBLICOS = new Set(["/api/v1/auth", "/api/v1/auth/csrf", "/api/v1/auth/login", "/api/v1/auth/register", "/api/v1/auth/logout"]);

export const autenticacaoInterceptor: HttpInterceptorFn = (request, next) => {
  const caminho = request.url.split("?")[0];
  // Nunca encaminhar credenciais para URLs externas.
  if (!caminho.startsWith("/api/v1/") || PUBLICOS.has(caminho)) return next(request);
  const auth = inject(AuthService);
  return auth.obterToken().pipe(switchMap(token =>
    next(request.clone({ setHeaders: { Authorization: "Bearer " + token } })).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status !== 401) return throwError(() => error);
        return auth.renovar().pipe(switchMap(jwt =>
          next(request.clone({ setHeaders: { Authorization: "Bearer " + jwt.token } }))));
      }),
    ),
  ));
};
