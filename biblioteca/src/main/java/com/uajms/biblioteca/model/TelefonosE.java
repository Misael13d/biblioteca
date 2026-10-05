package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "telefonos")
public class TelefonosE {

    @EmbeddedId
    private TelefonosId id;

    @ManyToOne
    @MapsId("codper")
    @JoinColumn(name = "codper", nullable = false)
    private PersonasE persona;
}