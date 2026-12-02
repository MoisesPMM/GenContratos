# Módulo de autenticação

## Decisões confirmadas em 02/12/2026

- Java 25 e Spring Boot 3.5.16; organização existente em `comum/config`, `comum/controllers`, `comum/model` e `comum/exceptions`.
- Cadastro inicial: nome, e-mail, senha e confirmação. CPF, CNPJ, telefone e organização não são coletados nem persistidos nesta etapa; valores nesses campos são rejeitados.
- Senhas com BCrypt; mínimo de 12 caracteres e máximo de 72 bytes UTF-8. Não há contas legadas a migrar.
- Acesso JWT por 15 minutos, somente em memória no Angular.
- Renovação por cookie HttpOnly, SameSite=Lax e Secure por padrão, limitada a sete dias desde o login. A validade total não aumenta a cada renovação.
- Logout imediato para a sessão/dispositivo correspondente. Outras sessões do mesmo usuário permanecem válidas.
- Banco contém somente o hash SHA-256 do segredo de renovação, vínculo com o usuário, validade, revogação e auditoria da sessão. Nenhum conteúdo de contrato.

## Endpoints

O contexto do servidor é `/api/v1`.

| Método | Rota | Resultado |
| --- | --- | --- |
| GET | /auth/csrf | Token e nome do cabeçalho CSRF em ApiResponse.data |
| POST | /auth/register | Cadastro e autenticação; 201 com JwtDTO |
| POST | /auth/login | Autenticação com e-mail/senha; 200 com JwtDTO |
| PUT | /auth | Rotação da renovação e emissão de novo JWT; 200 |
| GET | /auth/me | Consulta do usuário autenticado por Bearer |
| POST | /auth/logout | Revogação e remoção do cookie; 200 |

Todas as mutações exigem CSRF. O frontend busca `/auth/csrf` e envia o cabeçalho indicado. O cookie CSRF também é HttpOnly; o Angular recebe o valor pelo endpoint. Não há HttpSession de autenticação.

Exemplo de cadastro, exclusivamente com dados fictícios:

```json
{
  "nome": "Pessoa de teste",
  "email": "pessoa@example.test",
  "senha": "senha-ficticia-longa",
  "confirmacaoSenha": "senha-ficticia-longa"
}
```

Login usa JSON com `email` e `senha`. O cadastro já autentica. Em caso de sucesso, `data` contém `token`, `expiration` (UTC) e `usuario`, com `idUsuario`, `nome` e `email`. Falhas utilizam o ApiResponse do projeto, com `error`, `message` e o status HTTP correspondente. Nenhuma entidade JPA é retornada.

## Fluxo interno

O controller delega a LoginService. UsuarioService valida o cadastro, normaliza o e-mail e fornece UserDetails ao AuthenticationManager do Spring. TokenService assina e verifica JWT com a biblioteca Auth0 já existente. FiltroJwt verifica assinatura, emissor, audiência, expiração e a situação da sessão no banco antes de preencher o SecurityContext.

A consulta da sessão por requisição é intencional: permite revogar imediatamente um JWT já emitido. A solução não promete validação de acesso completamente independente do banco.

O refresh utiliza bloqueio da linha e troca o hash de forma transacional. O segredo anterior deixa de funcionar. O cliente compartilha a renovação em andamento dentro da mesma aba; o logout aguarda essa rotação antes de revogar. Aberturas simultâneas de várias abas podem disputar o cookie: um refresh antigo será rejeitado e a aba pode precisar recuperar novamente a sessão. Não há coordenação entre abas nesta etapa.

Os DTOs de senha e token possuem toString redigido. Os arrays de senha são limpos após o processamento, sem promessa de remoção completa das cópias criadas pelo framework/encoder. Não existem logs de credenciais ou de conteúdo dos contratos.

## Configuração

- `JWT_SECRET`: segredo aleatório de pelo menos 32 bytes, somente em variável de ambiente.
- `JWT_ISSUER`: opcional; padrão `gencontratos`.
- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`: banco PostgreSQL do perfil dev.
- `COOKIE_SECURE`: true por padrão; false apenas no ambiente local HTTP.
- Perfil dev usa `ddl-auto=update`. Testes usam H2 isolado e `create-drop`.

A chave JWT permanece estável entre reinicializações para manter os acessos válidos; trocá-la invalida os JWTs emitidos, mas as sessões de renovação ainda podem emitir novos tokens.

## Validação e limites

Testes backend cobrem cadastro, hash de senha, e-mail normalizado e duplicado, confirmação divergente, tamanho UTF-8 da senha, autenticação inválida, tokens adulterados/expirados, refresh expirado/reutilizado, logout por dispositivo e CSRF real sem HttpSession.

Testes Angular cobrem confirmação, armazenamento em memória, Bearer somente para a API local, recuperação por cookie, renovação única concorrente, retry após 401 e logout durante rotação. O build verifica os templates Angular.

Recuperação de senha, confirmação de e-mail, limitação de tentativas e limpeza periódica de sessões expiradas permanecem fora desta entrega. A chave de testes é fictícia. Não habilite captura de corpos de requisição ou envio de dados pessoais ao configurar observabilidade.

Referências de implementação: [CSRF no Spring Security](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) e [Auth0 java-jwt](https://github.com/auth0/java-jwt).
