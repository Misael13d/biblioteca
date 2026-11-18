package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.MenusCreateDTO;
import com.uajms.biblioteca.dto.request.MenusUpdateDTO;
import com.uajms.biblioteca.dto.response.MenusResponseDTO;
import com.uajms.biblioteca.model.MenusE;
import com.uajms.biblioteca.repository.MenusRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenusService {

    @Autowired
    private MenusRepo menusRepo;

    public List<MenusResponseDTO> listar(String filtro, Integer estado, Pageable pageable) {
        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        Page<MenusE> pagina;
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
        return pagina.getContent().stream()
                .map(m -> {
                    MenusResponseDTO dto = construirDTO(m);
                    dto.setTotalRegistros(total);
                    return dto;
                }).collect(Collectors.toList());
    }

    public MenusResponseDTO crear(MenusCreateDTO dto) {
        String nombre = dto.getNombre().trim();
        if (menusRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El menu '" + nombre + "' ya existe.");
        }
        Integer nuevoCodm = menusRepo.findMaxCodm() + 1;
        MenusE menu = MenusE.builder().codm(nuevoCodm).nombre(nombre).estado(1).build();
        menusRepo.save(menu);
        return construirDTO(menu);
    }

    public MenusResponseDTO modificar(Integer codm, MenusUpdateDTO dto) {
        MenusE menu = menusRepo.findById(codm)
                .orElseThrow(() -> new RuntimeException("Menu no encontrado con código: " + codm));
        String nombreNuevo = dto.getNombre().trim();
        if (!menu.getNombre().equalsIgnoreCase(nombreNuevo) && menusRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otro menu con el nombre '" + nombreNuevo + "'.");
        }
        menu.setNombre(nombreNuevo);
        menusRepo.save(menu);
        return construirDTO(menu);
    }

    public MenusResponseDTO eliminar(Integer codm) {
        MenusE menu = menusRepo.findById(codm)
                .orElseThrow(() -> new RuntimeException("Menu no encontrado con código: " + codm));
        if (menu.getEstado() == 0) throw new RuntimeException("El menu ya está dado de baja.");
        menu.setEstado(0);
        menusRepo.save(menu);
        return construirDTO(menu);
    }

    public MenusResponseDTO habilitar(Integer codm) {
        MenusE menu = menusRepo.findById(codm)
                .orElseThrow(() -> new RuntimeException("Menu no encontrado con código: " + codm));
        if (menu.getEstado() == 1) throw new RuntimeException("El menu ya está habilitado.");
        menu.setEstado(1);
        menusRepo.save(menu);
        return construirDTO(menu);
    }

    private MenusResponseDTO construirDTO(MenusE m) {
        return MenusResponseDTO.builder().codm(m.getCodm()).nombre(m.getNombre()).estado(m.getEstado()).build();
    }
}