package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class AuthResponseDTO {
    private String fecha;
    private String cedula;
    private String user;
    private String token;
    private String username;
    private String foto;
    //private String var;
    private Integer codper;
}