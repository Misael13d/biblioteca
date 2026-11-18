package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.MenusCreateDTO;
import com.uajms.biblioteca.dto.request.MenusUpdateDTO;
import com.uajms.biblioteca.dto.response.MenusResponseDTO;
import com.uajms.biblioteca.service.MenusService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/menus")
public class MenusController {

    @Autowired
    private MenusService menusService;

    @GetMapping
    public ResponseEntity<List<MenusResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("codm").descending());
        return ResponseEntity.ok(menusService.listar(filtro, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<MenusResponseDTO> crear(@Valid @RequestBody MenusCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menusService.crear(dto));
    }

    @PutMapping("/{codm}")
    public ResponseEntity<MenusResponseDTO> modificar(@PathVariable Integer codm, @Valid @RequestBody MenusUpdateDTO dto) {
        return ResponseEntity.ok(menusService.modificar(codm, dto));
    }

    @DeleteMapping("/{codm}")
    public ResponseEntity<MenusResponseDTO> eliminar(@PathVariable Integer codm) {
        return ResponseEntity.ok(menusService.eliminar(codm));
    }

    @PatchMapping("/{codm}/habilitar")
    public ResponseEntity<MenusResponseDTO> habilitar(@PathVariable Integer codm) {
        return ResponseEntity.ok(menusService.habilitar(codm));
    }
}