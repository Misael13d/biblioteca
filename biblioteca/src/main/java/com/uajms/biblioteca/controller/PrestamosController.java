package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.MprestamoCreateDTO;
import com.uajms.biblioteca.dto.response.MprestamoResponseDTO;
import com.uajms.biblioteca.service.PrestamoService;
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
@RequestMapping("/prestamos")
public class PrestamosController {

    @Autowired
    private PrestamoService prestamoService;

    @GetMapping
    public ResponseEntity<List<MprestamoResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer codp,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fini,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate ffin,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("codp").descending());
        // pasamos el codp al servicio
        return ResponseEntity.ok(prestamoService.listar(filtro, codp, fini, ffin, estado, pageable));
    }

    //Préstamos del usuario autenticado módulo móvil
    @GetMapping("/mis-prestamos")
    public ResponseEntity<List<MprestamoResponseDTO>> misPrestamos(
            @RequestParam(defaultValue = "false") boolean soloActivos,
            Authentication authentication
    ) {
        return ResponseEntity.ok(prestamoService.listarPorLogin(authentication.getName(), soloActivos));
    }

    @PostMapping
    public ResponseEntity<MprestamoResponseDTO> crear(
            @Valid @RequestBody MprestamoCreateDTO dto,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prestamoService.crear(dto, authentication.getName()));
    }

    @DeleteMapping("/{codp}")
    public ResponseEntity<MprestamoResponseDTO> eliminar(@PathVariable Integer codp) {
        return ResponseEntity.ok(prestamoService.eliminar(codp));
    }
}