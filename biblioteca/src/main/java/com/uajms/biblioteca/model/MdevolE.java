package com.uajms.biblioteca.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
@Table(name = "mdevol")
public class MdevolE {

    @Id
    @Column(name = "codd", nullable = false)
    private Integer codd;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne
    @JoinColumn(name = "login", nullable = false)
    private UsuariosE usuario;

    @ManyToOne
    @JoinColumn(name = "codp", nullable = false)
    private MprestamoE prestamo;
}