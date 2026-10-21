package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "ejemplares")
public class EjemplaresE {

    @Id
    @Column(name = "codinv", nullable = false)
    private Integer codinv;

    @Column(name = "disponible", nullable = false)
    private Integer disponible;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne
    @JoinColumn(name = "codt", nullable = false)
    private TextosE texto;

    @ManyToOne
    @JoinColumn(name = "per_resp", nullable = false)
    private UsuariosE responsable;

    @ManyToOne
    @JoinColumn(name = "per_anula")
    private UsuariosE anuladoPor;
}