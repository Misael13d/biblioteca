package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.AutoresResponseDTO;
import com.uajms.biblioteca.model.AutoresE;
import com.uajms.biblioteca.model.EscribenE;
import com.uajms.biblioteca.model.EscribenId;
import com.uajms.biblioteca.model.TextosE;
import com.uajms.biblioteca.repository.AutoresRepo;
import com.uajms.biblioteca.repository.EscribenRepo;
import com.uajms.biblioteca.repository.TextosRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/textos/{codt}/autores")
public class EscribenController {

    @Autowired
    private EscribenRepo escribenRepo;

    @Autowired
    private TextosRepo textosRepo;

    @Autowired
    private AutoresRepo autoresRepo;

    // get /textos codt autores lista autores del texto
    @GetMapping
    public ResponseEntity<List<AutoresResponseDTO>> listar(@PathVariable Integer codt) {

        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }

        List<AutoresResponseDTO> respuesta = escribenRepo.findByTexto_Codt(codt).stream()
                .map(e -> construirAutorDTO(e.getAutor()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // post /textos codt autores coda asignar autor al texto
    @PostMapping("/{coda}")
    public ResponseEntity<AutoresResponseDTO> asignar(
            @PathVariable Integer codt,
            @PathVariable Integer coda
    ) {
        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));

        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con codigo: " + coda));

        EscribenId id = new EscribenId(coda, codt);
        if (escribenRepo.existsById(id)) {
            throw new RuntimeException("El autor ya esta asignado a este texto.");
        }

        EscribenE escriben = EscribenE.builder()
                .id(id)
                .autor(autor)
                .texto(texto)
                .build();

        escribenRepo.save(escriben);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirAutorDTO(autor));
    }

    // delete /textos codt autores coda quitar autor del texto
    @DeleteMapping("/{coda}")
    public ResponseEntity<Void> quitar(
            @PathVariable Integer codt,
            @PathVariable Integer coda
    ) {
        EscribenId id = new EscribenId(coda, codt);

        if (!escribenRepo.existsById(id)) {
            throw new RuntimeException("El autor no esta asignado a este texto.");
        }

        escribenRepo.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // construir respuesta de autor
    private AutoresResponseDTO construirAutorDTO(AutoresE autor) {
        return AutoresResponseDTO.builder()
                .coda(autor.getCoda())
                .nombre(autor.getNombre())
                .ap(autor.getAp())
                .am(autor.getAm())
                .genero(autor.getGenero())
                .estado(autor.getEstado())
                .build();
    }
}