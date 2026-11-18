package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.AreasCreateDTO;
import com.uajms.biblioteca.dto.request.AreasUpdateDTO;
import com.uajms.biblioteca.dto.response.AreasResponseDTO;
import com.uajms.biblioteca.model.AreasE;
import com.uajms.biblioteca.repository.AreasRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AreasService {

    @Autowired
    private AreasRepo areasRepo;

    public List<AreasResponseDTO> listar(String filtro, Integer estado, Pageable pageable) {
        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        Page<AreasE> pagina;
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
        return pagina.getContent().stream()
                .map(a -> {
                    AreasResponseDTO dto = construirDTO(a);
                    dto.setTotalRegistros(total);
                    return dto;
                }).collect(Collectors.toList());
    }

    public AreasResponseDTO obtener(Integer coda) {
        AreasE area = areasRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Área no encontrada con código: " + coda));
        return construirDTO(area);
    }

    public AreasResponseDTO crear(AreasCreateDTO dto) {
        String nombre = dto.getNombre().trim();
        if (areasRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El área '" + nombre + "' ya existe.");
        }
        Integer nuevaCoda = areasRepo.findMaxCoda() + 1;
        AreasE area = AreasE.builder().coda(nuevaCoda).nombre(nombre).estado(1).build();
        areasRepo.save(area);
        return construirDTO(area);
    }

    public AreasResponseDTO modificar(Integer coda, AreasUpdateDTO dto) {
        AreasE area = areasRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Área no encontrada con código: " + coda));
        String nombreNuevo = dto.getNombre().trim();
        if (!area.getNombre().equalsIgnoreCase(nombreNuevo) && areasRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otra área con el nombre '" + nombreNuevo + "'.");
        }
        area.setNombre(nombreNuevo);
        areasRepo.save(area);
        return construirDTO(area);
    }

    public AreasResponseDTO eliminar(Integer coda) {
        AreasE area = areasRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Área no encontrada con código: " + coda));
        if (area.getEstado() == 0) throw new RuntimeException("El área ya está dada de baja.");
        area.setEstado(0);
        areasRepo.save(area);
        return construirDTO(area);
    }

    public AreasResponseDTO habilitar(Integer coda) {
        AreasE area = areasRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Área no encontrada con código: " + coda));
        if (area.getEstado() == 1) throw new RuntimeException("El área ya está habilitada.");
        area.setEstado(1);
        areasRepo.save(area);
        return construirDTO(area);
    }

    private AreasResponseDTO construirDTO(AreasE area) {
        return AreasResponseDTO.builder()
                .coda(area.getCoda())
                .nombre(area.getNombre())
                .estado(area.getEstado())
                .build();
    }
}