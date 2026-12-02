package br.com.contratos.comum.config;
import br.com.contratos.comum.model.dto.ApiResponse;
import br.com.contratos.comum.model.services.LoginService;
import br.com.contratos.comum.model.services.TokenService;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class FiltroJwt extends OncePerRequestFilter {
    private final TokenService tokens;
    private final LoginService login;
    private final ObjectMapper mapper;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null) {
            try {
                if (!header.startsWith("Bearer ") || header.length() > 4096) throw new IllegalArgumentException();
                var jwt = tokens.verificar(header.substring(7));
                Long usuario = Long.valueOf(jwt.getSubject());
                Long sessao = jwt.getClaim("sid").asLong();
                if (sessao == null || !login.sessaoAtiva(sessao, usuario)) throw new IllegalArgumentException();
                var auth = UsernamePasswordAuthenticationToken.authenticated(usuario, null, List.of(new SimpleGrantedAuthority("ROLE_USUARIO")));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JWTVerificationException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");
                mapper.writeValue(response.getOutputStream(), ApiResponse.error("Sessão inválida ou expirada.", HttpStatus.UNAUTHORIZED));
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
