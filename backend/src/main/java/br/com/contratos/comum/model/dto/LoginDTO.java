package br.com.contratos.comum.model.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class LoginDTO {
    @NotBlank @Email @Size(max = 254)
    private String email;
    @NotNull @Size(min = 1, max = 72)
    private char[] senha;

    @Override
    public String toString() { return "LoginDTO[redacted]"; }
}
