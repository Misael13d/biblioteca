package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TiposUpdateDTO {
    @NotBlank(message = "El nombre del área es obligatorio.")
    private String nombre;

    private Integer sw;
}
