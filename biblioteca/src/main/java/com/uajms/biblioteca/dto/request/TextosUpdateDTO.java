package com.uajms.biblioteca.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TextosUpdateDTO {

    @NotBlank(message = "El titulo es obligatorio.")
    private String titulo;

    private String resumen;

    private String isbn;

    private Integer edicion;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fechapub;

    @NotNull(message = "El area es obligatoria.")
    private Integer coda;

    @NotNull(message = "La editorial es obligatoria.")
    private Integer code;
}