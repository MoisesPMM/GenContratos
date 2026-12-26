package br.com.contratos.gerador.entities;

import br.com.contratos.comum.model.entities.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "contratos")
@Getter
@Setter
@RequiredArgsConstructor
public class Contrato extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contrato")
    private Long idContrato;

    @Override
    public Long getId() { return idContrato; }

    @Column(name = "titulo")
    private String titulo;

    @Column(name = "descricao")
    private String descricao;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "id_contrato")
    @OrderBy("ordem ASC")
    private List<Clausula> clausulas;

    @ElementCollection
    @CollectionTable(name = "contrato_partes", joinColumns = @JoinColumn(name = "id_contrato"))
    @OrderColumn(name = "ordem")
    @Column(name = "partes")
    private List<String> partes;

    @Column(name = "encerramento")
    private String encerramento;

    @Column(name = "pagamento")
    private String pagamento;

    @ElementCollection
    @CollectionTable(name = "contrato_assinaturas", joinColumns = @JoinColumn(name = "id_contrato"))
    @OrderColumn(name = "ordem")
    @Column(name = "assinaturas")
    private List<String> assinaturas;
}
