package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AutoresCreateDTO {

    @NotBlank(message = "El nombre del autor es obligatorio.")
    private String nombre;

    private String ap;

    private String am;

    private String genero;
}