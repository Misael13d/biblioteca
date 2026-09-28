package com.uajms.biblioteca.dto.request;


import jakarta.validation.constraints.NotBlank;
//import com.tuempresa.tuproyecto.entity.RolE;
//import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class RegisterRequestDTO {

    @NotBlank(message = "El login es obligatorio.")
    private String login;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;

    @NotBlank(message = "El nombre es obligatorio.")
    private String nombre;

    private String ap;
    private String am;

    @NotBlank(message = "El género es obligatorio.")
    private String genero;

    private Integer codper;

    @NotBlank(message = "La cédula es obligatoria.")
    private String cedula;
}
