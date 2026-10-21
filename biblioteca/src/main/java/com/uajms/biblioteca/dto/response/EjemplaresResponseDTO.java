package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class EjemplaresResponseDTO {
    private Integer codinv;
    private Integer disponible;
    private Integer estado;
    private Integer codt;
    private String tituloTexto;
    private String perResp;
    private String perAnula;
    private Long totalRegistros;
}