package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class AreasResponseDTO {
    private Integer coda;
    private String nombre;
    private Integer estado;
    //private String fecha;
    private Long totalRegistros;
}
