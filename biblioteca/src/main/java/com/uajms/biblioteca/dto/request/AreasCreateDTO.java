package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AreasCreateDTO {

    @NotBlank(message = "El nombre del área es obligatorio.")
    private String nombre;
}
