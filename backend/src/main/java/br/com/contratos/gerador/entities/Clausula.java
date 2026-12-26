package br.com.contratos.gerador.entities;

import br.com.contratos.comum.model.entities.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "clausulas")
@Getter
@Setter
@RequiredArgsConstructor
public class Clausula extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_clausula")
    private Long idClausula;

    @Column(name = "titulo")
    private String titulo;
    @Column(name = "conteudo")
    private String conteudo;
    @Column(name = "ordem")
    private Integer ordem;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo")
    private TipoClausula tipo;

    @Override
    public Long getId() { return idClausula; }

    public enum TipoClausula {
        OBJETO,
        PAGAMENTO,
        VIGENCIA,
        OBRIGACOES,
        GARANTIAS,
        CONFIDENCIALIDADE,
        PENALIDADES,
        RESCISAO,
        FORO,
        OUTROS
    }
}
