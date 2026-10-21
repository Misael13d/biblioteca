package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
//usado para menus controller
public class MenusResponseDTO {
    private Integer codm;
    private String nombre;
    private Integer estado;
    private Long totalRegistros;
}