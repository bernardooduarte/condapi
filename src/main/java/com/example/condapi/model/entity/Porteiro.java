package com.example.condapi.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Porteiro extends Funcionario {

    @ManyToOne
    private Condominio condominio;

    @JsonIgnore
    @OneToMany(mappedBy = "porteiro")
    private List<Encomenda> encomendas;
}
