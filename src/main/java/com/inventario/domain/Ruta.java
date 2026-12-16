package com.inventario.domain;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "ruta")
public class Ruta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ruta")
    private Integer idRuta;

    private String patron;

    @ManyToOne
    @JoinColumn(name = "id_rol")
    private Rol rol;
}