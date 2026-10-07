package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@Builder
public class PersonalResponseDTO {
    private Integer codper;
    private String nombre;
    private String ap;
    private String am;
    private String genero;
    private Integer estado;
    private String tipoper;
    private String foto;
    private String cedula;
    private List<String> telefonos;
    private boolean tieneAcceso;
    private String login;
    private Long totalRegistros;
}