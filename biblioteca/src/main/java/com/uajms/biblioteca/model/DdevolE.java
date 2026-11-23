package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
@Table(name = "ddevol")
public class DdevolE {

    @EmbeddedId
    private DdevolId id;

    @ManyToOne
    @MapsId("codd")
    @JoinColumn(name = "codd", nullable = false)
    private MdevolE devolucion;

    @ManyToOne
    @MapsId("codinv")
    @JoinColumn(name = "codinv", nullable = false)
    private EjemplaresE ejemplar;
}