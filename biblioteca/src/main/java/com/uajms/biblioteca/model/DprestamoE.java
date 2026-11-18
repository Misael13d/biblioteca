package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
@Table(name = "dprestamo")
public class DprestamoE {

    @EmbeddedId
    private DprestamoId id;

    @ManyToOne
    @MapsId("codp")
    @JoinColumn(name = "codp", nullable = false)
    private MprestamoE prestamo;

    @ManyToOne
    @MapsId("codinv")
    @JoinColumn(name = "codinv", nullable = false)
    private EjemplaresE ejemplar;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}