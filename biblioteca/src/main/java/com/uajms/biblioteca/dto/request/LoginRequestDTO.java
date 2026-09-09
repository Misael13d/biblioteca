package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDTO {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    private String login;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;
}
