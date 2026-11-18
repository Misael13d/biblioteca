package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.AreasCreateDTO;
import com.uajms.biblioteca.dto.request.AreasUpdateDTO;
import com.uajms.biblioteca.dto.response.AreasResponseDTO;
import com.uajms.biblioteca.service.AreasService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/areas")
public class AreasController {

    @Autowired
    private AreasService areasService;

    @GetMapping
    public ResponseEntity<List<AreasResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("coda").descending());
        return ResponseEntity.ok(areasService.listar(filtro, estado, pageable));
    }

    @GetMapping("/{coda}")
    public ResponseEntity<AreasResponseDTO> obtener(@PathVariable Integer coda) {
        return ResponseEntity.ok(areasService.obtener(coda));
    }

    @PostMapping
    public ResponseEntity<AreasResponseDTO> crear(@Valid @RequestBody AreasCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(areasService.crear(dto));
    }

    @PutMapping("/{coda}")
    public ResponseEntity<AreasResponseDTO> modificar(@PathVariable Integer coda, @Valid @RequestBody AreasUpdateDTO dto) {
        return ResponseEntity.ok(areasService.modificar(coda, dto));
    }

    @DeleteMapping("/{coda}")
    public ResponseEntity<AreasResponseDTO> eliminar(@PathVariable Integer coda) {
        return ResponseEntity.ok(areasService.eliminar(coda));
    }

    @PatchMapping("/{coda}/habilitar")
    public ResponseEntity<AreasResponseDTO> habilitar(@PathVariable Integer coda) {
        return ResponseEntity.ok(areasService.habilitar(coda));
    }
}