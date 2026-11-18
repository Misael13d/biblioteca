package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.EditorialesCreateDTO;
import com.uajms.biblioteca.dto.request.EditorialesUpdateDTO;
import com.uajms.biblioteca.dto.response.EditorialesResponseDTO;
import com.uajms.biblioteca.service.EditorialesService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/editoriales")
public class EditorialesController {

    @Autowired
    private EditorialesService editorialesService;

    @GetMapping
    public ResponseEntity<List<EditorialesResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("code").descending());
        return ResponseEntity.ok(editorialesService.listar(filtro, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<EditorialesResponseDTO> crear(@Valid @RequestBody EditorialesCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(editorialesService.crear(dto));
    }

    @GetMapping("/{code}")
    public ResponseEntity<EditorialesResponseDTO> obtener(@PathVariable Integer code) {

        return ResponseEntity.ok(editorialesService.listar(null, 1, PageRequest.of(0, 1)).stream()
                .filter(e -> e.getCode().equals(code)).findFirst()
                .orElseThrow(() -> new RuntimeException("No encontrada")));
    }

    @PutMapping("/{code}")
    public ResponseEntity<EditorialesResponseDTO> modificar(@PathVariable Integer code, @Valid @RequestBody EditorialesUpdateDTO dto) {
        return ResponseEntity.ok(editorialesService.modificar(code, dto));
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<EditorialesResponseDTO> eliminar(@PathVariable Integer code) {
        return ResponseEntity.ok(editorialesService.eliminar(code));
    }

    @PatchMapping("/{code}/habilitar")
    public ResponseEntity<EditorialesResponseDTO> habilitar(@PathVariable Integer code) {
        return ResponseEntity.ok(editorialesService.habilitar(code));
    }
}