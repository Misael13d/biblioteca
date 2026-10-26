package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.AutoresCreateDTO;
import com.uajms.biblioteca.dto.request.AutoresUpdateDTO;
import com.uajms.biblioteca.dto.response.AutoresResponseDTO;
import com.uajms.biblioteca.model.AutoresE;
import com.uajms.biblioteca.repository.AutoresRepo;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/autores")
public class AutoresController {

    @Autowired
    private AutoresRepo autoresRepo;

    // get /autores listado con filtros y paginacion
    @GetMapping
    public ResponseEntity<List<AutoresResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("coda").descending());
        Page<AutoresE> pagina;

        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        if (tieneTexto && tieneEstado) {
            String patron = "%" + filtro.toLowerCase().trim() + "%";
            pagina = autoresRepo.buscarPorTextoYEstado(patron, estado, pageable);
        } else if (tieneTexto) {
            pagina = autoresRepo.findByNombreContainingIgnoreCaseOrApContainingIgnoreCaseOrAmContainingIgnoreCase(
                    filtro.trim(), filtro.trim(), filtro.trim(), pageable);
        } else if (tieneEstado) {
            pagina = autoresRepo.findByEstado(estado, pageable);
        } else {
            pagina = autoresRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();

        List<AutoresResponseDTO> respuesta = pagina.getContent().stream()
                .map(a -> {
                    AutoresResponseDTO dto = construirDTO(a);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // post /autores crear
    @PostMapping
    public ResponseEntity<AutoresResponseDTO> crear(@Valid @RequestBody AutoresCreateDTO dto) {

        String ap = dto.getAp() != null ? dto.getAp().trim() : "";
        String am = dto.getAm() != null ? dto.getAm().trim() : "";

        // validar genero
        if (dto.getGenero() == null || dto.getGenero().trim().isEmpty()) {
            throw new RuntimeException("Debe seleccionar el genero.");
        }

        // validar al menos un apellido
        if (ap.isEmpty() && am.isEmpty()) {
            throw new RuntimeException("Debe ingresar al menos un apellido.");
        }

        // no se valida duplicado porque autores pueden tener nombres repetidos
        Integer nuevaCoda = autoresRepo.findMaxCoda() + 1;

        AutoresE autor = AutoresE.builder()
                .coda(nuevaCoda)
                .nombre(dto.getNombre().trim())
                .ap(dto.getAp() != null ? dto.getAp().trim() : null)
                .am(dto.getAm() != null ? dto.getAm().trim() : null)
                .genero(dto.getGenero())
                .estado(1)
                .build();

        autoresRepo.save(autor);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(autor));
    }

    // get /autores coda
    @GetMapping("/{coda}")
    public ResponseEntity<AutoresResponseDTO> obtener(@PathVariable Integer coda) {

        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con código: " + coda));

        return ResponseEntity.ok(construirDTO(autor));
    }

    // put /autores coda modificar
    @PutMapping("/{coda}")
    public ResponseEntity<AutoresResponseDTO> modificar(
            @PathVariable Integer coda,
            @Valid @RequestBody AutoresUpdateDTO dto
    ) {
        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con código: " + coda));

        String apNuevo = dto.getAp() != null ? dto.getAp().trim() : "";
        String amNuevo = dto.getAm() != null ? dto.getAm().trim() : "";

        // validar genero
        if (dto.getGenero() == null || dto.getGenero().trim().isEmpty()) {
            throw new RuntimeException("Debe seleccionar el genero.");
        }

        // validar al menos un apellido
        if (apNuevo.isEmpty() && amNuevo.isEmpty()) {
            throw new RuntimeException("Debe ingresar al menos un apellido.");
        }

        autor.setNombre(dto.getNombre().trim());
        autor.setAp(dto.getAp() != null ? dto.getAp().trim() : null);
        autor.setAm(dto.getAm() != null ? dto.getAm().trim() : null);
        autor.setGenero(dto.getGenero());
        autoresRepo.save(autor);

        return ResponseEntity.ok(construirDTO(autor));
    }

    // delete /autores coda baja logica
    @DeleteMapping("/{coda}")
    public ResponseEntity<AutoresResponseDTO> eliminar(@PathVariable Integer coda) {

        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con código: " + coda));

        if (autor.getEstado() == 0) {
            throw new RuntimeException("El autor ya está dado de baja.");
        }

        autor.setEstado(0);
        autoresRepo.save(autor);

        return ResponseEntity.ok(construirDTO(autor));
    }

    // patch /autores coda habilitar
    @PatchMapping("/{coda}/habilitar")
    public ResponseEntity<AutoresResponseDTO> habilitar(@PathVariable Integer coda) {

        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con código: " + coda));

        if (autor.getEstado() == 1) {
            throw new RuntimeException("El autor ya está habilitado.");
        }

        autor.setEstado(1);
        autoresRepo.save(autor);

        return ResponseEntity.ok(construirDTO(autor));
    }

    // construir respuesta
    private AutoresResponseDTO construirDTO(AutoresE autor) {
        return AutoresResponseDTO.builder()
                .coda(autor.getCoda())
                .nombre(autor.getNombre())
                .ap(autor.getAp())
                .am(autor.getAm())
                .genero(autor.getGenero())
                .estado(autor.getEstado())
                .build();
    }
}