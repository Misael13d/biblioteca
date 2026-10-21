package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "tipotex")
public class TipotexE {

    @EmbeddedId
    private TipotexId id;

    @ManyToOne
    @MapsId("codt")
    @JoinColumn(name = "codt", nullable = false)
    private TextosE texto;

    @ManyToOne
    @MapsId("codtipo")
    @JoinColumn(name = "codtipo", nullable = false)
    private TiposE tipo;

    @Column(name = "docum", length = 200)
    private String docum;
}