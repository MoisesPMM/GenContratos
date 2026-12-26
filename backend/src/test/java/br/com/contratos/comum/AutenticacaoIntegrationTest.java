package br.com.contratos.comum;
import br.com.contratos.comum.model.repositories.*;
import br.com.contratos.comum.model.services.TokenService;
import com.fasterxml.jackson.databind.*;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import java.time.Instant;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AutenticacaoIntegrationTest {
    private static final String API = "/api/v1";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UsuarioRepository usuarios;
    @Autowired SessaoUsuarioRepository sessoes;
    @Autowired TokenService tokens;
    private static final String CADASTRO = """
        {"nome":"Ana Silva","email":"ANA@example.test","senha":"senha-de-teste-longa","confirmacaoSenha":"senha-de-teste-longa"}
        """;
    private static final String LOGIN = """
        {"email":"ana@example.test","senha":"senha-de-teste-longa"}
        """;
    @BeforeEach void limpar() { sessoes.deleteAll(); usuarios.deleteAll(); }
    private org.springframework.test.web.servlet.request.RequestPostProcessor csrf() {
        try {
            var response = mvc.perform(get(API + "/auth/csrf").contextPath(API)).andReturn().getResponse();
            var data = mapper.readTree(response.getContentAsString()).path("data");
            Cookie cookie = response.getCookie("XSRF-TOKEN");
            return request -> {
                var cookies = new java.util.ArrayList<Cookie>();
                if (request.getCookies() != null) cookies.addAll(java.util.Arrays.asList(request.getCookies()));
                cookies.add(cookie);
                request.setCookies(cookies.toArray(Cookie[]::new));
                request.addHeader(data.path("headerName").asText(), data.path("token").asText());
                return request;
            };
        } catch (Exception e) { throw new AssertionError("Falha ao obter CSRF real", e); }
    }
    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contextPath(API).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body);
    }
    private MvcResult cadastrar() throws Exception {
        return mvc.perform(json(post(API + "/auth/register"), CADASTRO))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.data.usuario.nome").value("Ana Silva"))
            .andExpect(jsonPath("$.data.usuario.senha").doesNotExist()).andReturn();
    }
    private String token(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString()).path("data").path("token").asText();
    }
    private Cookie cookie(MvcResult result) { return result.getResponse().getCookie("renovacao"); }

    @Test void cadastrarRenovarESairInvalidaAcessoDoDispositivo() throws Exception {
        var cadastro = cadastrar();
        var refresh = cookie(cadastro);
        assertThat(refresh.isHttpOnly()).isTrue();
        assertThat(refresh.getPath()).isEqualTo(API + "/auth");
        assertThat(refresh.getMaxAge()).isBetween(604790, 604800);
        assertThat(usuarios.findByEmail("ana@example.test").orElseThrow().getSenha()).startsWith("$2");
        assertThat(sessoes.findAll().getFirst().getHashRenovacao()).hasSize(64).isNotEqualTo(refresh.getValue());
        mvc.perform(get(API + "/auth/me").contextPath(API).header("Authorization", "Bearer " + token(cadastro)))
            .andExpect(status().isOk());
        var novo = mvc.perform(put(API + "/auth").contextPath(API).with(csrf()).cookie(refresh))
            .andExpect(status().isOk()).andReturn();
        assertThat(cookie(novo).getValue()).isNotEqualTo(refresh.getValue());
        mvc.perform(put(API + "/auth").contextPath(API).with(csrf()).cookie(refresh)).andExpect(status().isUnauthorized());
        mvc.perform(post(API + "/auth/logout").contextPath(API).with(csrf()).cookie(cookie(novo)))
            .andExpect(status().isOk()).andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie().maxAge("renovacao", 0));
        mvc.perform(get(API + "/auth/me").contextPath(API).header("Authorization", "Bearer " + token(novo)))
            .andExpect(status().isUnauthorized());
        mvc.perform(put(API + "/auth").contextPath(API).with(csrf()).cookie(cookie(novo))).andExpect(status().isUnauthorized());
    }

    @Test void loginAceitaEmailColadoComEspacosNasExtremidades() throws Exception {
        cadastrar();
        var entrada = LOGIN.replace("ana@example.test", "  ANA@example.test  ");
        mvc.perform(json(post(API + "/auth/login"), entrada))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.usuario.email").value("ana@example.test"));
    }

    @Test void loginNormalizaEmailELogoutNaoAfetaOutroDispositivo() throws Exception {
        var primeiro = cadastrar();
        var segundo = mvc.perform(json(post(API + "/auth/login"), LOGIN.replace("ana@", "ANA@")))
            .andExpect(status().isOk()).andReturn();
        mvc.perform(post(API + "/auth/logout").contextPath(API).with(csrf()).cookie(cookie(primeiro))).andExpect(status().isOk());
        mvc.perform(get(API + "/auth/me").contextPath(API).header("Authorization", "Bearer " + token(segundo))).andExpect(status().isOk());
    }

    @Test void rejeitarSenhaIncorretaDuplicidadeConfirmacaoEEntradaExtra() throws Exception {
        cadastrar();
        mvc.perform(json(post(API + "/auth/login"), LOGIN.replace("senha-de-teste-longa", "senha-errada"))).andExpect(status().isUnauthorized());
        mvc.perform(json(post(API + "/auth/register"), CADASTRO.replace("ANA@", "ana@"))).andExpect(status().isConflict());
        mvc.perform(json(post(API + "/auth/register"), CADASTRO.replace("\"confirmacaoSenha\":\"senha-de-teste-longa\"", "\"confirmacaoSenha\":\"outra-senha-longa\""))).andExpect(status().isBadRequest());
        mvc.perform(json(post(API + "/auth/register"), CADASTRO.replace("\"nome\"", "\"cpf\":\"12345678900\",\"nome\""))).andExpect(status().isBadRequest());
        mvc.perform(json(post(API + "/auth/register"), CADASTRO.replace("senha-de-teste-longa", "curta"))).andExpect(status().isBadRequest());
        assertThat(usuarios.count()).isEqualTo(1);
    }

    @Test void rejeitarTokensExpiradosAssinaturaAlteradaESessaoExpirada() throws Exception {
        var cadastro = cadastrar();
        String original = token(cadastro);
        String adulterado = (original.startsWith("a") ? "b" : "a") + original.substring(1);
        mvc.perform(get(API + "/auth/me").contextPath(API).header("Authorization", "Bearer " + adulterado)).andExpect(status().isUnauthorized());
        var sessao = sessoes.findAll().getFirst();
        var usuario = usuarios.findByEmail("ana@example.test").orElseThrow();
        String expirado = tokens.emitir(usuario.getId(), sessao.getId(), Instant.now().minusSeconds(60));
        mvc.perform(get(API + "/auth/me").contextPath(API).header("Authorization", "Bearer " + expirado)).andExpect(status().isUnauthorized());
        sessao.setExpiraEm(Instant.now().minusSeconds(1)); sessoes.saveAndFlush(sessao);
        mvc.perform(put(API + "/auth").contextPath(API).with(csrf()).cookie(cookie(cadastro))).andExpect(status().isUnauthorized());
    }

    @Test void exigirCsrfEAutenticacao() throws Exception {
        mvc.perform(get(API + "/auth/me").contextPath(API)).andExpect(status().isUnauthorized());
        mvc.perform(post(API + "/auth/register").contextPath(API).contentType(MediaType.APPLICATION_JSON).content(CADASTRO)).andExpect(status().isForbidden());
        mvc.perform(put(API + "/auth").contextPath(API)).andExpect(status().isForbidden());
        mvc.perform(post(API + "/auth/logout").contextPath(API)).andExpect(status().isForbidden());
        mvc.perform(json(post(API + "/auth/register"), "{}")).andExpect(status().isBadRequest());
    }

    @Test void obterCsrfRealEUsarSemCriarHttpSession() throws Exception {
        var result = mvc.perform(get(API + "/auth/csrf").contextPath(API)).andExpect(status().isOk()).andReturn();
        var data = mapper.readTree(result.getResponse().getContentAsString()).path("data");
        assertThat(result.getRequest().getSession(false)).isNull();
        mvc.perform(post(API + "/auth/register").contextPath(API).cookie(result.getResponse().getCookie("XSRF-TOKEN"))
                .header(data.path("headerName").asText(), data.path("token").asText())
                .contentType(MediaType.APPLICATION_JSON).content(CADASTRO))
            .andExpect(status().isCreated());
    }
}
