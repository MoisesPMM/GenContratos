package br.com.contratos.comum.model.services;

import br.com.contratos.comum.exceptions.GenericException;
import br.com.contratos.comum.model.dto.*;
import br.com.contratos.comum.model.entities.*;
import br.com.contratos.comum.model.repositories.SessaoUsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoginService {
    private final AuthenticationManager autenticacao;
    private final UsuarioService usuarios;
    private final TokenService tokens;
    private final SessaoUsuarioRepository sessoes;
    private final SecureRandom aleatorio = new SecureRandom();

    @Transactional
    public ResultadoLogin realizarLogin(LoginDTO dto) {
        try {
            String senha = new String(dto.getSenha());
            if (senha.isBlank() || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new org.springframework.security.authentication.BadCredentialsException("Credenciais inválidas.");
            }
            var autenticado = autenticacao.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(dto.getEmail(), senha));
            return abrirSessao(usuarios.buscarPorEmail(autenticado.getName()));
        } finally { Arrays.fill(dto.getSenha(), '\0'); }
    }

    @Transactional
    public ResultadoLogin registrar(CadastroDTO dto) { return abrirSessao(usuarios.registrar(dto)); }

    private ResultadoLogin abrirSessao(Usuario usuario) {
        SessaoUsuario sessao = new SessaoUsuario();
        sessao.setUsuario(usuario);
        sessao.setExpiraEm(Instant.now().plus(Duration.ofDays(7)));
        String renovacao = novoToken();
        sessao.setHashRenovacao(hash(renovacao));
        sessoes.saveAndFlush(sessao);
        return resultado(sessao, renovacao);
    }

    @Transactional
    public ResultadoLogin atualizarToken(String renovacao) {
        SessaoUsuario sessao = sessoes.buscarParaRenovar(hashValido(renovacao)).orElseThrow(this::invalida);
        if (sessao.isRevogada() || !sessao.getExpiraEm().isAfter(Instant.now())) throw invalida();
        String novo = novoToken();
        sessao.setHashRenovacao(hash(novo));
        return resultado(sessao, novo);
    }

    @Transactional
    public void sair(String renovacao) {
        if (renovacao == null || !renovacao.matches("[A-Za-z0-9_-]{43}")) return;
        sessoes.buscarParaRenovar(hash(renovacao)).ifPresent(sessao -> sessao.setRevogada(true));
    }

    @Transactional(readOnly = true)
    public boolean sessaoAtiva(Long sessao, Long usuario) {
        return sessoes.existsByIdAndUsuarioIdUsuarioAndRevogadaFalseAndExpiraEmAfter(sessao, usuario, Instant.now());
    }

    private ResultadoLogin resultado(SessaoUsuario sessao, String renovacao) {
        Instant expiracao = Instant.now().plus(Duration.ofMinutes(15));
        if (expiracao.isAfter(sessao.getExpiraEm())) expiracao = sessao.getExpiraEm();
        JwtDTO dto = new JwtDTO();
        dto.setToken(tokens.emitir(sessao.getUsuario().getId(), sessao.getId(), expiracao));
        dto.setExpiration(LocalDateTime.ofInstant(expiracao, ZoneOffset.UTC));
        dto.setUsuario(UsuarioDTO.from(sessao.getUsuario()));
        return new ResultadoLogin(dto, renovacao, sessao.getExpiraEm());
    }

    private String novoToken() {
        byte[] bytes = new byte[32]; aleatorio.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashValido(String token) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) throw invalida();
        return hash(token);
    }

    private String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 indisponível", e); }
    }

    private GenericException invalida() { return new GenericException("Sessão inválida ou expirada.", HttpStatus.UNAUTHORIZED); }

    public record ResultadoLogin(JwtDTO jwt, String renovacao, Instant expiraEm) {
        @Override public String toString() { return "ResultadoLogin[redacted]"; }
    }
}
