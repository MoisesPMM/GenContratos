package br.com.contratos.comum.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import lombok.Data;
import jakarta.validation.constraints.*;

/**
 * DTO de Cadastro de usuário
 */
@Data
public class CadastroDTO {
    @NotBlank @Size(min = 2, max = 120)
    private String nome;
    @NotBlank @Email @Size(max = 254)
    private String email;
    @Null(message = "CPF não faz parte do cadastro inicial")
    private String cpf;
    @Null(message = "CNPJ não faz parte do cadastro inicial")
    private String cnpj;

    @Schema(type = "string", format = "password", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull @Size(min = 12, max = 72)
    private char[] senha;

    @Schema(type = "string", format = "password", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull @Size(min = 12, max = 72)
    private char[] confirmacaoSenha;

    @Null
    private Long idOrganizacao;

    @Null
    private String telefone;

    @Override
    public String toString() { return "CadastroDTO[redacted]"; }
}


