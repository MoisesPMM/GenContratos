package br.com.contratos.comum.controllers;
import br.com.contratos.comum.model.dto.*;
import br.com.contratos.comum.model.services.LoginService;
import br.com.contratos.comum.model.services.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.time.Instant;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Login e renovação da sessão")
public class AuthController {
    private final LoginService loginService;
    private final UsuarioService usuarioService;
    @Value("${contratos.auth.cookie-secure:true}")
    private boolean cookieSeguro;

    @GetMapping("/csrf")
    public ApiResponse<CsrfDTO> csrf(CsrfToken token) {
        return ApiResponse.of(new CsrfDTO(token.getHeaderName(), token.getToken()));
    }

    @PostMapping("/login")
    public ApiResponse<JwtDTO> realizarLogin(@Valid @RequestBody LoginDTO dto, HttpServletRequest req, HttpServletResponse res) {
        var resultado = loginService.realizarLogin(dto);
        substituirCookie(resultado, req, res);
        return ApiResponse.of(resultado.jwt());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<JwtDTO> registrar(@Valid @RequestBody CadastroDTO dto, HttpServletRequest req, HttpServletResponse res) {
        var resultado = loginService.registrar(dto);
        substituirCookie(resultado, req, res);
        return ApiResponse.of(resultado.jwt());
    }

    @PutMapping
    public ApiResponse<JwtDTO> atualizarToken(@CookieValue(name = "renovacao", required = false) String token,
            HttpServletRequest req, HttpServletResponse res) {
        var resultado = loginService.atualizarToken(token);
        definirCookie(resultado.renovacao(), Duration.between(Instant.now(), resultado.expiraEm()), req, res);
        return ApiResponse.of(resultado.jwt());
    }

    @PostMapping("/logout")
    public ApiResponse<Void> sair(@CookieValue(name = "renovacao", required = false) String token,
            HttpServletRequest req, HttpServletResponse res) {
        loginService.sair(token);
        definirCookie("", Duration.ZERO, req, res);
        return ApiResponse.of();
    }

    @GetMapping("/me")
    public ApiResponse<UsuarioDTO> usuarioAtual(Authentication auth) {
        return ApiResponse.of(UsuarioDTO.from(usuarioService.buscarPorId((Long) auth.getPrincipal())));
    }

    private void substituirCookie(LoginService.ResultadoLogin resultado, HttpServletRequest req, HttpServletResponse res) {
        if (req.getCookies() != null)
            for (Cookie cookie : req.getCookies()) if (cookie.getName().equals("renovacao")) loginService.sair(cookie.getValue());
        definirCookie(resultado.renovacao(), Duration.between(Instant.now(), resultado.expiraEm()), req, res);
    }

    private void definirCookie(String valor, Duration validade, HttpServletRequest req, HttpServletResponse res) {
        res.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from("renovacao", valor).httpOnly(true)
            .secure(cookieSeguro).sameSite("Lax").path(req.getContextPath() + "/auth").maxAge(validade).build().toString());
    }

    public record CsrfDTO(String headerName, String token) {
        @Override public String toString() { return "CsrfDTO[redacted]"; }
    }
}
