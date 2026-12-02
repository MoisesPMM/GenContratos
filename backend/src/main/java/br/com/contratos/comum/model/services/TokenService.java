package br.com.contratos.comum.model.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
public class TokenService {
    private final Algorithm algoritmo;
    private final JWTVerifier verificador;
    private final String emissor;

    public TokenService(@Value("${contratos.jwt.secret}") String segredo,
                        @Value("${contratos.jwt.issuer:gencontratos}") String emissor) {
        if (segredo.getBytes(StandardCharsets.UTF_8).length < 32)
            throw new IllegalArgumentException("JWT_SECRET deve ter pelo menos 32 bytes aleatórios.");
        this.emissor = emissor;
        algoritmo = Algorithm.HMAC256(segredo);
        verificador = JWT.require(algoritmo).withIssuer(emissor).withAudience("gencontratos-web")
            .withClaimPresence("exp").withClaimPresence("sub").withClaimPresence("sid").build();
    }

    public String emitir(Long usuario, Long sessao, Instant expiracao) {
        return JWT.create().withIssuer(emissor).withAudience("gencontratos-web")
            .withSubject(usuario.toString()).withClaim("sid", sessao)
            .withIssuedAt(Instant.now()).withExpiresAt(expiracao).sign(algoritmo);
    }

    public DecodedJWT verificar(String token) { return verificador.verify(token); }
}
