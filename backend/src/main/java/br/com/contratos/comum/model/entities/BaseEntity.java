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
        if (this == o) return true;
        if (!(o instanceof BaseEntity en)) return false;
        return classe(this).equals(classe(en)) && getId() != null && getId().equals(en.getId());
    }

    @Override
    public int hashCode() { return classe(this).hashCode(); }

    private static Class<?> classe(BaseEntity entity) {
        return entity instanceof org.hibernate.proxy.HibernateProxy proxy
            ? proxy.getHibernateLazyInitializer().getPersistentClass() : entity.getClass();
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
