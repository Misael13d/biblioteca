package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.TiposCreateDTO;
import com.uajms.biblioteca.dto.request.TiposUpdateDTO;
import com.uajms.biblioteca.dto.response.TiposResponseDTO;
import com.uajms.biblioteca.model.TiposE;
import com.uajms.biblioteca.repository.TiposRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TiposService {

    @Autowired
    private TiposRepo tiposRepo;

    public List<TiposResponseDTO> listar(String filtro, Integer estado, Pageable pageable) {
        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        Page<TiposE> pagina;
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
        return pagina.getContent().stream()
                .map(t -> {
                    TiposResponseDTO dto = construirDTO(t);
                    dto.setTotalRegistros(total);
                    return dto;
                }).collect(Collectors.toList());
    }

    public TiposResponseDTO crear(TiposCreateDTO dto) {
        String nombre = dto.getNombre().trim();
        if (tiposRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El tipo '" + nombre + "' ya existe.");
        }
        Integer nuevoCodtipo = tiposRepo.findMaxCodtipo() + 1;
        Integer nuevoSw = (dto.getSw() != null && dto.getSw() == 1) ? 1 : 0;

        TiposE tipo = TiposE.builder().codtipo(nuevoCodtipo).nombre(nombre).estado(1).sw(nuevoSw).build();
        tiposRepo.save(tipo);
        return construirDTO(tipo);
    }

    public TiposResponseDTO modificar(Integer codtipo, TiposUpdateDTO dto) {
        TiposE tipo = tiposRepo.findById(codtipo)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado con código: " + codtipo));
        String nombreNuevo = dto.getNombre().trim();
        if (!tipo.getNombre().equalsIgnoreCase(nombreNuevo) && tiposRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otro tipo con el nombre '" + nombreNuevo + "'.");
        }
        Integer nuevoSw = (dto.getSw() != null && dto.getSw() == 1) ? 1 : 0;

        tipo.setNombre(nombreNuevo);
        tipo.setSw(nuevoSw);
        tiposRepo.save(tipo);
        return construirDTO(tipo);
    }

    public TiposResponseDTO eliminar(Integer codtipo) {
        TiposE tipo = tiposRepo.findById(codtipo)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado con código: " + codtipo));
        if (tipo.getEstado() == 0) throw new RuntimeException("El tipo ya está dado de baja.");
        tipo.setEstado(0);
        tiposRepo.save(tipo);
        return construirDTO(tipo);
    }

    public TiposResponseDTO habilitar(Integer codtipo) {
        TiposE tipo = tiposRepo.findById(codtipo)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado con código: " + codtipo));
        if (tipo.getEstado() == 1) throw new RuntimeException("El tipo ya está habilitado.");
        tipo.setEstado(1);
        tiposRepo.save(tipo);
        return construirDTO(tipo);
    }

    private TiposResponseDTO construirDTO(TiposE t) {
        return TiposResponseDTO.builder()
                .codtipo(t.getCodtipo())
                .nombre(t.getNombre())
                .sw(t.getSw())
                .estado(t.getEstado())
                .build();
    }
}