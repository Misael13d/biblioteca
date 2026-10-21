package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "textos")
public class TextosE {

    @Id
    @Column(name = "codt", nullable = false)
    private Integer codt;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "resumen", length = 1000)
    private String resumen;

    @Column(name = "isbn", length = 20)
    private String isbn;

    @Column(name = "edicion")
    private Integer edicion;

    @Column(name = "fechapub")
    private LocalDate fechapub;

    @ManyToOne
    @JoinColumn(name = "coda", nullable = false)
    private AreasE area;

    @ManyToOne
    @JoinColumn(name = "code", nullable = false)
    private EditorialesE editorial;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}