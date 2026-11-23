package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor @Builder
public class MenuAsignacionDTO {
    private Integer codm;
    private String nombre;
    private boolean asignado;
}