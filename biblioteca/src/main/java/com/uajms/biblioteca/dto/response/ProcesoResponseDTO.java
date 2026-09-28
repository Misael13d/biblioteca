package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class ProcesoResponseDTO {
    private Integer codp;
    private String nombre;
    private String enlace;
}
