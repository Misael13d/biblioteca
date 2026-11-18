package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.TipotexCreateDTO;
import com.uajms.biblioteca.dto.response.TipotexResponseDTO;
import com.uajms.biblioteca.service.TipotexService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/textos/{codt}/tipos")
public class TipotexController {

    @Autowired private TipotexService tipotexService;

    @GetMapping
    public ResponseEntity<List<TipotexResponseDTO>> listar(@PathVariable Integer codt) {
        return ResponseEntity.ok(tipotexService.listar(codt));
    }

    @PostMapping
    public ResponseEntity<TipotexResponseDTO> asignar(@PathVariable Integer codt, @Valid @RequestBody TipotexCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipotexService.asignar(codt, dto));
    }

    @DeleteMapping("/{codtipo}")
    public ResponseEntity<Void> quitar(@PathVariable Integer codt, @PathVariable Integer codtipo) throws IOException {
        tipotexService.quitar(codt, codtipo);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{codtipo}/documento")
    public ResponseEntity<TipotexResponseDTO> subirDocumento(
            @PathVariable Integer codt, @PathVariable Integer codtipo,
            @RequestParam("archivo") MultipartFile archivo) throws IOException {
        return ResponseEntity.ok(tipotexService.subirDocumento(codt, codtipo, archivo));
    }

    @DeleteMapping("/{codtipo}/documento")
    public ResponseEntity<TipotexResponseDTO> eliminarDocumento(
            @PathVariable Integer codt, @PathVariable Integer codtipo) throws IOException {
        return ResponseEntity.ok(tipotexService.eliminarDocumento(codt, codtipo));
    }
}