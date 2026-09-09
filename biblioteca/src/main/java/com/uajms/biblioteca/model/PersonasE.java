package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "personas")
public class PersonasE {

    @Id
    @Column(name = "codper", nullable = false)
    private Integer codper;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "ap")
    private String ap;

    @Column(name = "am")
    private String am;

    @Column(nullable = false)
    private String genero;

    @Column(nullable = false)
    private Integer estado;

    @Column(name = "tipoper", nullable = false)
    private String tipoper;

    @Column(length = 40)
    private String foto;

    @OneToOne(mappedBy = "persona")
    private UsuariosE usuario;
}