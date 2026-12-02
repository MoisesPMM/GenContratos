package br.com.contratos.comum.model.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "user_accounts")
@Getter
@Setter
public class Usuario extends BaseEntity {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "password", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String senha;

    @Column(name = "criadoem", nullable = false)
    private Instant criadoEm;

    @PrePersist
    public void preencherCriacao() { criadoEm = Instant.now(); }

    @Override
    public Long getId() {
        return idUsuario;
    }
}

