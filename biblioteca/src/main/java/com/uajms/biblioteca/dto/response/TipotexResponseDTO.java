package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class TipotexResponseDTO {
    private Integer codt;
    private Integer codtipo;
    private String tipoNombre;
    private Integer sw;
    private String docum;
}