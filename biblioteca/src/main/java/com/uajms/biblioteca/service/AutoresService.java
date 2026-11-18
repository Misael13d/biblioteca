package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.AutoresCreateDTO;
import com.uajms.biblioteca.dto.request.AutoresUpdateDTO;
import com.uajms.biblioteca.dto.response.AutoresResponseDTO;
import com.uajms.biblioteca.model.AutoresE;
import com.uajms.biblioteca.repository.AutoresRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AutoresService {

    @Autowired
    private AutoresRepo autoresRepo;

    public List<AutoresResponseDTO> listar(String filtro, Integer estado, Pageable pageable) {
        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        Page<AutoresE> pagina;
        if (tieneTexto && tieneEstado) {
            String patron = "%" + filtro.toLowerCase().trim() + "%";
            pagina = autoresRepo.buscarPorTextoYEstado(patron, estado, pageable);
        } else if (tieneTexto) {
            pagina = autoresRepo.findByNombreContainingIgnoreCaseOrApContainingIgnoreCaseOrAmContainingIgnoreCase(
                    filtro.trim(), filtro.trim(), filtro.trim(), pageable);
        } else if (tieneEstado) {
            pagina = autoresRepo.findByEstado(estado, pageable);
        } else {
            pagina = autoresRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();
        return pagina.getContent().stream()
                .map(a -> {
                    AutoresResponseDTO dto = construirDTO(a);
                    dto.setTotalRegistros(total);
                    return dto;
                }).collect(Collectors.toList());
    }

    public AutoresResponseDTO crear(AutoresCreateDTO dto) {
        String ap = dto.getAp() != null ? dto.getAp().trim() : "";
        String am = dto.getAm() != null ? dto.getAm().trim() : "";

        if (dto.getGenero() == null || dto.getGenero().trim().isEmpty()) {
            throw new RuntimeException("Debe seleccionar el genero.");
        }
        if (ap.isEmpty() && am.isEmpty()) {
            throw new RuntimeException("Debe ingresar al menos un apellido.");
        }

        Integer nuevaCoda = autoresRepo.findMaxCoda() + 1;

        AutoresE autor = AutoresE.builder()
                .coda(nuevaCoda)
                .nombre(dto.getNombre().trim())
                .ap(dto.getAp() != null ? dto.getAp().trim() : null)
                .am(dto.getAm() != null ? dto.getAm().trim() : null)
                .genero(dto.getGenero())
                .estado(1)
                .build();

        autoresRepo.save(autor);
        return construirDTO(autor);
    }

    public AutoresResponseDTO modificar(Integer coda, AutoresUpdateDTO dto) {
        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con código: " + coda));

        String apNuevo = dto.getAp() != null ? dto.getAp().trim() : "";
        String amNuevo = dto.getAm() != null ? dto.getAm().trim() : "";

        if (dto.getGenero() == null || dto.getGenero().trim().isEmpty()) {
            throw new RuntimeException("Debe seleccionar el genero.");
        }
        if (apNuevo.isEmpty() && amNuevo.isEmpty()) {
            throw new RuntimeException("Debe ingresar al menos un apellido.");
        }

        autor.setNombre(dto.getNombre().trim());
        autor.setAp(dto.getAp() != null ? dto.getAp().trim() : null);
        autor.setAm(dto.getAm() != null ? dto.getAm().trim() : null);
        autor.setGenero(dto.getGenero());
        autoresRepo.save(autor);
        return construirDTO(autor);
    }

    public AutoresResponseDTO eliminar(Integer coda) {
        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con código: " + coda));
        if (autor.getEstado() == 0) throw new RuntimeException("El autor ya está dado de baja.");
        autor.setEstado(0);
        autoresRepo.save(autor);
        return construirDTO(autor);
    }

    public AutoresResponseDTO habilitar(Integer coda) {
        AutoresE autor = autoresRepo.findById(coda)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado con código: " + coda));
        if (autor.getEstado() == 1) throw new RuntimeException("El autor ya está habilitado.");
        autor.setEstado(1);
        autoresRepo.save(autor);
        return construirDTO(autor);
    }

    private AutoresResponseDTO construirDTO(AutoresE autor) {
        return AutoresResponseDTO.builder()
                .coda(autor.getCoda())
                .nombre(autor.getNombre())
                .ap(autor.getAp())
                .am(autor.getAm())
                .genero(autor.getGenero())
                .estado(autor.getEstado())
                .build();
    }
}