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
public class RolusuId implements Serializable {

    @Column(name = "codr")
    private Integer codr;

    @Column(name = "login", length = 15)
    private String login;
}
