package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "roles")
public class RolesE {

    @Id
    @Column(name = "codr", nullable = false)
    private Integer codr;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false)
    private Integer estado;
}
