package br.com.contratos.comum.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UsuarioDTO {

    private Long idUsuario;
    private String nome;
    private String email;
    private String login;

    private String cpfMascarado;
    private LocalDate dataNascimento;

    private Long idNacionalidade;
    private Long idDomicilio;
    private Long idOrganizacao;
}
