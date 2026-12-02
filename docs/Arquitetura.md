# Arquitetura inicial

Referência: [PlanoProjeto.md](../PlanoProjeto.md), incluindo a atualização sobre arquitetura hexagonal no motor de documentos.

## Monólito com processamento de documentos no cliente

Angular e Spring ficam no mesmo repositório. Em desenvolvimento, o Angular CLI serve a interface e encaminha as requisições de conta ao Spring. O Dockerfile entrega a interface compilada como recursos estáticos do Spring em um único JAR. O banco é um serviço de infraestrutura, sem microserviços de negócio.

```mermaid
flowchart LR
  UI[Interface Angular] --> Accounts[API de contas Spring]
  Accounts --> DB[(PostgreSQL: contas)]
  UI --> Engine[Motor de documentos no navegador]
  Templates[Modelos estáticos] --> Engine
  Engine --> Preview[Prévia textual]
  Engine --> HTML[Download HTML]
  Preview --> Print[Impressão / PDF pelo navegador]
```

Não existe endpoint que receba conteúdo de contratos. Não há telemetria, serviços de fontes externos, upload ou persistência local automática. Os dados são mantidos na memória da tela; sair do editor ou recarregar a página os descarta. A interface comunica esse comportamento. Arquivos baixados e a impressão ficam sob controle do usuário e do navegador.

## Hexágono do motor

O núcleo fica em `frontend/src/app/documents`. A arquitetura hexagonal foi aplicada no cliente para atender simultaneamente aos requisitos de isolamento e processamento client-side.

- **Domínio:** `ContractTemplate`, `ContractField`, `ContractDocument`, `ContractValues` e `DocumentValidationError`. Não importa Angular, DOM ou HTTP.
- **Aplicação:** `DocumentEngine` expõe os casos de uso de listar modelos, gerar prévia, validar documento e exportar. Recebe suas dependências por construtor.
- **Portas de saída:** `TemplateRepository`, `DocumentRenderer` e `FileDownload`.
- **Adaptadores de saída:** catálogo estático, renderizador HTML com escape explícito e download via Blob/Object URL.
- **Adaptador de entrada:** componente Angular de edição. O arquivo `document-engine.provider.ts` realiza a composição das dependências.

Uma saída PDF ou DOCX poderá implementar outra porta/adaptador sem mover o preenchimento para o servidor. Hoje o PDF usa a impressão nativa da página, e não um gerador PDF dedicado. A prévia renderiza texto por interpolação Angular; o exportador escapa caracteres HTML e adiciona CSP que impede scripts no documento exportado.

Modelos usam placeholders simples, como `{{partyA}}`. Valores são substituídos uma única vez: texto inserido pelo usuário não é reinterpretado como template ou código. Modelos com placeholders desconhecidos são rejeitados. Campos vazios são permitidos apenas na prévia; exportação e impressão exigem todos os campos válidos.

O layout pertence ao modelo e fica restrito a três opções tipadas. O segundo marco precisa definir até onde a personalização poderá alterar conteúdo e estilos, antes de aceitar templates externos.

## Contas e autenticação

A implementação atual está em comum/config, comum/controllers e comum/model/{dto,entities,repositories,services}. Controllers delegam aos serviços e retornam DTOs pelo ApiResponse. As regras confirmadas e os endpoints JWT estão documentados em [Autenticação](Autenticacao.md).

Identificadores são Long/IDENTITY. Senhas usam BCrypt; sessões de renovação são persistidas com hash do segredo. O esquema é atualizado pelo Hibernate no desenvolvimento, sem Flyway. O cadastro já autentica.

## Testes e limites

O núcleo é testado com adaptadores em memória e um download substituído por spy. Os testes cobrem todos os modelos, ausência de campos, limites, placeholders desconhecidos e texto contendo HTML. O serviço de autenticação Angular testa a sequência CSRF → mutação → consulta da conta.

O backend tem testes de unidade de normalização/hash e testes integrados que atravessam os filtros de segurança, validação, serviço, repositório e persistência. O teste principal usa tokens CSRF reais, cadastro, login, consulta autenticada, renovação e logout; outros cenários cobrem requisições sem autenticação, sem CSRF, senhas curtas e contas duplicadas.

O segundo marco não deve prometer limites antifraude baseados apenas no cliente: código entregue ao navegador pode ser inspecionado e executado independentemente da API. Será preciso definir se os limites controlam funcionalidades da plataforma ou a geração em si, e quais metadados de uso são permitidos no servidor, sem armazenar conteúdo de contrato.

Referências técnicas consultadas em 26/11/2026: [compatibilidade Angular](https://angular.dev/reference/versions), [proteção CSRF no Spring Security](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) e [Spring Boot](https://spring.io/projects/spring-boot). Angular 21 é compatível com o Node 24 instalado; versões exatas das dependências frontend estão em `package-lock.json`.
