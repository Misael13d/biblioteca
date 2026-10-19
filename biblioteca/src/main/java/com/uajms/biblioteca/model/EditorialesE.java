package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "editoriales")
public class EditorialesE {

    @Id
    @Column (name = "code", nullable = false)
    private Integer code;

    @Column (name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column (name = "estado", nullable = false)
    private Integer estado;
}
