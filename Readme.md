# GenContratos

Aplicação em desenvolvimento para preparação de minutas de contratos. **Cláusula** é o nome provisório da interface.

## Funcionalidades atuais

- Angular em português, com biblioteca, busca, filtros, prévia e download de minutas em HTML.
- Impressão para PDF pelo navegador.
- Motor de documentos hexagonal executado no cliente.
- Cadastro, login JWT, recuperação da sessão por cookie e logout por dispositivo.
- Spring Boot 3.5.16, Java 25, PostgreSQL, Lombok e testes JUnit/Mockito.

Os modelos são demonstrativos e precisam de revisão antes de uso real. Não há assinatura eletrônica, cobrança, limites de planos ou persistência do conteúdo de contratos.

## Desenvolvimento local

Requisitos: JDK 25, Node 24 e PostgreSQL. Configure JAVA_HOME para o JDK. O Maven Wrapper está incluído.

Em um terminal PowerShell, usando um banco dedicado já criado:

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://localhost:5432/contratos'
$env:SPRING_DATASOURCE_USERNAME = 'contratos'
$env:SPRING_DATASOURCE_PASSWORD = 'sua-senha-local'
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
$env:COOKIE_SECURE = 'false'
.\mvnw.cmd spring-boot:run
```

O comando de geração do segredo acima requer PowerShell 7. Guarde o segredo fora do Git para reutilizá-lo em outras inicializações; não o inclua no código.

Em outro terminal:

```powershell
cd frontend
npm.cmd ci
npm.cmd start
```

Acesse **http://127.0.0.1:4200**. O proxy encaminha as requisições de autenticação para **http://127.0.0.1:8080/api/v1/auth**. Use o mesmo hostname durante o fluxo para manter os cookies na mesma origem. O perfil dev usa `ddl-auto=update`; não recrie um banco com dados a preservar.

O arquivo `.env` é utilizado pelo Docker Compose; não é carregado automaticamente pela execução direta do Spring.

## Docker

O Compose inicia PostgreSQL 17, o backend Java 25 e a interface Angular com Nginx. No Linux, copie `.env.example` para `.env` com `cp .env.example .env` se o arquivo ainda não existir.

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
# Defina DB_PASSWORD e JWT_SECRET no arquivo .env.
docker compose up --build
```

Acesse **http://127.0.0.1:4200**. O Nginx encaminha `/api/` ao backend na porta 8080. O PostgreSQL usa a porta local 5433. Use cookies Secure em HTTPS. Em **Novo contrato**, adicione cláusulas e gere uma prévia para testes. O conteúdo é descartado ao sair da tela.

`docker compose down` encerra os contêineres preservando o volume. Alterar DB_PASSWORD no .env não modifica a senha de um banco já inicializado.

## Testes

```powershell
# backend
.\mvnw.cmd test

# frontend
npm.cmd test
npm.cmd run build
```

O backend usa H2 isolado em modo PostgreSQL, com criação e remoção do esquema. Nunca aponte essa configuração de testes para uma base que contenha dados a preservar.

Validação em 02/12/2026: 9 testes backend, 16 testes frontend e build Angular aprovados. A execução Docker e a inspeção visual em navegador não foram validadas nesta rodada.

## Organização

```text
backend/src/main/java/br/com/contratos/
  comum/config/
  comum/controllers/
  comum/exceptions/
  comum/model/dto/
  comum/model/entities/
  comum/model/repositories/
  comum/model/services/
  comum/util/
  gerador/entities/              Modelagem inicial, ainda sem persistência
frontend/src/app/
  core/                          Integração da autenticação
  features/                      Conta e editor
  documents/                     Núcleo, portas e adaptadores do motor
```

Detalhes em [Autenticação](docs/Autenticacao.md), [Arquitetura](docs/Arquitetura.md) e [Pesquisa de mercado](docs/PesquisaMercado.md).

O cadastro inicial usa apenas nome, e-mail, senha e confirmação. Tokens de acesso ficam em memória; o segredo de renovação fica em cookie HttpOnly e seu hash no banco. Dados dos contratos ficam na memória do navegador e são descartados ao sair da tela. Baixe o documento antes de sair.

Recuperação de senha, verificação de e-mail, proteção contra tentativas repetidas e planos comerciais ainda não estão implementados.
