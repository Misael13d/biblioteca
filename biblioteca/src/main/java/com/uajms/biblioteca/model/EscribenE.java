package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "escriben")
public class EscribenE {

    @EmbeddedId
    private EscribenId id;

    @ManyToOne
    @MapsId("coda")
    @JoinColumn(name = "coda", nullable = false)
    private AutoresE autor;

    @ManyToOne
    @MapsId("codt")
    @JoinColumn(name = "codt", nullable = false)
    private TextosE texto;
}