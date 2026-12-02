import { TestBed } from '@angular/core/testing';
import { describe, expect, it, vi } from 'vitest';
import { EditorComponent } from './editor.component';
import { DOCUMENT_ENGINE } from '../../documents/document-engine.provider';
import { DocumentEngine } from '../../documents/application/document-engine';
import { StaticTemplateRepository } from '../../documents/adapters/static-template.repository';
import { HtmlDocumentRenderer } from '../../documents/adapters/html-document.renderer';

describe('EditorComponent', () => {
  async function setup() {
    const download = { save: vi.fn() };
    const templates = new StaticTemplateRepository();
    const engine = new DocumentEngine(templates, new HtmlDocumentRenderer(), download);
    TestBed.configureTestingModule({ providers: [{ provide: DOCUMENT_ENGINE, useValue: engine }] });
    const fixture = TestBed.createComponent(EditorComponent);
    fixture.componentRef.setInput('template', templates.list()[0]);
    await fixture.whenStable();
    return { fixture, download, root: fixture.nativeElement as HTMLElement };
  }

  it('destaca os campos obrigatórios e impede o download de um formulário vazio', async () => {
    const { fixture, download, root } = await setup();
    root.querySelector('form')!.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    await fixture.whenStable();
    expect(root.querySelectorAll('[aria-invalid="true"]').length).toBe(6);
    expect(root.querySelector('[role="status"]')?.textContent).toContain('Revise os campos');
    expect(download.save).not.toHaveBeenCalled();
  });

  it('atualiza a prévia com texto seguro e exporta sem dependências de rede', async () => {
    const { fixture, download, root } = await setup();
    for (const input of Array.from(root.querySelectorAll<HTMLInputElement | HTMLTextAreaElement>('input,textarea'))) {
      input.value = input.id === 'partyA' ? '<img src=x onerror=alert(1)>' : 'Dado fictício para teste';
      input.dispatchEvent(new Event('input', { bubbles: true }));
    }
    await fixture.whenStable();
    expect(root.querySelector('.document-paper')?.textContent).toContain('<img src=x onerror=alert(1)>');
    expect(root.querySelector('.document-paper img')).toBeNull();
    root.querySelector('form')!.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    await fixture.whenStable();
    expect(download.save).toHaveBeenCalledOnce();
    expect(download.save.mock.calls[0][0]).toContain('&lt;img');
    expect(root.querySelectorAll('[aria-invalid="true"]').length).toBe(0);
  });
});
