package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.MenusCreateDTO;
import com.uajms.biblioteca.dto.request.MenusUpdateDTO;
import com.uajms.biblioteca.dto.response.MenusResponseDTO;
import com.uajms.biblioteca.model.MenusE;
import com.uajms.biblioteca.repository.MenusRepo;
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
@RequestMapping("/menus")
public class MenusController {

    @Autowired
    private MenusRepo menusRepo;

    // get /menus listado con filtros y paginacion
    @GetMapping
    public ResponseEntity<List<MenusResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("codm").descending());
        Page<MenusE> pagina;

        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        if (tieneTexto && tieneEstado) {
            pagina = menusRepo.findByNombreContainingIgnoreCaseAndEstado(filtro.trim(), estado, pageable);
        } else if (tieneTexto) {
            pagina = menusRepo.findByNombreContainingIgnoreCase(filtro.trim(), pageable);
        } else if (tieneEstado) {
            pagina = menusRepo.findByEstado(estado, pageable);
        } else {
            pagina = menusRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();

        List<MenusResponseDTO> respuesta = pagina.getContent().stream()
                .map(m -> {
                    MenusResponseDTO dto = construirDTO(m);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    // post /menus crear
    @PostMapping
    public ResponseEntity<MenusResponseDTO> crear(@Valid @RequestBody MenusCreateDTO dto) {

        String nombre = dto.getNombre().trim();

        if (menusRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El menu '" + nombre + "' ya existe.");
        }

        Integer nuevoCodm = menusRepo.findMaxCodm() + 1;

        MenusE menu = MenusE.builder()
                .codm(nuevoCodm)
                .nombre(nombre)
                .estado(1)
                .build();

        menusRepo.save(menu);

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(menu));
    }

    // get /menus codm
    @GetMapping("/{codm}")
    public ResponseEntity<MenusResponseDTO> obtener(@PathVariable Integer codm) {

        MenusE menu = menusRepo.findById(codm)
                .orElseThrow(() -> new RuntimeException("Menu no encontrado con codigo: " + codm));

        return ResponseEntity.ok(construirDTO(menu));
    }

    // put /menus codm modificar
    @PutMapping("/{codm}")
    public ResponseEntity<MenusResponseDTO> modificar(
            @PathVariable Integer codm,
            @Valid @RequestBody MenusUpdateDTO dto
    ) {
        MenusE menu = menusRepo.findById(codm)
                .orElseThrow(() -> new RuntimeException("Menu no encontrado con codigo: " + codm));

        String nombreNuevo = dto.getNombre().trim();

        if (!menu.getNombre().equalsIgnoreCase(nombreNuevo)
                && menusRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otro menu con el nombre '" + nombreNuevo + "'.");
        }

        menu.setNombre(nombreNuevo);
        menusRepo.save(menu);

        return ResponseEntity.ok(construirDTO(menu));
    }

    // delete /menus codm baja logica
    @DeleteMapping("/{codm}")
    public ResponseEntity<MenusResponseDTO> eliminar(@PathVariable Integer codm) {

        MenusE menu = menusRepo.findById(codm)
                .orElseThrow(() -> new RuntimeException("Menu no encontrado con codigo: " + codm));

        if (menu.getEstado() == 0) {
            throw new RuntimeException("El menu ya esta dado de baja.");
        }

        menu.setEstado(0);
        menusRepo.save(menu);

        return ResponseEntity.ok(construirDTO(menu));
    }

    // patch /menus codm habilitar
    @PatchMapping("/{codm}/habilitar")
    public ResponseEntity<MenusResponseDTO> habilitar(@PathVariable Integer codm) {

        MenusE menu = menusRepo.findById(codm)
                .orElseThrow(() -> new RuntimeException("Menu no encontrado con codigo: " + codm));

        if (menu.getEstado() == 1) {
            throw new RuntimeException("El menu ya esta habilitado.");
        }

        menu.setEstado(1);
        menusRepo.save(menu);

        return ResponseEntity.ok(construirDTO(menu));
    }

    // construir respuesta
    private MenusResponseDTO construirDTO(MenusE menu) {
        return MenusResponseDTO.builder()
                .codm(menu.getCodm())
                .nombre(menu.getNombre())
                .estado(menu.getEstado())
                .build();
    }
}