package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
@Table(name = "mprestamo")
public class MprestamoE {

    @Id
    @Column(name = "codp", nullable = false)
    private Integer codp;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "fini", nullable = false)
    private LocalDate fini;

    @Column(name = "ffin", nullable = false)
    private LocalDate ffin;

    @Column(name = "tipopres", nullable = false)
    private Integer tipopres; // 1 = Sala, 2 = Domicilio

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne
    @JoinColumn(name = "ci", nullable = false)
    private DatosE datos; // El estudiante

    @ManyToOne
    @JoinColumn(name = "login", nullable = false)
    private UsuariosE usuario; // El bibliotecario que presta
}