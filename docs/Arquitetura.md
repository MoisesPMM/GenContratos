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

Conforme a organização definida pelo responsável pelo projeto, `common` concentra autenticação, usuários e ferramentas compartilhadas, com os pacotes `config`, `controllers`, `dto`, `models`, `repositories` e `services`. Posteriormente, `contratos` reunirá os controllers, models, repositories e services da regra de negócio principal. Packages, imports e testes devem acompanhar essa estrutura.

Os detalhes de autenticação e identificadores descritos abaixo correspondem à implementação inicial. A adequação à nova modelagem depende da definição de `BaseEntity` e do fluxo associado a `JwtDTO`; consulte as decisões pendentes em [PlanoProjeto.md](../PlanoProjeto.md).

| Endpoint | Método | Função |
| --- | --- | --- |
| `/api/auth/csrf` | GET | Token CSRF associado à sessão |
| `/api/auth/register` | POST JSON | Cria conta, sem autenticar automaticamente |
| `/api/auth/login` | POST formulário | Autentica com username/e-mail e password |
| `/api/auth/me` | GET | Retorna UUID, nome e e-mail do usuário autenticado |
| `/api/auth/logout` | POST | Invalida sessão e remove cookie |

Todas as mutações exigem CSRF, inclusive cadastro e login. O frontend obtém um token antes de cada mutação e envia o cabeçalho informado pelo servidor. Spring Security gerencia a autenticação, troca de identificador da sessão, renovação de CSRF e logout. Não há tokens de autenticação em armazenamento JavaScript.

O banco tem restrição única sobre e-mail normalizado; o serviço trata a verificação inicial e o tratamento de erro cobre a concorrência de cadastros. A senha tem entre 12 e 128 caracteres e é armazenada como hash PBKDF2. A entidade nunca é serializada diretamente para HTTP. DTOs contendo senha/token têm representação textual ocultada para reduzir exposição em logs de diagnóstico.

## Testes e limites

O núcleo é testado com adaptadores em memória e um download substituído por spy. Os testes cobrem todos os modelos, ausência de campos, limites, placeholders desconhecidos e texto contendo HTML. O serviço de autenticação Angular testa a sequência CSRF → mutação → consulta da conta.

O backend tem testes de unidade de normalização/hash e testes integrados que atravessam os filtros de segurança, validação, serviço, repositório e migração. O teste principal usa tokens CSRF reais, cadastro, login, consulta autenticada e logout; outros cenários cobrem requisições sem autenticação, sem CSRF, senhas curtas e contas duplicadas.

O segundo marco não deve prometer limites antifraude baseados apenas no cliente: código entregue ao navegador pode ser inspecionado e executado independentemente da API. Será preciso definir se os limites controlam funcionalidades da plataforma ou a geração em si, e quais metadados de uso são permitidos no servidor, sem armazenar conteúdo de contrato.

Referências técnicas consultadas em 26/11/2026: [compatibilidade Angular](https://angular.dev/reference/versions), [proteção CSRF no Spring Security](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) e [Spring Boot](https://spring.io/projects/spring-boot). Angular 21 é compatível com o Node 24 instalado; versões exatas das dependências frontend estão em `package-lock.json`.
