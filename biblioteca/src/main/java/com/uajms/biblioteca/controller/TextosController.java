package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.TextosCreateDTO;
import com.uajms.biblioteca.dto.request.TextosUpdateDTO;
import com.uajms.biblioteca.dto.response.TextosResponseDTO;
import com.uajms.biblioteca.service.TextosService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/textos")
public class TextosController {

    @Autowired private TextosService textosService;

    @GetMapping
    public ResponseEntity<List<TextosResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("codt").descending());
        return ResponseEntity.ok(textosService.listar(filtro, coda, code, codtipo, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<TextosResponseDTO> crear(@Valid @RequestBody TextosCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(textosService.crear(dto));
    }

    @PutMapping("/{codt}")
    public ResponseEntity<TextosResponseDTO> modificar(@PathVariable Integer codt, @Valid @RequestBody TextosUpdateDTO dto) {
        return ResponseEntity.ok(textosService.modificar(codt, dto));
    }

    @DeleteMapping("/{codt}")
    public ResponseEntity<TextosResponseDTO> eliminar(@PathVariable Integer codt) {
        return ResponseEntity.ok(textosService.eliminar(codt));
    }

    @PatchMapping("/{codt}/habilitar")
    public ResponseEntity<TextosResponseDTO> habilitar(@PathVariable Integer codt) {
        return ResponseEntity.ok(textosService.habilitar(codt));
    }
}