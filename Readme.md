# Cláusula — geração de contratos

Base inicial do software descrito em [PlanoProjeto.md](PlanoProjeto.md). **Cláusula é um nome provisório**, adotado apenas para a interface. O plano é a fonte de requisitos e registra os padrões definidos pelo responsável pelo projeto.

Fase inicial, projeto receberá mudanças e README será atualizado.

## O que está implementado

- Interface Angular em português, com biblioteca, busca e filtros.
- Cadastro, login, consulta da conta e logout com Spring Security.
- PostgreSQL para contas; migração versionada com Flyway.
- Motor de documentos hexagonal, executado no navegador, sem dependência de Angular no núcleo.
- Três minutas demonstrativas e três estilos: prestação de serviços, compra e venda e confidencialidade.
- Prévia, validação, download em HTML e impressão para PDF pelo navegador.
- Testes unitários e de integração.

Os modelos precisam de definição de conteúdo e revisão jurídica antes de uso real. Não há assinatura eletrônica, cobrança, limitação de uso ou personalização/salvamento de modelos nesta etapa. A geração está aberta a visitantes nesta versão; a política de acesso e os limites serão definidos no segundo marco.

## Executar com Docker

Requer Docker Desktop em execução, com contêineres Linux.

```powershell
Copy-Item .env.example .env
# Edite .env e substitua DB_PASSWORD por uma senha local.
docker compose up --build
```

Acesse **http://localhost:8080**. O Angular é compilado e incluído no JAR do Spring: uma aplicação monolítica, acompanhada do banco. O build executa os testes dos dois projetos. O PostgreSQL do Compose usa a porta local **5433**, evitando a porta padrão de uma instalação existente.

```powershell
docker compose down
```

Esse comando preserva o volume do banco. A senha de `.env` inicializa um volume novo; alterar apenas o arquivo não muda a senha de um banco já inicializado. `.env` é utilizado pelo Compose e não é carregado automaticamente pelo Spring em execução direta.

## Desenvolvimento sem Docker

Requisitos: **JDK 21 ou superior**, `JAVA_HOME` apontando para o JDK, **Node 24** e PostgreSQL **17**. O Maven Wrapper está incluído; na primeira execução baixa Maven 3.9.11. Não é necessário instalar Maven globalmente.

Crie um banco vazio dedicado chamado `contratos` e um usuário com permissões nesse banco. Não use um banco compartilhado com outra aplicação. Depois, em um terminal:

```powershell
cd backend
$env:DB_URL = 'jdbc:postgresql://localhost:5432/contratos'
$env:DB_USERNAME = 'contratos'
$env:DB_PASSWORD = 'sua-senha-local'
.\mvnw.cmd spring-boot:run
```

Em outro terminal:

```powershell
cd frontend
npm.cmd ci
npm.cmd start
```

Acesse **http://127.0.0.1:4200**. O proxy encaminha `/api` para `127.0.0.1:8080`, mantendo cookies e CSRF na mesma origem. Use `npm.cmd` no PowerShell se a política de execução impedir `npm.ps1`. Nunca desabilite a proteção CSRF para resolver problemas de integração.

Para gerar um único JAR fora do Docker, execute `npm.cmd run build` em `frontend`, seguido de `./mvnw.cmd clean package -Pbundle-frontend` em `backend`. Inicie com `java -jar target/contratos-0.1.0-SNAPSHOT.jar`, mantendo as variáveis do banco no terminal. A interface fica na porta 8080.

## Testar

```powershell
# Na pasta frontend
npm.cmd test
npm.cmd run build

# Na pasta backend
.\mvnw.cmd test
```

Os testes padrão do backend usam H2 em modo PostgreSQL, sem acessar bancos externos. Para rodar a mesma suíte contra PostgreSQL, informe um **banco exclusivo e descartável**: os testes apagam as contas da base configurada antes de cada cenário.

```powershell
.\mvnw.cmd test '-Dspring.datasource.url=jdbc:postgresql://localhost:5433/contratos_test' '-Dspring.datasource.username=contratos' '-Dspring.datasource.password=sua-senha-de-teste'
```

Validação inicial: build Angular, 10 testes frontend e 5 testes backend aprovados; a suíte backend também passou contra uma instância PostgreSQL 18.2 isolada. O Compose mantém PostgreSQL 17, versão compatível com a versão de Flyway gerenciada pelo Spring escolhido. O build Docker ainda precisa ser executado com o daemon disponível.

## Estrutura e decisões

```text
backend/src/main/java/br/com/contratos/
  common/config/                Segurança e tratamento de erros
  common/controllers/           Interface HTTP compartilhada
  common/dto/                   Objetos de transferência de dados
  common/services/              Regras de autenticação e usuários
  common/models/                Entidades compartilhadas
  common/repositories/          Persistência compartilhada
  contratos/                    Regra principal (etapa posterior)
backend/src/main/resources/db/   Migrações Flyway
frontend/src/app/
  core/                         Integração de autenticação
  features/                     Interface de conta e editor
  documents/domain/             Tipos e regras independentes
  documents/application/        Geração e exportação
  documents/ports/              Contratos das dependências
  documents/adapters/           Modelos estáticos, HTML e download
docs/                           Arquitetura e pesquisa inicial
```

Detalhes em [Arquitetura](docs/Arquitetura.md) e [Pesquisa inicial de mercado](docs/PesquisaMercado.md).

O servidor persiste somente UUID, nome, e-mail normalizado, hash de senha e data de criação. Senhas usam PBKDF2 com salt. A sessão fica na memória do servidor; o navegador recebe um cookie HttpOnly. Reiniciar a aplicação encerra as sessões. Os formulários de contratos não fazem chamadas HTTP nem utilizam localStorage, sessionStorage ou IndexedDB. O download é salvo no dispositivo por ação explícita do usuário.

## Próximas decisões do plano

1. Definir público inicial, categorias prioritárias e conteúdo revisado dos modelos.
2. Definir formato de edição e exportação: PDF direto, DOCX ou ambos, usando novos adaptadores.
3. Definir onde salvar modelos personalizados, mantendo separados os campos preenchidos e a estrutura do modelo.
4. Definir limites e planos. Um contador apenas no navegador não garante cobrança ou limite de uso; será necessária uma decisão explícita sobre metadados mínimos no servidor e nível de controle esperado.
5. Antes de publicar: recuperação de senha, verificação de e-mail, proteção contra tentativas repetidas, política de privacidade, observabilidade sem conteúdo sensível e revisão da autenticação. A implantação deverá usar HTTPS e `COOKIE_SECURE=true`; os padrões atuais são para desenvolvimento local.

Hospedagem e preços continuam em aberto, como previsto no plano. Nenhuma aplicação foi publicada em serviço externo.
