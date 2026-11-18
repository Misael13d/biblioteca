package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.EditorialesCreateDTO;
import com.uajms.biblioteca.dto.request.EditorialesUpdateDTO;
import com.uajms.biblioteca.dto.response.EditorialesResponseDTO;
import com.uajms.biblioteca.model.EditorialesE;
import com.uajms.biblioteca.repository.EditorialesRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EditorialesService {

    @Autowired
    private EditorialesRepo editorialesRepo;

    public List<EditorialesResponseDTO> listar(String filtro, Integer estado, Pageable pageable) {
        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        Page<EditorialesE> pagina;
        if (tieneTexto && tieneEstado) {
            pagina = editorialesRepo.findByNombreContainingIgnoreCaseAndEstado(filtro.trim(), estado, pageable);
        } else if (tieneTexto) {
            pagina = editorialesRepo.findByNombreContainingIgnoreCase(filtro.trim(), pageable);
        } else if (tieneEstado) {
            pagina = editorialesRepo.findByEstado(estado, pageable);
        } else {
            pagina = editorialesRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();
        return pagina.getContent().stream()
                .map(e -> {
                    EditorialesResponseDTO dto = construirDTO(e);
                    dto.setTotalRegistros(total);
                    return dto;
                }).collect(Collectors.toList());
    }

    public EditorialesResponseDTO crear(EditorialesCreateDTO dto) {
        String nombre = dto.getNombre().trim();
        if (editorialesRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("La editorial '" + nombre + "' ya existe.");
        }
        Integer nuevaCode = editorialesRepo.findMaxCode() + 1;
        EditorialesE editorial = EditorialesE.builder().code(nuevaCode).nombre(nombre).estado(1).build();
        editorialesRepo.save(editorial);
        return construirDTO(editorial);
    }

    public EditorialesResponseDTO modificar(Integer code, EditorialesUpdateDTO dto) {
        EditorialesE editorial = editorialesRepo.findById(code)
                .orElseThrow(() -> new RuntimeException("Editorial no encontrada con código: " + code));
        String nombreNuevo = dto.getNombre().trim();
        if (!editorial.getNombre().equalsIgnoreCase(nombreNuevo) && editorialesRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otra editorial con el nombre '" + nombreNuevo + "'.");
        }
        editorial.setNombre(nombreNuevo);
        editorialesRepo.save(editorial);
        return construirDTO(editorial);
    }

    public EditorialesResponseDTO eliminar(Integer code) {
        EditorialesE editorial = editorialesRepo.findById(code)
                .orElseThrow(() -> new RuntimeException("Editorial no encontrada con código: " + code));
        if (editorial.getEstado() == 0) throw new RuntimeException("La editorial ya está dada de baja.");
        editorial.setEstado(0);
        editorialesRepo.save(editorial);
        return construirDTO(editorial);
    }

    public EditorialesResponseDTO habilitar(Integer code) {
        EditorialesE editorial = editorialesRepo.findById(code)
                .orElseThrow(() -> new RuntimeException("Editorial no encontrada con código: " + code));
        if (editorial.getEstado() == 1) throw new RuntimeException("La editorial ya está habilitada.");
        editorial.setEstado(1);
        editorialesRepo.save(editorial);
        return construirDTO(editorial);
    }

    private EditorialesResponseDTO construirDTO(EditorialesE e) {
        return EditorialesResponseDTO.builder().code(e.getCode()).nombre(e.getNombre()).estado(e.getEstado()).build();
    }
}