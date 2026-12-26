package br.com.contratos.comum.model.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "sessoes_usuario", uniqueConstraints = @UniqueConstraint(columnNames = "hash_renovacao"))
@Getter
@Setter
public class SessaoUsuario extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
    @Column(name = "hash_renovacao")
    private String hashRenovacao;
    @Column(name = "expira_em")
    private Instant expiraEm;
    @Column(name = "revogada")
    private boolean revogada;
}
