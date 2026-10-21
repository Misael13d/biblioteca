package com.uajms.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class TipotexId implements Serializable {

    @Column(name = "codt")
    private Integer codt;

    @Column(name = "codtipo")
    private Integer codtipo;
}