import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { describe, expect, it } from 'vitest';
import { AccountComponent } from './account.component';

describe('AccountComponent', () => {
  it('valida o cadastro e direciona ao login sem manter a senha no formulário', async () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const fixture = TestBed.createComponent(AccountComponent);
    const http = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
    const root = fixture.nativeElement as HTMLElement;
    (root.querySelectorAll('.segmented button')[1] as HTMLButtonElement).click();
    await fixture.whenStable();
    const setInput = (id: string, value: string) => {
      const input = root.querySelector<HTMLInputElement>(`#${id}`)!;
      input.value = value;
      input.dispatchEvent(new Event('input', { bubbles: true }));
    };
    setInput('name', 'Pessoa de teste');
    setInput('email', 'teste@example.test');
    setInput('password', 'curta');
    await fixture.whenStable();
    expect(root.querySelector<HTMLButtonElement>('[type="submit"]')!.disabled).toBe(true);
    setInput('password', 'senha-ficticia-longa');
    await fixture.whenStable();
    root.querySelector<HTMLButtonElement>('[type="submit"]')!.click();
    http.expectOne('/api/auth/csrf').flush({ headerName: 'X-CSRF-TOKEN', token: 'token-test' });
    http.expectOne('/api/auth/register').flush({ id: '1', name: 'Pessoa de teste', email: 'teste@example.test' });
    await fixture.whenStable();
    expect(root.querySelector('[role="status"]')?.textContent).toContain('Conta criada');
    expect(root.querySelector<HTMLInputElement>('#password')!.value).toBe('');
    expect(root.querySelector('#name')).toBeNull();
    http.verify();
  });
});
