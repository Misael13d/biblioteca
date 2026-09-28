package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "mepro")
public class MeproE {

    @EmbeddedId
    private MeproId id;

    @ManyToOne
    @MapsId("codm")
    @JoinColumn(name = "codm", nullable = false)
    private MenusE menu;

    @ManyToOne
    @MapsId("codp")
    @JoinColumn(name = "codp", nullable = false)
    private ProcesosE proceso;
}