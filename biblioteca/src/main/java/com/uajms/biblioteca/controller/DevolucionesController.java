package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.MdevolCreateDTO;
import com.uajms.biblioteca.dto.response.MdevolResponseDTO;
import com.uajms.biblioteca.service.DevolucionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/devoluciones")
public class DevolucionesController {

    @Autowired
    private DevolucionService devolucionService;

    @GetMapping
    public ResponseEntity<List<MdevolResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fini,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate ffin,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("codd").descending());
        return ResponseEntity.ok(devolucionService.listar(filtro, fini, ffin, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<MdevolResponseDTO> crear(
            @Valid @RequestBody MdevolCreateDTO dto,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(devolucionService.crear(dto, authentication.getName()));
    }

    // Endpoint para el botón de Anular
    @DeleteMapping("/{codd}")
    public ResponseEntity<MdevolResponseDTO> anular(@PathVariable Integer codd) {
        return ResponseEntity.ok(devolucionService.anular(codd));
    }
}