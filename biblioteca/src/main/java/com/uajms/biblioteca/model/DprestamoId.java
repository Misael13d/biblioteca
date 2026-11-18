package com.uajms.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @EqualsAndHashCode
public class DprestamoId implements Serializable {

    @Column(name = "codp")
    private Integer codp;

    @Column(name = "codinv")
    private Integer codinv;
}