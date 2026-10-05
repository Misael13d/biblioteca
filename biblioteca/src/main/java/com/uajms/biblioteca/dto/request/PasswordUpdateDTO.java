package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordUpdateDTO {

    @NotBlank(message = "La nueva contraseña es obligatoria.")
    private String password;

    @NotBlank(message = "Repetir contraseña es obligatorio.")
    private String repetirPassword;
}