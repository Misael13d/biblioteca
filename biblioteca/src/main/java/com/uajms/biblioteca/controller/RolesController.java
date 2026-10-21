package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.RolesCreateDTO;
import com.uajms.biblioteca.dto.request.RolesUpdateDTO;
import com.uajms.biblioteca.dto.response.RolesResponseDTO;
import com.uajms.biblioteca.model.RolesE;
import com.uajms.biblioteca.repository.RolesRepo;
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
@RequestMapping("/roles")
public class RolesController {

    @Autowired
    private RolesRepo rolesRepo;

    // get /roles listado con filtros y paginacion
    @GetMapping
    public ResponseEntity<List<RolesResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("codr").descending());
        Page<RolesE> pagina;

        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        if (tieneTexto && tieneEstado) {
            pagina = rolesRepo.findByNombreContainingIgnoreCaseAndEstado(filtro.trim(), estado, pageable);
        } else if (tieneTexto) {
            pagina = rolesRepo.findByNombreContainingIgnoreCase(filtro.trim(), pageable);
        } else if (tieneEstado) {
            pagina = rolesRepo.findByEstado(estado, pageable);
        } else {
            pagina = rolesRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();

        List<RolesResponseDTO> respuesta = pagina.getContent().stream()
                .map(r -> {
                    RolesResponseDTO dto = construirDTO(r);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // post /roles crear
    @PostMapping
    public ResponseEntity<RolesResponseDTO> crear(@Valid @RequestBody RolesCreateDTO dto) {

        String nombre = dto.getNombre().trim();

        if (rolesRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El rol '" + nombre + "' ya existe.");
        }

        Integer nuevoCodr = rolesRepo.findMaxCodr() + 1;

        RolesE rol = RolesE.builder()
                .codr(nuevoCodr)
                .nombre(nombre)
                .estado(1)
                .build();

        rolesRepo.save(rol);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(rol));
    }

    // get /roles codr
    @GetMapping("/{codr}")
    public ResponseEntity<RolesResponseDTO> obtener(@PathVariable Integer codr) {

        RolesE rol = rolesRepo.findById(codr)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con codigo: " + codr));

        return ResponseEntity.ok(construirDTO(rol));
    }

    // put /roles codr modificar
    @PutMapping("/{codr}")
    public ResponseEntity<RolesResponseDTO> modificar(
            @PathVariable Integer codr,
            @Valid @RequestBody RolesUpdateDTO dto
    ) {
        RolesE rol = rolesRepo.findById(codr)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con codigo: " + codr));

        String nombreNuevo = dto.getNombre().trim();

        if (!rol.getNombre().equalsIgnoreCase(nombreNuevo)
                && rolesRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otro rol con el nombre '" + nombreNuevo + "'.");
        }

        rol.setNombre(nombreNuevo);
        rolesRepo.save(rol);

        return ResponseEntity.ok(construirDTO(rol));
    }

    // delete /roles codr baja logica
    @DeleteMapping("/{codr}")
    public ResponseEntity<RolesResponseDTO> eliminar(@PathVariable Integer codr) {

        RolesE rol = rolesRepo.findById(codr)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con codigo: " + codr));

        if (rol.getEstado() == 0) {
            throw new RuntimeException("El rol ya esta dado de baja.");
        }

        rol.setEstado(0);
        rolesRepo.save(rol);

        return ResponseEntity.ok(construirDTO(rol));
    }

    // patch /roles codr habilitar
    @PatchMapping("/{codr}/habilitar")
    public ResponseEntity<RolesResponseDTO> habilitar(@PathVariable Integer codr) {

        RolesE rol = rolesRepo.findById(codr)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con codigo: " + codr));

        if (rol.getEstado() == 1) {
            throw new RuntimeException("El rol ya esta habilitado.");
        }

        rol.setEstado(1);
        rolesRepo.save(rol);

        return ResponseEntity.ok(construirDTO(rol));
    }

    // construir respuesta
    private RolesResponseDTO construirDTO(RolesE rol) {
        return RolesResponseDTO.builder()
                .codr(rol.getCodr())
                .nombre(rol.getNombre())
                .estado(rol.getEstado())
                .build();
    }
}