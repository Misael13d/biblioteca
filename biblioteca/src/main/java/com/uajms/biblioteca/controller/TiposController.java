package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.TiposCreateDTO;
import com.uajms.biblioteca.dto.request.TiposUpdateDTO;
import com.uajms.biblioteca.dto.response.TiposResponseDTO;
import com.uajms.biblioteca.model.TiposE;
import com.uajms.biblioteca.repository.TiposRepo;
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
@RequestMapping("/tipos")
public class TiposController {

    @Autowired
    private TiposRepo tiposRepo;

    // GET obtener el listado con filtros y paginación
    @GetMapping
    public ResponseEntity<List<TiposResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        //Pageable pageable = PageRequest.of(page, size, Sort.by("coda").descending());

        //ordenar por codigo, el mas antiguo primero
        Pageable pageable = PageRequest.of(page, size, Sort.by("codtipo").descending());
        Page<TiposE> pagina;

        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        //combinaciones para los filtros
        if (tieneTexto && tieneEstado) {
            pagina = tiposRepo.findByNombreContainingIgnoreCaseAndEstado(filtro.trim(), estado, pageable);
        } else if (tieneTexto) {
            pagina = tiposRepo.findByNombreContainingIgnoreCase(filtro.trim(), pageable);
        } else if (tieneEstado) {
            pagina = tiposRepo.findByEstado(estado, pageable);
        } else {
            pagina = tiposRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();

        List<TiposResponseDTO> respuesta = pagina.getContent().stream()
                .map(tipos -> {
                    TiposResponseDTO dto = construirDTO(tipos);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // POST  crear
    @PostMapping
    public ResponseEntity<TiposResponseDTO> crear(@Valid @RequestBody TiposCreateDTO dto) {

        String nombre = dto.getNombre().trim();

        // Validar duplicado (case-insensitive)
        if (tiposRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El tipo '" + nombre + "' ya existe.");
        }

        Integer nuevaCodtipo = tiposRepo.findMaxCodtipo() + 1;
        Integer nuevoSw = dto.getSw();

        if (nuevoSw==null || nuevoSw==0) {
            nuevoSw = 0;
        } else{
            nuevoSw = 1;
        }

        TiposE tipos = TiposE.builder()
                .codtipo(nuevaCodtipo)
                .nombre(nombre)
                .estado(1)
                .sw(nuevoSw)
                .build();

        tiposRepo.save(tipos);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(tipos));
    }

    // GET /tipos/{codtipo}
    @GetMapping("/{codtipo}")
    public ResponseEntity<TiposResponseDTO> obtener(@PathVariable Integer codtipo) {

        TiposE tipos = tiposRepo.findById(codtipo)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado con código: " + codtipo));

        return ResponseEntity.ok(construirDTO(tipos));
    }

    // PUT /tipos/{codtipo} — modificar
    @PutMapping("/{codtipo}")
    public ResponseEntity<TiposResponseDTO> modificar(
            @PathVariable Integer codtipo,
            @Valid @RequestBody TiposUpdateDTO dto
    ) {
        TiposE tipos = tiposRepo.findById(codtipo)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado con código: " + codtipo));

        String nombreNuevo = dto.getNombre().trim();

        // Solo valida duplicado si el nombre cambió
        if (!tipos.getNombre().equalsIgnoreCase(nombreNuevo)
                && tiposRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otro tipo con el nombre '" + nombreNuevo + "'.");
        }

        Integer nuevoSw = dto.getSw();

        if (nuevoSw==null || nuevoSw==0) {
            nuevoSw = 0;
        } else{
            nuevoSw = 1;
        }



        tipos.setNombre(nombreNuevo);
        tipos.setSw(nuevoSw);
        tiposRepo.save(tipos);

        return ResponseEntity.ok(construirDTO(tipos));
    }

    // DELETE /tipos/{codtipo}
    @DeleteMapping("/{codtipo}")
    public ResponseEntity<TiposResponseDTO> eliminar(@PathVariable Integer codtipo) {

        TiposE tipos = tiposRepo.findById(codtipo)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado con código: " + codtipo));

        if (tipos.getEstado() == 0) {
            throw new RuntimeException("El tipo ya está dado de baja.");
        }

        tipos.setEstado(0);
        tiposRepo.save(tipos);

        return ResponseEntity.ok(construirDTO(tipos));
    }

    // PATCH /tipos/{coda}/habilitar
    @PatchMapping("/{codtipo}/habilitar")
    public ResponseEntity<TiposResponseDTO> habilitar(@PathVariable Integer codtipo) {

        TiposE tipos = tiposRepo.findById(codtipo)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrada con código: " + codtipo));

        if (tipos.getEstado() == 1) {
            throw new RuntimeException("El tipo ya está habilitado.");
        }

        tipos.setEstado(1);
        tiposRepo.save(tipos);

        return ResponseEntity.ok(construirDTO(tipos));
    }


    //construir las respuestas
    private TiposResponseDTO construirDTO(TiposE tipos) {
        return TiposResponseDTO.builder()
                .codtipo(tipos.getCodtipo())
                .nombre(tipos.getNombre())
                .estado(tipos.getEstado())
                .sw(tipos.getSw())
                .build();
    }
}
