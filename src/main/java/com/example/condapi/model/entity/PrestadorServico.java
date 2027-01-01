package com.example.condapi.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.util.List;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrestadorServico extends Funcionario {

    @ManyToOne
    private Unidade unidade;
    @ManyToOne
    private Condominio condominio;

    @JsonIgnore
    @OneToMany(mappedBy = "prestadorServico")
    private List<Reserva> reservas;

    @JsonIgnore
    @OneToMany(mappedBy = "prestadorServico")
    private List<Obra> obras;
}
