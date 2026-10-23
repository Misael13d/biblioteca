package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.AreasCreateDTO;
import com.uajms.biblioteca.dto.response.AreasResponseDTO;
import com.uajms.biblioteca.dto.request.AreasUpdateDTO;
import com.uajms.biblioteca.model.AreasE;
import com.uajms.biblioteca.repository.AreasRepo;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/areas")
public class AreasController {

    @Autowired
    private AreasRepo areasRepo;

    // GET obtener el listado con filtros y paginación
    @GetMapping
    public ResponseEntity<List<AreasResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        //Pageable pageable = PageRequest.of(page, size, Sort.by("coda").descending());

        //ordenar por codigo de persona, el mas antiguo primero
        Pageable pageable = PageRequest.of(page, size, Sort.by("coda").descending());
        Page<AreasE> pagina;

        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        //combinaciones para los filtros
        if (tieneTexto && tieneEstado) {
            pagina = areasRepo.findByNombreContainingIgnoreCaseAndEstado(filtro.trim(), estado, pageable);
        } else if (tieneTexto) {
            pagina = areasRepo.findByNombreContainingIgnoreCase(filtro.trim(), pageable);
        } else if (tieneEstado) {
            pagina = areasRepo.findByEstado(estado, pageable);
        } else {
            pagina = areasRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();

        List<AreasResponseDTO> respuesta = pagina.getContent().stream()
                .map(area -> {
                    AreasResponseDTO dto = construirDTO(area);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // POST  crear
    @PostMapping
    public ResponseEntity<AreasResponseDTO> crear(@Valid @RequestBody AreasCreateDTO dto) {

        String nombre = dto.getNombre().trim();

        // Validar duplicado (case-insensitive)
        if (areasRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El área '" + nombre + "' ya existe.");
        }

        Integer nuevaCoda = areasRepo.findMaxCoda() + 1;

        AreasE area = AreasE.builder()
                .coda(nuevaCoda)
                .nombre(dto.getNombre().trim())
                .estado(1)
                .build();

        areasRepo.save(area);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(area));
    }

    // GET /areas/{coda}
    @GetMapping("/{coda}")
    public ResponseEntity<AreasResponseDTO> obtener(@PathVariable Integer coda) {

        AreasE area = areasRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Área no encontrada con código: " + coda));

        return ResponseEntity.ok(construirDTO(area));
    }

    // PUT /areas/{coda} — modificar
    @PutMapping("/{coda}")
    public ResponseEntity<AreasResponseDTO> modificar(
            @PathVariable Integer coda,
            @Valid @RequestBody AreasUpdateDTO dto
    ) {
        AreasE area = areasRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Área no encontrada con código: " + coda));

        String nombreNuevo = dto.getNombre().trim();

        // Solo valida duplicado si el nombre cambió
        if (!area.getNombre().equalsIgnoreCase(nombreNuevo)
                && areasRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otra área con el nombre '" + nombreNuevo + "'.");
        }

        area.setNombre(nombreNuevo);
        areasRepo.save(area);

        return ResponseEntity.ok(construirDTO(area));
    }

    // DELETE /areas/{coda}
    @DeleteMapping("/{coda}")
    public ResponseEntity<AreasResponseDTO> eliminar(@PathVariable Integer coda) {

        AreasE area = areasRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Área no encontrada con código: " + coda));

        if (area.getEstado() == 0) {
            throw new RuntimeException("El área ya está dada de baja.");
        }

        area.setEstado(0);
        areasRepo.save(area);

        return ResponseEntity.ok(construirDTO(area));
    }

    // PATCH /areas/{coda}/habilitar
    @PatchMapping("/{coda}/habilitar")
    public ResponseEntity<AreasResponseDTO> habilitar(@PathVariable Integer coda) {

        AreasE area = areasRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Área no encontrada con código: " + coda));

        if (area.getEstado() == 1) {
            throw new RuntimeException("El área ya está habilitada.");
        }

        area.setEstado(1);
        areasRepo.save(area);

        return ResponseEntity.ok(construirDTO(area));
    }

    //construir las respuestas
    private AreasResponseDTO construirDTO(AreasE area) {
        return AreasResponseDTO.builder()
                .coda(area.getCoda())
                .nombre(area.getNombre())
                .estado(area.getEstado())
                //.fecha(LocalDate.now().toString()) //para la fecha
                .build();
    }
}
