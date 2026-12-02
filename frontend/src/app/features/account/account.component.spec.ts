import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { describe, expect, it } from 'vitest';
import { AccountComponent } from './account.component';

describe('Cadastro', () => {
  it('impede confirmação divergente e limpa senhas após cadastrar e autenticar', async () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const fixture = TestBed.createComponent(AccountComponent);
    const http = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
    const root = fixture.nativeElement as HTMLElement;
    (root.querySelectorAll('.segmented button')[1] as HTMLButtonElement).click();
    await fixture.whenStable();
    const preencher = (id: string, valor: string) => {
      const input = root.querySelector<HTMLInputElement>('#' + id)!;
      input.value = valor; input.dispatchEvent(new Event('input', { bubbles: true }));
    };
    preencher('name', 'Pessoa de teste'); preencher('email', 'teste@example.test');
    preencher('password', 'senha-ficticia-longa'); preencher('confirmacaoSenha', 'outra-senha-longa');
    await fixture.whenStable();
    expect(root.querySelector<HTMLButtonElement>('[type="submit"]')!.disabled).toBe(true);
    preencher('confirmacaoSenha', 'senha-ficticia-longa');
    await fixture.whenStable();
    root.querySelector<HTMLButtonElement>('[type="submit"]')!.click();
    http.expectOne('/api/v1/auth/csrf').flush({ data: { headerName: 'X-XSRF-TOKEN', token: 'csrf' } });
    http.expectOne('/api/v1/auth/register').flush({ data: {
      token: 'jwt', expiration: '2099-01-01T00:00:00',
      usuario: { idUsuario: 1, nome: 'Pessoa de teste', email: 'teste@example.test' },
    }});
    await fixture.whenStable();
    expect(root.textContent).toContain('Olá, Pessoa de teste.');
    expect(fixture.componentInstance.password).toBe('');
    expect(fixture.componentInstance.confirmacaoSenha).toBe('');
    http.verify();
  });
});
