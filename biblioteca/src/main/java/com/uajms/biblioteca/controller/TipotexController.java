package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.TipotexCreateDTO;
import com.uajms.biblioteca.dto.response.TipotexResponseDTO;
import com.uajms.biblioteca.model.TextosE;
import com.uajms.biblioteca.model.TipotexE;
import com.uajms.biblioteca.model.TipotexId;
import com.uajms.biblioteca.model.TiposE;
import com.uajms.biblioteca.repository.TextosRepo;
import com.uajms.biblioteca.repository.TipotexRepo;
import com.uajms.biblioteca.repository.TiposRepo;
import com.uajms.biblioteca.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/textos/{codt}/tipos")
public class TipotexController {

    @Autowired
    private TipotexRepo tipotexRepo;

    @Autowired
    private TextosRepo textosRepo;

    @Autowired
    private TiposRepo tiposRepo;

    @Autowired
    private FileStorageService fileStorageService;

    // get /textos codt tipos lista tipos asignados al texto
    @GetMapping
    public ResponseEntity<List<TipotexResponseDTO>> listar(@PathVariable Integer codt) {

        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }

        List<TipotexResponseDTO> respuesta = tipotexRepo.findByTexto_Codt(codt).stream()
                .map(this::construirDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // post /textos codt tipos asignar tipo al texto
    @PostMapping
    public ResponseEntity<TipotexResponseDTO> asignar(
            @PathVariable Integer codt,
            @Valid @RequestBody TipotexCreateDTO dto
    ) {
        // validar que el texto exista
        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));

        // validar que el tipo exista
        TiposE tipo = tiposRepo.findById(dto.getCodtipo())
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado con codigo: " + dto.getCodtipo()));

        // verificar que no este ya asignado
        TipotexId id = new TipotexId(codt, dto.getCodtipo());
        if (tipotexRepo.existsById(id)) {
            throw new RuntimeException("El tipo ya esta asignado a este texto.");
        }

        TipotexE tipotex = TipotexE.builder()
                .id(id)
                .texto(texto)
                .tipo(tipo)
                .docum(null)
                .build();

        tipotexRepo.save(tipotex);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(tipotex));
    }

    // delete /textos codt tipos codtipo quitar tipo del texto
    @DeleteMapping("/{codtipo}")
    public ResponseEntity<Void> quitar(
            @PathVariable Integer codt,
            @PathVariable Integer codtipo
    ) throws IOException {
        TipotexId id = new TipotexId(codt, codtipo);

        TipotexE tipotex = tipotexRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("El tipo no esta asignado a este texto."));

        // si tenia documento eliminar el archivo del disco
        if (tipotex.getDocum() != null && !tipotex.getDocum().isEmpty()) {
            fileStorageService.eliminarDocumento(tipotex.getDocum());
        }

        tipotexRepo.delete(tipotex);

        return ResponseEntity.noContent().build();
    }

    // post /textos codt tipos codtipo documento subir pdf del tipo
    @PostMapping("/{codtipo}/documento")
    public ResponseEntity<TipotexResponseDTO> subirDocumento(
            @PathVariable Integer codt,
            @PathVariable Integer codtipo,
            @RequestParam("archivo") MultipartFile archivo
    ) throws IOException {
        TipotexId id = new TipotexId(codt, codtipo);

        TipotexE tipotex = tipotexRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("El tipo no esta asignado a este texto."));

        // eliminar documento anterior si existe
        if (tipotex.getDocum() != null && !tipotex.getDocum().isEmpty()) {
            fileStorageService.eliminarDocumento(tipotex.getDocum());
        }

        // guardar el nuevo pdf
        String nombreArchivo = fileStorageService.guardarDocumento(archivo, codt, codtipo);

        tipotex.setDocum(nombreArchivo);
        tipotexRepo.save(tipotex);

        return ResponseEntity.ok(construirDTO(tipotex));
    }

    // delete /textos codt tipos codtipo documento eliminar pdf del tipo
    @DeleteMapping("/{codtipo}/documento")
    public ResponseEntity<TipotexResponseDTO> eliminarDocumento(
            @PathVariable Integer codt,
            @PathVariable Integer codtipo
    ) throws IOException {
        TipotexId id = new TipotexId(codt, codtipo);

        TipotexE tipotex = tipotexRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("El tipo no esta asignado a este texto."));

        if (tipotex.getDocum() == null || tipotex.getDocum().isEmpty()) {
            throw new RuntimeException("El tipo no tiene documento asignado.");
        }

        fileStorageService.eliminarDocumento(tipotex.getDocum());
        tipotex.setDocum(null);
        tipotexRepo.save(tipotex);

        return ResponseEntity.ok(construirDTO(tipotex));
    }

    // construir respuesta
    private TipotexResponseDTO construirDTO(TipotexE tipotex) {
        return TipotexResponseDTO.builder()
                .codt(tipotex.getId().getCodt())
                .codtipo(tipotex.getId().getCodtipo())
                .tipoNombre(tipotex.getTipo().getNombre())
                .sw(tipotex.getTipo().getSw())
                .docum(tipotex.getDocum())
                .build();
    }
}