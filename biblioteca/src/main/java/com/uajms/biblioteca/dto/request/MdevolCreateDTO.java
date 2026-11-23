package com.uajms.biblioteca.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;

@Getter @Setter
public class MdevolCreateDTO {

    @NotNull
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate fecha;

    @NotNull
    private Integer codp; // Código del préstamo

    @NotNull
    private List<Integer> listaCodinv; // Ejemplares que se devuelven
}