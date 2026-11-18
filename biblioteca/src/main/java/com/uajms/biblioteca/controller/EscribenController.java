package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.AutoresResponseDTO;
import com.uajms.biblioteca.service.EscribenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/textos/{codt}/autores")
public class EscribenController {

    @Autowired private EscribenService escribenService;

    @GetMapping
    public ResponseEntity<List<AutoresResponseDTO>> listar(@PathVariable Integer codt) {
        return ResponseEntity.ok(escribenService.listar(codt));
    }

    @PostMapping("/{coda}")
    public ResponseEntity<AutoresResponseDTO> asignar(@PathVariable Integer codt, @PathVariable Integer coda) {
        return ResponseEntity.status(HttpStatus.CREATED).body(escribenService.asignar(codt, coda));
    }

    @DeleteMapping("/{coda}")
    public ResponseEntity<Void> quitar(@PathVariable Integer codt, @PathVariable Integer coda) {
        escribenService.quitar(codt, coda);
        return ResponseEntity.noContent().build();
    }
}