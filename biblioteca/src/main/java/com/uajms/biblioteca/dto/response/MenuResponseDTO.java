package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Builder
//usado para usuarioscontroller
public class MenuResponseDTO {
    private Integer codm;
    private String nombre;
    private List<ProcesoResponseDTO> procesos;
}
