package com.uajms.biblioteca.model;
import jakarta.persistence.*;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "datos")
public class DatosE {

    @Id
    @Column(name = "ci", nullable = false)
    private Integer ci;

    @OneToOne
    @JoinColumn(name = "codper", nullable = false)
    private PersonasE persona;
}