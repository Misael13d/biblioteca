package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.BusquedaResponseDTO;
import com.uajms.biblioteca.service.BusquedaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/busqueda")
public class BusquedaController {

    @Autowired
    private BusquedaService busquedaService;

    @GetMapping
    public ResponseEntity<List<BusquedaResponseDTO>> buscar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer codtipo
    ) {
        String patronTitulo = (titulo != null && !titulo.trim().isEmpty()) ? "%" + titulo.toLowerCase().trim() + "%" : null;
        String patronAutor = (autor != null && !autor.trim().isEmpty()) ? "%" + autor.toLowerCase().trim() + "%" : null;

        return ResponseEntity.ok(busquedaService.buscar(patronTitulo, patronAutor, coda, code, codtipo));
    }
}