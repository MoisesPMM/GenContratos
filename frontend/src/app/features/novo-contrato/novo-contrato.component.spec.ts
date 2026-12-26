import { TestBed } from "@angular/core/testing";
import { expect, it } from "vitest";
import { NovoContratoComponent } from "./novo-contrato.component";

it("inclui cláusulas, remove a primeira e preserva os dados ao voltar da prévia", async () => {
  const fixture = TestBed.createComponent(NovoContratoComponent);
  const tela: HTMLElement = fixture.nativeElement;
  await fixture.whenStable();

  async function preencher(id: string, valor: string) {
    const campo = tela.querySelector<HTMLInputElement>("#" + id)!;
    campo.value = valor;
    campo.dispatchEvent(new Event("input", { bubbles: true }));
    await fixture.whenStable();
  }

  async function clicar(seletor: string) {
    tela.querySelector<HTMLButtonElement>(seletor)!.click();
    await fixture.whenStable();
  }

  await preencher("titulo", "Serviços de pintura");
  for (const titulo of ["Rascunho", "Escopo"]) {
    await preencher("tituloClausula", titulo);
    await preencher("conteudo", "Pintura da fachada");
    expect(tela.querySelector<HTMLButtonElement>(".primary")!.disabled).toBe(true);
    await clicar(".secondary");
  }
  await clicar(".clausula button");
  await clicar(".primary");
  const previa = tela.querySelector("article")!;
  expect(previa.textContent).toContain("1. Escopo");
  expect(previa.textContent).toContain("Pintura da fachada");
  expect(previa.textContent).not.toContain("Rascunho");
  await clicar("article button");
  expect(tela.querySelector<HTMLInputElement>("#titulo")!.value).toBe("Serviços de pintura");
});
