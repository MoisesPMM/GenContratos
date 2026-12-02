package br.com.contratos.comum.model.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "sessoes_usuario")
@Getter
@Setter
public class SessaoUsuario extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
    @Column(nullable = false, unique = true, length = 64)
    private String hashRenovacao;
    @Column(nullable = false)
    private Instant expiraEm;
    @Column(nullable = false)
    private boolean revogada;
}
