package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.EjemplaresCreateDTO;
import com.uajms.biblioteca.dto.request.EjemplaresUpdateDTO;
import com.uajms.biblioteca.dto.response.EjemplaresResponseDTO;
import com.uajms.biblioteca.service.EjemplaresService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/textos/{codt}/ejemplares")
public class EjemplaresController {

    @Autowired private EjemplaresService ejemplaresService;

    @GetMapping
    public ResponseEntity<List<EjemplaresResponseDTO>> listar(
            @PathVariable Integer codt,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("codinv").ascending());
        return ResponseEntity.ok(ejemplaresService.listar(codt, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<EjemplaresResponseDTO> crear(
            @PathVariable Integer codt,
            @Valid @RequestBody EjemplaresCreateDTO dto,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ejemplaresService.crear(codt, dto, authentication.getName()));
    }

    @PutMapping("/{codinv}")
    public ResponseEntity<EjemplaresResponseDTO> modificar(
            @PathVariable Integer codt, @PathVariable Integer codinv,
            @Valid @RequestBody EjemplaresUpdateDTO dto
    ) {
        return ResponseEntity.ok(ejemplaresService.modificar(codt, codinv, dto));
    }

    @DeleteMapping("/{codinv}")
    public ResponseEntity<EjemplaresResponseDTO> eliminar(
            @PathVariable Integer codt, @PathVariable Integer codinv,
            Authentication authentication
    ) {
        return ResponseEntity.ok(ejemplaresService.eliminar(codt, codinv, authentication.getName()));
    }

    @PatchMapping("/{codinv}/habilitar")
    public ResponseEntity<EjemplaresResponseDTO> habilitar(
            @PathVariable Integer codt, @PathVariable Integer codinv
    ) {
        return ResponseEntity.ok(ejemplaresService.habilitar(codt, codinv));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<EjemplaresResponseDTO>> listarDisponibles() {
        return ResponseEntity.ok(ejemplaresService.listarDisponibles());
    }
}