package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.RolesCreateDTO;
import com.uajms.biblioteca.dto.request.RolesUpdateDTO;
import com.uajms.biblioteca.dto.response.RolesResponseDTO;
import com.uajms.biblioteca.model.RolesE;
import com.uajms.biblioteca.repository.RolesRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RolesService {

    @Autowired
    private RolesRepo rolesRepo;

    public List<RolesResponseDTO> listar(String filtro, Integer estado, Pageable pageable) {
        boolean tieneTexto  = filtro != null && !filtro.trim().isEmpty();
        boolean tieneEstado = estado != null;

        Page<RolesE> pagina;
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
        return pagina.getContent().stream()
                .map(r -> {
                    RolesResponseDTO dto = construirDTO(r);
                    dto.setTotalRegistros(total);
                    return dto;
                }).collect(Collectors.toList());
    }

    public RolesResponseDTO crear(RolesCreateDTO dto) {
        String nombre = dto.getNombre().trim();
        if (rolesRepo.existsByNombreIgnoreCase(nombre)) {
            throw new RuntimeException("El rol '" + nombre + "' ya existe.");
        }
        Integer nuevoCodr = rolesRepo.findMaxCodr() + 1;
        RolesE rol = RolesE.builder().codr(nuevoCodr).nombre(nombre).estado(1).build();
        rolesRepo.save(rol);
        return construirDTO(rol);
    }

    public RolesResponseDTO modificar(Integer codr, RolesUpdateDTO dto) {
        RolesE rol = rolesRepo.findById(codr)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con código: " + codr));
        String nombreNuevo = dto.getNombre().trim();
        if (!rol.getNombre().equalsIgnoreCase(nombreNuevo) && rolesRepo.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new RuntimeException("Ya existe otro rol con el nombre '" + nombreNuevo + "'.");
        }
        rol.setNombre(nombreNuevo);
        rolesRepo.save(rol);
        return construirDTO(rol);
    }

    public RolesResponseDTO eliminar(Integer codr) {
        RolesE rol = rolesRepo.findById(codr)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con código: " + codr));
        if (rol.getEstado() == 0) throw new RuntimeException("El rol ya está dado de baja.");
        rol.setEstado(0);
        rolesRepo.save(rol);
        return construirDTO(rol);
    }

    public RolesResponseDTO habilitar(Integer codr) {
        RolesE rol = rolesRepo.findById(codr)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con código: " + codr));
        if (rol.getEstado() == 1) throw new RuntimeException("El rol ya está habilitado.");
        rol.setEstado(1);
        rolesRepo.save(rol);
        return construirDTO(rol);
    }

    private RolesResponseDTO construirDTO(RolesE r) {
        return RolesResponseDTO.builder().codr(r.getCodr()).nombre(r.getNombre()).estado(r.getEstado()).build();
    }
}