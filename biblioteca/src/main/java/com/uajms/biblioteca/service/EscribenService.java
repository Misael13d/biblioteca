package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.AutoresResponseDTO;
import com.uajms.biblioteca.model.AutoresE;
import com.uajms.biblioteca.model.EscribenE;
import com.uajms.biblioteca.model.EscribenId;
import com.uajms.biblioteca.model.TextosE;
import com.uajms.biblioteca.repository.AutoresRepo;
import com.uajms.biblioteca.repository.EscribenRepo;
import com.uajms.biblioteca.repository.TextosRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EscribenService {

    @Autowired private EscribenRepo escribenRepo;
    @Autowired private TextosRepo textosRepo;
    @Autowired private AutoresRepo autoresRepo;

    public List<AutoresResponseDTO> listar(Integer codt) {
        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }
        return escribenRepo.findByTexto_Codt(codt).stream()
                .map(e -> construirAutorDTO(e.getAutor()))
                .collect(Collectors.toList());
    }

    public AutoresResponseDTO asignar(Integer codt, Integer coda) {
        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));

        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con codigo: " + coda));

        EscribenId id = new EscribenId(coda, codt);
        if (escribenRepo.existsById(id)) {
            throw new RuntimeException("El autor ya esta asignado a este texto.");
        }

        EscribenE escriben = EscribenE.builder().id(id).autor(autor).texto(texto).build();
        escribenRepo.save(escriben);

        return construirAutorDTO(autor);
    }

    public void quitar(Integer codt, Integer coda) {
        EscribenId id = new EscribenId(coda, codt);
        if (!escribenRepo.existsById(id)) {
            throw new RuntimeException("El autor no esta asignado a este texto.");
        }
        escribenRepo.deleteById(id);
    }

    private AutoresResponseDTO construirAutorDTO(AutoresE autor) {
        return AutoresResponseDTO.builder()
                .coda(autor.getCoda()).nombre(autor.getNombre()).ap(autor.getAp())
                .am(autor.getAm()).genero(autor.getGenero()).estado(autor.getEstado())
                .build();
    }
}