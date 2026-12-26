package br.com.contratos.comum.model.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "user_accounts", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Getter
@Setter
public class Usuario extends BaseEntity {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "nome")
    private String nome;

    @Column(name = "email")
    private String email;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(name = "password")
    private String senha;

    @Column(name = "criadoem")
    private Instant criadoEm;

    @PrePersist
    public void preencherCriacao() { criadoEm = Instant.now(); }

    @Override
    public Long getId() {
        return idUsuario;
    }
}

