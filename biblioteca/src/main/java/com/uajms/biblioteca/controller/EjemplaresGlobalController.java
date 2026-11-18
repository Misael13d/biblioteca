package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.EjemplaresResponseDTO;
import com.uajms.biblioteca.service.EjemplaresService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ejemplares") // <-- RUTA BASE GLOBAL
public class EjemplaresGlobalController {

    @Autowired
    private EjemplaresService ejemplaresService;

    @GetMapping("/disponibles")
    public ResponseEntity<List<EjemplaresResponseDTO>> listarDisponibles() {
        return ResponseEntity.ok(ejemplaresService.listarDisponibles());
    }
}