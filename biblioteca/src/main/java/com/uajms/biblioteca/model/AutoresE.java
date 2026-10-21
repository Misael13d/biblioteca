package com.uajms.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "autores")
public class AutoresE {

    @Id
    @Column(name = "coda", nullable = false)
    private Integer coda;

    @Column(name = "nombre", nullable = false, length = 60)
    private String nombre;

    @Column(name = "ap", length = 40)
    private String ap;

    @Column(name = "am", length = 40)
    private String am;

    @Column(name = "genero", length = 1)
    private String genero;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}