package com.uajms.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @EqualsAndHashCode
public class DdevolId implements Serializable {

    @Column(name = "codd")
    private Integer codd;

    @Column(name = "codinv")
    private Integer codinv;
}