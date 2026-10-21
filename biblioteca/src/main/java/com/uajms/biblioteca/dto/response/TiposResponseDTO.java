package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class TiposResponseDTO {
    private Integer codtipo;
    private String nombre;
    private Integer estado;
    private Integer sw;
    private Long totalRegistros;
}
