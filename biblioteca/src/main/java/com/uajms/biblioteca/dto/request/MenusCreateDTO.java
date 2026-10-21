package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MenusCreateDTO {

    @NotBlank(message = "El nombre del menu es obligatorio.")
    private String nombre;
}