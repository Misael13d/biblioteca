package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EditorialesCreateDTO {
    @NotBlank(message = "El nombre de la editorial es obligatorio.")
    private String nombre;
}
