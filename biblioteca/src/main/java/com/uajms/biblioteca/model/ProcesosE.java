package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "procesos")
public class ProcesosE {

    @Id
    @Column(name = "codp", nullable = false)
    private Integer codp;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String enlace;

    @Column(nullable = false)
    private Integer estado;
}
