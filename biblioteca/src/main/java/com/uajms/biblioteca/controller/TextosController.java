package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.TextosCreateDTO;
import com.uajms.biblioteca.dto.request.TextosUpdateDTO;
import com.uajms.biblioteca.dto.response.TextosResponseDTO;
import com.uajms.biblioteca.model.TextosE;
import com.uajms.biblioteca.repository.AreasRepo;
import com.uajms.biblioteca.repository.EditorialesRepo;
import com.uajms.biblioteca.repository.TextosRepo;
import com.uajms.biblioteca.repository.TipotexRepo;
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
@RequestMapping("/textos")
public class TextosController {

    @Autowired
    private TextosRepo textosRepo;

    @Autowired
    private AreasRepo areasRepo;

    @Autowired
    private EditorialesRepo editorialesRepo;

    @Autowired
    private TipotexRepo tipotexRepo;

    // get /textos listado con filtros y paginacion
    @GetMapping
    public ResponseEntity<List<TextosResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer code,   // Editorial
            @RequestParam(required = false) Integer coda,   // Area
            @RequestParam(required = false) Integer codtipo,// Tipo (NUEVO)
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("codt").descending());

        String patron = null;
        if (filtro != null && !filtro.trim().isEmpty()) {
            patron = "%" + filtro.toLowerCase().trim() + "%";
        }

        // Pasamos el codtipo al repo
        Page<TextosE> pagina = textosRepo.buscarConFiltros(patron, coda, code, codtipo, estado, pageable);

        long total = pagina.getTotalElements();

        List<TextosResponseDTO> respuesta = pagina.getContent().stream()
                .map(t -> {
                    TextosResponseDTO dto = construirDTO(t);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // post /textos crear
    @PostMapping
    public ResponseEntity<TextosResponseDTO> crear(@Valid @RequestBody TextosCreateDTO dto) {

        // validar que el area exista
        if (!areasRepo.existsById(dto.getCoda())) {
            throw new RuntimeException("El área no existe con código: " + dto.getCoda());
        }

        // validar que la editorial exista
        if (!editorialesRepo.existsById(dto.getCode())) {
            throw new RuntimeException("La editorial no existe con código: " + dto.getCode());
        }

        Integer nuevoCodt = textosRepo.findMaxCodt() + 1;

        TextosE texto = TextosE.builder()
                .codt(nuevoCodt)
                .titulo(dto.getTitulo().trim())
                .resumen(dto.getResumen())
                .isbn(dto.getIsbn())
                .edicion(dto.getEdicion())
                .fechapub(dto.getFechapub())
                .area(areasRepo.findById(dto.getCoda()).get())
                .editorial(editorialesRepo.findById(dto.getCode()).get())
                .estado(1)
                .build();

        textosRepo.save(texto);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(texto));
    }

    // get /textos codt
    @GetMapping("/{codt}")
    public ResponseEntity<TextosResponseDTO> obtener(@PathVariable Integer codt) {

        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));

        return ResponseEntity.ok(construirDTO(texto));
    }

    // put /textos codt modificar
    @PutMapping("/{codt}")
    public ResponseEntity<TextosResponseDTO> modificar(
            @PathVariable Integer codt,
            @Valid @RequestBody TextosUpdateDTO dto
    ) {
        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));

        // validar que el area exista
        if (!areasRepo.existsById(dto.getCoda())) {
            throw new RuntimeException("El area no existe con codigo: " + dto.getCoda());
        }

        // validar que la editorial exista
        if (!editorialesRepo.existsById(dto.getCode())) {
            throw new RuntimeException("La editorial no existe con codigo: " + dto.getCode());
        }

        texto.setTitulo(dto.getTitulo().trim());
        texto.setResumen(dto.getResumen());
        texto.setIsbn(dto.getIsbn());
        texto.setEdicion(dto.getEdicion());
        texto.setFechapub(dto.getFechapub());
        texto.setArea(areasRepo.findById(dto.getCoda()).get());
        texto.setEditorial(editorialesRepo.findById(dto.getCode()).get());
        textosRepo.save(texto);

        return ResponseEntity.ok(construirDTO(texto));
    }

    // delete /textos codt baja logica
    @DeleteMapping("/{codt}")
    public ResponseEntity<TextosResponseDTO> eliminar(@PathVariable Integer codt) {

        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));

        if (texto.getEstado() == 0) {
            throw new RuntimeException("El texto ya esta dado de baja.");
        }

        texto.setEstado(0);
        textosRepo.save(texto);

        return ResponseEntity.ok(construirDTO(texto));
    }

    // patch /textos codt habilitar
    @PatchMapping("/{codt}/habilitar")
    public ResponseEntity<TextosResponseDTO> habilitar(@PathVariable Integer codt) {

        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));

        if (texto.getEstado() == 1) {
            throw new RuntimeException("El texto ya esta habilitado.");
        }

        texto.setEstado(1);
        textosRepo.save(texto);

        return ResponseEntity.ok(construirDTO(texto));
    }

    // construir respuesta
    private TextosResponseDTO construirDTO(TextosE texto) {

        List<String> tiposList = tipotexRepo.findByTexto_Codt(texto.getCodt()).stream()
                .map(tt -> tt.getTipo().getNombre())
                .collect(Collectors.toList());
        String tiposString = String.join(", ", tiposList);

        return TextosResponseDTO.builder()
                .codt(texto.getCodt())
                .titulo(texto.getTitulo())
                .resumen(texto.getResumen())
                .isbn(texto.getIsbn())
                .edicion(texto.getEdicion())
                .fechapub(texto.getFechapub())
                .coda(texto.getArea().getCoda())
                .areaNombre(texto.getArea().getNombre())
                .code(texto.getEditorial().getCode())
                .editorialNombre(texto.getEditorial().getNombre())
                .estado(texto.getEstado())
                .tipos(tiposString.isEmpty() ? "Sin tipo" : tiposString)
                .build();
    }
}