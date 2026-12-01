package br.com.contratos.comum.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import lombok.Data;

/**
 * DTO de Cadastro de usuário
 */
@Data
public class CadastroDTO {
    private String nome;
    private String email;
    private String cpf;
    private String cnpj;

    @Schema(type = "string", format = "password", requiredMode = Schema.RequiredMode.REQUIRED)
    private char[] senha;

    @Schema(type = "string", format = "password", requiredMode = Schema.RequiredMode.REQUIRED)
    private char[] confirmacaoSenha;

    private Long idOrganizacao;

    private String telefone;
}


