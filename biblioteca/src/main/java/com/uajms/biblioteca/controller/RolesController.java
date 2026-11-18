package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.RolesCreateDTO;
import com.uajms.biblioteca.dto.request.RolesUpdateDTO;
import com.uajms.biblioteca.dto.response.RolesResponseDTO;
import com.uajms.biblioteca.service.RolesService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
public class RolesController {

    @Autowired
    private RolesService rolesService;

    @GetMapping
    public ResponseEntity<List<RolesResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("codr").descending());
        return ResponseEntity.ok(rolesService.listar(filtro, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<RolesResponseDTO> crear(@Valid @RequestBody RolesCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rolesService.crear(dto));
    }

    @PutMapping("/{codr}")
    public ResponseEntity<RolesResponseDTO> modificar(@PathVariable Integer codr, @Valid @RequestBody RolesUpdateDTO dto) {
        return ResponseEntity.ok(rolesService.modificar(codr, dto));
    }

    @DeleteMapping("/{codr}")
    public ResponseEntity<RolesResponseDTO> eliminar(@PathVariable Integer codr) {
        return ResponseEntity.ok(rolesService.eliminar(codr));
    }

    @PatchMapping("/{codr}/habilitar")
    public ResponseEntity<RolesResponseDTO> habilitar(@PathVariable Integer codr) {
        return ResponseEntity.ok(rolesService.habilitar(codr));
    }
}