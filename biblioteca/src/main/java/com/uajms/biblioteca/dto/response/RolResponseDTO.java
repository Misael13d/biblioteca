package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class RolResponseDTO {
    private Integer codr;
    private String nombre;
}
