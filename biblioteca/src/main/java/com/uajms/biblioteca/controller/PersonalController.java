package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.*;
import com.uajms.biblioteca.dto.response.PersonalResponseDTO;
import com.uajms.biblioteca.service.PersonalService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/personal")
public class PersonalController {

    @Autowired private PersonalService personalService;

    @GetMapping
    public ResponseEntity<List<PersonalResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) String tipoper,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("codper").descending());
        return ResponseEntity.ok(personalService.listar(filtro, tipoper, estado, pageable));
    }

    @PostMapping
    public ResponseEntity<PersonalResponseDTO> crear(@Valid @RequestBody PersonalCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personalService.crear(dto));
    }

    @GetMapping("/{codper}")
    public ResponseEntity<PersonalResponseDTO> obtener(@PathVariable Integer codper) {
        return ResponseEntity.ok(personalService.obtener(codper));
    }

    @PutMapping("/{codper}")
    public ResponseEntity<PersonalResponseDTO> modificar(@PathVariable Integer codper, @Valid @RequestBody PersonalUpdateDTO dto) {
        return ResponseEntity.ok(personalService.modificar(codper, dto));
    }

    @DeleteMapping("/{codper}")
    public ResponseEntity<PersonalResponseDTO> eliminar(@PathVariable Integer codper) {
        return ResponseEntity.ok(personalService.eliminar(codper));
    }

    @PatchMapping("/{codper}/habilitar")
    public ResponseEntity<PersonalResponseDTO> habilitar(@PathVariable Integer codper) {
        return ResponseEntity.ok(personalService.habilitar(codper));
    }

    @PostMapping("/{codper}/acceso")
    public ResponseEntity<PersonalResponseDTO> asignarAcceso(@PathVariable Integer codper, @Valid @RequestBody AccesoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personalService.asignarAcceso(codper, dto));
    }

    @PutMapping("/{codper}/password")
    public ResponseEntity<PersonalResponseDTO> modificarPassword(@PathVariable Integer codper, @Valid @RequestBody PasswordUpdateDTO dto) {
        return ResponseEntity.ok(personalService.modificarPassword(codper, dto));
    }

    @PostMapping("/{codper}/foto")
    public ResponseEntity<PersonalResponseDTO> subirFoto(@PathVariable Integer codper, @RequestParam("archivo") MultipartFile archivo) throws IOException {
        return ResponseEntity.ok(personalService.subirFoto(codper, archivo));
    }

    @GetMapping("/estudiantes")
    public ResponseEntity<List<PersonalResponseDTO>> listarEstudiantes() {
        return ResponseEntity.ok(personalService.listarEstudiantes());
    }

    @GetMapping("/prestatarios")
    public ResponseEntity<List<PersonalResponseDTO>> listarPrestatarios() {
        return ResponseEntity.ok(personalService.listarPrestatarios());
    }
}