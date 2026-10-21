package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EjemplaresUpdateDTO {

    @NotNull(message = "El nuevo numero de inventario es obligatorio.")
    private Integer codinvNuevo;
}