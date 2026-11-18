package com.uajms.biblioteca.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MprestamoCreateDTO {

    @NotNull(message = "La fecha es obligatoria.")
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fecha;

    @NotNull(message = "La fecha de inicio es obligatoria.")
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fini;

    @NotNull(message = "La fecha de fin es obligatoria.")
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate ffin;

    @NotNull(message = "El tipo de préstamo es obligatorio.")
    private Integer tipopres;

    @NotNull(message = "El estudiante es obligatorio.")
    private Integer ci; // CI del estudiante

    @NotNull(message = "Debe incluir al menos un ejemplar.")
    private List<Integer> listaCodinv; // Los ejemplares seleccionados
}