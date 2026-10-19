package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.EditorialesCreateDTO;
import com.uajms.biblioteca.dto.request.EditorialesUpdateDTO;
import com.uajms.biblioteca.dto.response.EditorialesResponseDTO;
import com.uajms.biblioteca.model.EditorialesE;
import com.uajms.biblioteca.repository.EditorialesRepo;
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
@RequestMapping("/editoriales")
public class EditorialesController {

    @Autowired
    private EditorialesRepo editorialesRepo;

    // GET /editoriales — listado con filtros y paginación
    @GetMapping
    public ResponseEntity<List<EditorialesResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("code").descending());
        Page<EditorialesE> pagina;

        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        if (tieneTexto && tieneEstado) {
            pagina = editorialesRepo.findByNombreContainingIgnoreCaseAndEstado(filtro.trim(), estado, pageable);
        } else if (tieneTexto) {
            pagina = editorialesRepo.findByNombreContainingIgnoreCase(filtro.trim(), pageable);
        } else if (tieneEstado) {
            pagina = editorialesRepo.findByEstado(estado, pageable);
        } else {
            pagina = editorialesRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();

        List<EditorialesResponseDTO> respuesta = pagina.getContent().stream()
                .map(e -> {
                    EditorialesResponseDTO dto = construirDTO(e);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // POST /editoriales — crear
    @PostMapping
    public ResponseEntity<EditorialesResponseDTO> crear(@Valid @RequestBody EditorialesCreateDTO dto) {

        String nombre = dto.getNombre().trim();

        if (editorialesRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("La editorial '" + nombre + "' ya existe.");
        }

        Integer nuevaCode = editorialesRepo.findMaxCode() + 1;

        EditorialesE editorial = EditorialesE.builder()
                .code(nuevaCode)
                .nombre(nombre)
                .estado(1)
                .build();

        editorialesRepo.save(editorial);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(editorial));
    }

    // GET /editoriales/{code}
    @GetMapping("/{code}")
    public ResponseEntity<EditorialesResponseDTO> obtener(@PathVariable Integer code) {

        EditorialesE editorial = editorialesRepo.findById(code)
                .orElseThrow(() -> new RuntimeException("Editorial no encontrada con código: " + code));

        return ResponseEntity.ok(construirDTO(editorial));
    }

    // PUT /editoriales/{code} — modificar
    @PutMapping("/{code}")
    public ResponseEntity<EditorialesResponseDTO> modificar(
            @PathVariable Integer code,
            @Valid @RequestBody EditorialesUpdateDTO dto
    ) {
        EditorialesE editorial = editorialesRepo.findById(code)
                .orElseThrow(() -> new RuntimeException("Editorial no encontrada con código: " + code));

        String nombreNuevo = dto.getNombre().trim();

        // Solo valida duplicado si el nombre cambió
        if (!editorial.getNombre().equalsIgnoreCase(nombreNuevo)
                && editorialesRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otra editorial con el nombre '" + nombreNuevo + "'.");
        }

        editorial.setNombre(nombreNuevo);
        editorialesRepo.save(editorial);

        return ResponseEntity.ok(construirDTO(editorial));
    }

    // DELETE /editoriales/{code} — baja lógica
    @DeleteMapping("/{code}")
    public ResponseEntity<EditorialesResponseDTO> eliminar(@PathVariable Integer code) {

        EditorialesE editorial = editorialesRepo.findById(code)
                .orElseThrow(() -> new RuntimeException("Editorial no encontrada con código: " + code));

        if (editorial.getEstado() == 0) {
            throw new RuntimeException("La editorial ya está dada de baja.");
        }

        editorial.setEstado(0);
        editorialesRepo.save(editorial);

        return ResponseEntity.ok(construirDTO(editorial));
    }

    // PATCH /editoriales/{code}/habilitar
    @PatchMapping("/{code}/habilitar")
    public ResponseEntity<EditorialesResponseDTO> habilitar(@PathVariable Integer code) {

        EditorialesE editorial = editorialesRepo.findById(code)
                .orElseThrow(() -> new RuntimeException("Editorial no encontrada con código: " + code));

        if (editorial.getEstado() == 1) {
            throw new RuntimeException("La editorial ya está habilitada.");
        }

        editorial.setEstado(1);
        editorialesRepo.save(editorial);

        return ResponseEntity.ok(construirDTO(editorial));
    }

    //construir
    private EditorialesResponseDTO construirDTO(EditorialesE editorial) {
        return EditorialesResponseDTO.builder()
                .code(editorial.getCode())
                .nombre(editorial.getNombre())
                .estado(editorial.getEstado())
                .build();
    }
}