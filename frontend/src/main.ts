import { bootstrapApplication } from "@angular/platform-browser";
import { provideHttpClient, withInterceptors } from "@angular/common/http";
import { autenticacaoInterceptor } from "./app/core/autenticacao.interceptor";
import { App } from "./app/app";

bootstrapApplication(App, { providers: [provideHttpClient(withInterceptors([autenticacaoInterceptor]))] }).catch(
  console.error,
);
