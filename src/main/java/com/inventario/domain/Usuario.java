package com.inventario.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @ManyToOne
    @JoinColumn(name = "id_rol")
    private Rol rol;

    private String username;
    private String password;
    private String nombre;
    private String correo;
    private boolean activo;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;
}
