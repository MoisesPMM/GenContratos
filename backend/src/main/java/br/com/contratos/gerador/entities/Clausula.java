package br.com.contratos.gerador.entities;

import br.com.contratos.comum.model.entities.BaseEntity;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class Clausula extends BaseEntity {
    private Long idClausula;

    @Override
    public Long getId() { return idClausula; }


}
