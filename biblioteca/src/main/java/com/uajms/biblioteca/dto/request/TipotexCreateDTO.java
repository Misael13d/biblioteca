package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TipotexCreateDTO {

    @NotNull(message = "El tipo es obligatorio.")
    private Integer codtipo;
}