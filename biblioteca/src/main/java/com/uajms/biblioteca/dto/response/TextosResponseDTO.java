package com.uajms.biblioteca.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class TextosResponseDTO {
    private Integer codt;
    private String titulo;
    private String resumen;
    private String isbn;
    private Integer edicion;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fechapub;

    private Integer coda;
    private String areaNombre;
    private Integer code;
    private String editorialNombre;
    private Integer estado;
    private String tipos;
    private Long totalRegistros;
}