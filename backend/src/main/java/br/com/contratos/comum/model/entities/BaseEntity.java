package br.com.contratos.comum.model.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
public abstract class BaseEntity {

    @JsonIgnore
    @Column(name = "datacriacao")
    private LocalDateTime dataCriacao;

    @JsonIgnore
    @Column(name = "dataatualizacao")
    private LocalDateTime dataAtualizacao;

    @JsonIgnore
    @Transient
    private Usuario createdBy;

    @JsonIgnore
    @Transient
    private Usuario updatedBy;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public abstract Long getId();

    @Override
    public boolean equals(Object o) {
        if (o instanceof BaseEntity en) {
            return this.getId().equals(en.getId());
        }
        return super.equals(o);
    }

    @PrePersist
    public void prePersist() {
        setDataCriacao(LocalDateTime.now());
        setDataAtualizacao(LocalDateTime.now());
    }

    @PreUpdate
    public void preUpdate() {
        setDataAtualizacao(LocalDateTime.now());
    }

}
