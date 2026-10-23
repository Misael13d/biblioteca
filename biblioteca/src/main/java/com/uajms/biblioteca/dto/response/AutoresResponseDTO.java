package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class AutoresResponseDTO {
    private Integer coda;
    private String nombre;
    private String ap;
    private String am;
    private String genero;
    private Integer estado;
    private Long totalRegistros;
}