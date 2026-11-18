package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.AutoresCreateDTO;
import com.uajms.biblioteca.dto.request.AutoresUpdateDTO;
import com.uajms.biblioteca.dto.response.AutoresResponseDTO;
import com.uajms.biblioteca.service.AutoresService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/autores")
public class AutoresController {

    @Autowired
    private AutoresService autoresService;

    @GetMapping
    public ResponseEntity<List<AutoresResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("coda").descending());
        return ResponseEntity.ok(autoresService.listar(filtro, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<AutoresResponseDTO> crear(@Valid @RequestBody AutoresCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(autoresService.crear(dto));
    }

    @PutMapping("/{coda}")
    public ResponseEntity<AutoresResponseDTO> modificar(@PathVariable Integer coda, @Valid @RequestBody AutoresUpdateDTO dto) {
        return ResponseEntity.ok(autoresService.modificar(coda, dto));
    }

    @DeleteMapping("/{coda}")
    public ResponseEntity<AutoresResponseDTO> eliminar(@PathVariable Integer coda) {
        return ResponseEntity.ok(autoresService.eliminar(coda));
    }

    @PatchMapping("/{coda}/habilitar")
    public ResponseEntity<AutoresResponseDTO> habilitar(@PathVariable Integer coda) {
        return ResponseEntity.ok(autoresService.habilitar(coda));
    }
}