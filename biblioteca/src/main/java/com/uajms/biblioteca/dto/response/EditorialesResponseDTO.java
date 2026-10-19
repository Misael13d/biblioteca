package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class EditorialesResponseDTO {
    private Integer code;
    private String nombre;
    private Integer estado;
    private Long totalRegistros;
}
