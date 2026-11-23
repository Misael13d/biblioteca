package com.uajms.biblioteca.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter @Setter @AllArgsConstructor @Builder
public class MdevolResponseDTO {
    private Integer codd;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fecha;

    private Integer estado;
    private String login;
    private Integer codp;
    private String estudianteNombre;
    private List<DetalleDevolucionDTO> detalles;
    private Long totalRegistros;

    @Getter @Setter @AllArgsConstructor @Builder
    public static class DetalleDevolucionDTO {
        private Integer codinv;
        private String tituloEjemplar;
    }
}