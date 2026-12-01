package br.com.contratos.comum.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO de Token JWT com informações do usuário
 */
@Data
public class JwtDTO {
    private String token;
    private LocalDateTime expiration;
    private UsuarioDTO usuario;

    @Override
    public String toString() {
        return usuario.getLogin() + " - " + usuario.getNome();
    }
}
