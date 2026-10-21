package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RolesCreateDTO {

    @NotBlank(message = "El nombre del rol es obligatorio.")
    private String nombre;
}