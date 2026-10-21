package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EjemplaresCreateDTO {

    @NotNull(message = "El numero de inventario es obligatorio.")
    private Integer codinv;
}