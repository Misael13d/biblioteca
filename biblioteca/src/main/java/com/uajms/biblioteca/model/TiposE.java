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
@Table(name = "tipos")
public class TiposE {

    @Id
    @Column( name = "codtipo", nullable = false)
    private Integer codtipo;

    @Column (name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column (name= "estado", nullable = false)
    private Integer estado;

    @Column (name = "sw", nullable = false)
    private Integer sw;
}
