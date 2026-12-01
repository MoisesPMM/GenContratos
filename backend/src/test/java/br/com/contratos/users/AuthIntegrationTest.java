package br.com.contratos.users;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserAccountRepository repository;
    private static final String REGISTRATION = """
        {"name":"Ana Silva","email":"ANA@example.com","password":"senha-de-teste-longa"}
        """;

    @BeforeEach void clean() { repository.deleteAll(); }

    @Test
    void registrationLoginSessionAndLogoutUsingRealCsrfTokens() throws Exception {
        var csrfResponse = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        var session = (MockHttpSession) csrfResponse.getRequest().getSession(false);
        var csrfJson = mapper.readTree(csrfResponse.getResponse().getContentAsString());
        String header = csrfJson.get("headerName").asText();
        String token = csrfJson.get("token").asText();
        mvc.perform(post("/api/auth/register").session(session).header(header, token)
                .contentType(MediaType.APPLICATION_JSON).content(REGISTRATION))
            .andExpect(status().isCreated()).andExpect(jsonPath("email").value("ana@example.com"))
            .andExpect(jsonPath("passwordHash").doesNotExist()).andExpect(jsonPath("password").doesNotExist());
        assertThat(repository.findByEmail("ana@example.com").orElseThrow().getPasswordHash()).doesNotContain("senha-de-teste-longa");
        mvc.perform(post("/api/auth/login").session(session).header(header, token)
                .param("username", "ANA@example.com").param("password", "senha-de-teste-longa"))
            .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk()).andExpect(jsonPath("name").value("Ana Silva"));
        var refreshed = mvc.perform(get("/api/auth/csrf").session(session)).andReturn();
        String newToken = mapper.readTree(refreshed.getResponse().getContentAsString()).get("token").asText();
        mvc.perform(post("/api/auth/logout").session(session).header(header, newToken)).andExpect(status().isNoContent());
        assertThat(session.isInvalid()).isTrue();
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAnonymousRequestsMissingCsrfWeakPasswordsAndBadLogin() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(REGISTRATION)).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content(REGISTRATION.replace("senha-de-teste-longa", "curta"))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/login").with(csrf()).param("username", "ana@example.com").param("password", "errada"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsDuplicateEmailIgnoringCase() throws Exception {
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(REGISTRATION)).andExpect(status().isCreated());
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
            .content(REGISTRATION.replace("ANA@", "ana@"))).andExpect(status().isConflict());
        assertThat(repository.count()).isEqualTo(1);
    }
}
