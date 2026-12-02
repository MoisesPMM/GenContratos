package br.com.contratos.gerador.entities;


import br.com.contratos.comum.model.entities.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class Contrato extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idContrato;

    @Override
    public Long getId() { return idContrato; }

    @Column(nullable = false, name = "titulo")
    private String Titulo;

    @Column(name = "descricao")
    private String descricao;

    @Column(nullable = false, name = "clausulas")
    private List<Clausula> clasulas;


}
