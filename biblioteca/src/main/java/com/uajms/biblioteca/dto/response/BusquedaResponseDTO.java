package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor @Builder
public class BusquedaResponseDTO {
    private Integer codt;
    private String titulo;
    private String autores;
    private String area;
    private String editorial;
    private String fecha;
    private String tipo;
    private String docum;
}