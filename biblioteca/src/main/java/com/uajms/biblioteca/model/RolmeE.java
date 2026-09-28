package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "rolme")
public class RolmeE {

    @EmbeddedId
    private RolmeId id;

    @ManyToOne
    @MapsId("codr")
    @JoinColumn(name = "codr", nullable = false)
    private RolesE rol;

    @ManyToOne
    @MapsId("codm")
    @JoinColumn(name = "codm", nullable = false)
    private MenusE menu;
}