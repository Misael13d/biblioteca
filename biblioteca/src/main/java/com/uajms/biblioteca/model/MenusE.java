package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "menus")
public class MenusE {

    @Id
    @Column(name = "codm", nullable = false)
    private Integer codm;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false)
    private Integer estado;
}
