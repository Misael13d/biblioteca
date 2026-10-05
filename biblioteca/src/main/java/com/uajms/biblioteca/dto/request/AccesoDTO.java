package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccesoDTO {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    private String login;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    @NotBlank(message = "Repetir contraseña es obligatorio")
    private String repetirPassword;
}
