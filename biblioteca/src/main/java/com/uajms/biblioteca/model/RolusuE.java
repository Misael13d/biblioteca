package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "rolusu")
public class RolusuE {

    @EmbeddedId
    private RolusuId id;

    @ManyToOne
    @MapsId("codr")
    @JoinColumn(name = "codr", nullable = false)
    private RolesE rol;

    @ManyToOne
    @MapsId("login")
    @JoinColumn(name = "login", nullable = false)
    private UsuariosE usuario;
}