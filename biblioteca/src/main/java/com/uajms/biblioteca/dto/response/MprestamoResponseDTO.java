package com.uajms.biblioteca.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class MprestamoResponseDTO {

    private Integer codp;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fecha;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fini;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate ffin;

    private Integer tipopres;
    private Integer estado;
    private Integer ci;
    private String estudianteNombre;
    private String login;
    private List<DetallePrestamoDTO> detalles;
    private Long totalRegistros;

    // Clase interna para el detalle de los ejemplares
    @Getter
    @Setter
    @AllArgsConstructor
    @Builder
    public static class DetallePrestamoDTO {
        private Integer codinv;
        private String tituloEjemplar;
        private Integer estado;
    }
}