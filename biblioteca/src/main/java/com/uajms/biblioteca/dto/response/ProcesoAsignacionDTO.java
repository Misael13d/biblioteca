package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor @Builder
public class ProcesoAsignacionDTO {
    private Integer codp;
    private String nombre;
    private boolean asignado;
}