package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.TiposCreateDTO;
import com.uajms.biblioteca.dto.request.TiposUpdateDTO;
import com.uajms.biblioteca.dto.response.TiposResponseDTO;
import com.uajms.biblioteca.service.TiposService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tipos")
public class TiposController {

    @Autowired
    private TiposService tiposService;

    @GetMapping
    public ResponseEntity<List<TiposResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("codtipo").descending());
        return ResponseEntity.ok(tiposService.listar(filtro, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<TiposResponseDTO> crear(@Valid @RequestBody TiposCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tiposService.crear(dto));
    }

    @PutMapping("/{codtipo}")
    public ResponseEntity<TiposResponseDTO> modificar(@PathVariable Integer codtipo, @Valid @RequestBody TiposUpdateDTO dto) {
        return ResponseEntity.ok(tiposService.modificar(codtipo, dto));
    }

    @DeleteMapping("/{codtipo}")
    public ResponseEntity<TiposResponseDTO> eliminar(@PathVariable Integer codtipo) {
        return ResponseEntity.ok(tiposService.eliminar(codtipo));
    }

    @PatchMapping("/{codtipo}/habilitar")
    public ResponseEntity<TiposResponseDTO> habilitar(@PathVariable Integer codtipo) {
        return ResponseEntity.ok(tiposService.habilitar(codtipo));
    }
}