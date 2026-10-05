package com.uajms.biblioteca.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PersonalCreateDTO {

    @NotBlank(message = "La cédula es obligatoria.")
    private String cedula;

    @NotBlank(message = "El nombre es obligatorio.")
    private String nombre;

    private String ap;
    private String am;

    @NotBlank(message = "El género es obligatorio.")
    private String genero;

    @NotBlank(message = "El tipo de personal es obligatorio.")
    private String tipoper;

    private String foto;

    // Lista de teléfonos
    private List<String> telefonos;
}
