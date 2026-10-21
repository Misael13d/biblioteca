package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.EjemplaresCreateDTO;
import com.uajms.biblioteca.dto.request.EjemplaresUpdateDTO;
import com.uajms.biblioteca.dto.response.EjemplaresResponseDTO;
import com.uajms.biblioteca.model.EjemplaresE;
import com.uajms.biblioteca.model.TextosE;
import com.uajms.biblioteca.model.UsuariosE;
import com.uajms.biblioteca.repository.EjemplaresRepo;
import com.uajms.biblioteca.repository.TextosRepo;
import com.uajms.biblioteca.repository.UsuariosRepo;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/textos/{codt}/ejemplares")
public class EjemplaresController {

    @Autowired
    private EjemplaresRepo ejemplaresRepo;

    @Autowired
    private TextosRepo textosRepo;

    @Autowired
    private UsuariosRepo usuariosRepo;

    // get /textos codt ejemplares lista ejemplares del texto
    @GetMapping
    public ResponseEntity<List<EjemplaresResponseDTO>> listar(
            @PathVariable Integer codt,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("codinv").ascending());
        Page<EjemplaresE> pagina;

        if (estado != null) {
            pagina = ejemplaresRepo.findByTexto_CodtAndEstado(codt, estado, pageable);
        } else {
            pagina = ejemplaresRepo.findByTexto_Codt(codt, pageable);
        }

        long total = pagina.getTotalElements();

        List<EjemplaresResponseDTO> respuesta = pagina.getContent().stream()
                .map(e -> {
                    EjemplaresResponseDTO dto = construirDTO(e);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // post /textos codt ejemplares crear ejemplar
    @PostMapping
    public ResponseEntity<EjemplaresResponseDTO> crear(
            @PathVariable Integer codt,
            @Valid @RequestBody EjemplaresCreateDTO dto,
            Authentication authentication
    ) {
        // validar que el texto exista
        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));

        // validar que el codinv no exista ya
        if (ejemplaresRepo.existsById(dto.getCodinv())) {
            throw new RuntimeException("El numero de inventario " + dto.getCodinv() + " ya existe.");
        }

        // obtener el usuario logueado
        String login = authentication.getName();
        UsuariosE usuario = usuariosRepo.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Usuario logueado no encontrado."));

        EjemplaresE ejemplar = EjemplaresE.builder()
                .codinv(dto.getCodinv())
                .disponible(1)
                .estado(1)
                .texto(texto)
                .responsable(usuario)
                .anuladoPor(null)
                .build();

        ejemplaresRepo.save(ejemplar);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(ejemplar));
    }

    // get /textos codt ejemplares codinv obtener un ejemplar
    @GetMapping("/{codinv}")
    public ResponseEntity<EjemplaresResponseDTO> obtener(
            @PathVariable Integer codt,
            @PathVariable Integer codinv
    ) {
        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }

        EjemplaresE ejemplar = ejemplaresRepo.findById(codinv)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado con codigo: " + codinv));

        if (!ejemplar.getTexto().getCodt().equals(codt)) {
            throw new RuntimeException("El ejemplar " + codinv + " no pertenece al texto " + codt);
        }

        return ResponseEntity.ok(construirDTO(ejemplar));
    }

    // put /textos codt ejemplares codinv modificar numero de inventario
    @PutMapping("/{codinv}")
    @Transactional
    public ResponseEntity<EjemplaresResponseDTO> modificar(
            @PathVariable Integer codt,
            @PathVariable Integer codinv,
            @Valid @RequestBody EjemplaresUpdateDTO dto
    ) {
        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }

        EjemplaresE ejemplar = ejemplaresRepo.findById(codinv)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado con codigo: " + codinv));

        if (!ejemplar.getTexto().getCodt().equals(codt)) {
            throw new RuntimeException("El ejemplar " + codinv + " no pertenece al texto " + codt);
        }

        // si el nuevo codinv es igual al actual no se hace nada
        if (dto.getCodinvNuevo().equals(codinv)) {
            return ResponseEntity.ok(construirDTO(ejemplar));
        }

        // validar que el nuevo codinv no exista
        if (ejemplaresRepo.existsById(dto.getCodinvNuevo())) {
            throw new RuntimeException("El numero de inventario " + dto.getCodinvNuevo() + " ya existe.");
        }

        // eliminar la fila actual y crear la nueva con el codinv nuevo
        ejemplaresRepo.delete(ejemplar);
        ejemplaresRepo.flush();

        EjemplaresE nuevo = EjemplaresE.builder()
                .codinv(dto.getCodinvNuevo())
                .disponible(ejemplar.getDisponible())
                .estado(ejemplar.getEstado())
                .texto(ejemplar.getTexto())
                .responsable(ejemplar.getResponsable())
                .anuladoPor(ejemplar.getAnuladoPor())
                .build();

        ejemplaresRepo.save(nuevo);

        return ResponseEntity.ok(construirDTO(nuevo));
    }

    // delete /textos codt ejemplares codinv baja logica
    @DeleteMapping("/{codinv}")
    public ResponseEntity<EjemplaresResponseDTO> eliminar(
            @PathVariable Integer codt,
            @PathVariable Integer codinv,
            Authentication authentication
    ) {
        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }

        EjemplaresE ejemplar = ejemplaresRepo.findById(codinv)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado con codigo: " + codinv));

        if (!ejemplar.getTexto().getCodt().equals(codt)) {
            throw new RuntimeException("El ejemplar " + codinv + " no pertenece al texto " + codt);
        }

        if (ejemplar.getEstado() == 0) {
            throw new RuntimeException("El ejemplar ya esta dado de baja.");
        }

        // no se puede dar de baja si esta prestado
        if (ejemplar.getDisponible() == 0) {
            throw new RuntimeException("No se puede dar de baja un ejemplar que esta prestado.");
        }

        // obtener el usuario logueado
        String login = authentication.getName();
        UsuariosE usuario = usuariosRepo.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Usuario logueado no encontrado."));

        ejemplar.setEstado(0);
        ejemplar.setAnuladoPor(usuario);
        ejemplaresRepo.save(ejemplar);

        return ResponseEntity.ok(construirDTO(ejemplar));
    }

    // patch /textos codt ejemplares codinv habilitar
    @PatchMapping("/{codinv}/habilitar")
    public ResponseEntity<EjemplaresResponseDTO> habilitar(
            @PathVariable Integer codt,
            @PathVariable Integer codinv
    ) {
        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }

        EjemplaresE ejemplar = ejemplaresRepo.findById(codinv)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado con codigo: " + codinv));

        if (!ejemplar.getTexto().getCodt().equals(codt)) {
            throw new RuntimeException("El ejemplar " + codinv + " no pertenece al texto " + codt);
        }

        if (ejemplar.getEstado() == 1) {
            throw new RuntimeException("El ejemplar ya esta habilitado.");
        }

        ejemplar.setEstado(1);
        ejemplar.setAnuladoPor(null);
        ejemplaresRepo.save(ejemplar);

        return ResponseEntity.ok(construirDTO(ejemplar));
    }

    // construir respuesta
    private EjemplaresResponseDTO construirDTO(EjemplaresE ejemplar) {
        return EjemplaresResponseDTO.builder()
                .codinv(ejemplar.getCodinv())
                .disponible(ejemplar.getDisponible())
                .estado(ejemplar.getEstado())
                .codt(ejemplar.getTexto().getCodt())
                .tituloTexto(ejemplar.getTexto().getTitulo())
                .perResp(ejemplar.getResponsable().getLogin())
                .perAnula(ejemplar.getAnuladoPor() != null ? ejemplar.getAnuladoPor().getLogin() : null)
                .build();
    }
}