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
public class EscribenId implements Serializable {

    @Column(name = "coda")
    private Integer coda;

    @Column(name = "codt")
    private Integer codt;
}