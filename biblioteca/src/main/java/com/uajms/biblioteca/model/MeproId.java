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
public class MeproId implements Serializable {

    @Column(name = "codm")
    private Integer codm;

    @Column(name = "codp")
    private Integer codp;
}