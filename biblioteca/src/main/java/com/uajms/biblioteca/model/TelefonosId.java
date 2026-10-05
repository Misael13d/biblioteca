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
public class TelefonosId implements Serializable {

    @Column(name = "codper")
    private Integer codper;

    @Column(name = "numero", length = 20)
    private String numero;
}