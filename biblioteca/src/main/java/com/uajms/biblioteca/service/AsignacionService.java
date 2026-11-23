package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.MenuAsignacionDTO;
import com.uajms.biblioteca.dto.response.ProcesoAsignacionDTO;
import com.uajms.biblioteca.dto.response.RolAsignacionDTO;
import com.uajms.biblioteca.model.*;
import com.uajms.biblioteca.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AsignacionService {

    @Autowired private MeproRepo meproRepo;
    @Autowired private MenusRepo menusRepo;
    @Autowired private ProcesosRepo procesosRepo;
    @Autowired private RolmeRepo rolmeRepo;
    @Autowired private RolesRepo rolesRepo;
    @Autowired private RolusuRepo rolusuRepo;
    @Autowired private UsuariosRepo usuariosRepo;

    // listar procesos con estado de asignacion para un menu
    public List<ProcesoAsignacionDTO> listarProcesosDeMenu(Integer codm) {
        return procesosRepo.findAll().stream()
                .map(p -> ProcesoAsignacionDTO.builder()
                        .codp(p.getCodp()).nombre(p.getNombre())
                        .asignado(meproRepo.existsByMenu_CodmAndProceso_Codp(codm, p.getCodp()))
                        .build())
                .collect(Collectors.toList());
    }

    // asignar o quitar proceso a menu
    public void toggleProcesoMenu(Integer codm, Integer codp, boolean asignar) {
        MeproId id = new MeproId(codm, codp);
        if (asignar) {
            if (!meproRepo.existsById(id)) {
                MenusE menu = menusRepo.findById(codm).orElseThrow();
                ProcesosE proceso = procesosRepo.findById(codp).orElseThrow();
                meproRepo.save(MeproE.builder().id(id).menu(menu).proceso(proceso).build());
            }
        } else {
            meproRepo.deleteById(id);
        }
    }

    // listar menus con estado de asignacion para un rol
    public List<MenuAsignacionDTO> listarMenusDeRol(Integer codr) {
        return menusRepo.findAll().stream()
                .map(m -> MenuAsignacionDTO.builder()
                        .codm(m.getCodm()).nombre(m.getNombre())
                        .asignado(rolmeRepo.existsByRol_CodrAndMenu_Codm(codr, m.getCodm()))
                        .build())
                .collect(Collectors.toList());
    }

    // asignar o quitar menu a rol
    public void toggleMenuRol(Integer codr, Integer codm, boolean asignar) {
        RolmeId id = new RolmeId(codr, codm);
        if (asignar) {
            if (!rolmeRepo.existsById(id)) {
                RolesE rol = rolesRepo.findById(codr).orElseThrow();
                MenusE menu = menusRepo.findById(codm).orElseThrow();
                rolmeRepo.save(RolmeE.builder().id(id).rol(rol).menu(menu).build());
            }
        } else {
            rolmeRepo.deleteById(id);
        }
    }

    // listar roles con estado de asignacion para un usuario
    public List<RolAsignacionDTO> listarRolesDeUsuario(String login) {
        return rolesRepo.findAll().stream()
                .map(r -> RolAsignacionDTO.builder()
                        .codr(r.getCodr()).nombre(r.getNombre())
                        .asignado(rolusuRepo.existsByUsuario_LoginAndRol_Codr(login, r.getCodr()))
                        .build())
                .collect(Collectors.toList());
    }

    // asignar o quitar rol a usuario
    public void toggleRolUsuario(String login, Integer codr, boolean asignar) {
        RolusuId id = new RolusuId(codr, login);
        if (asignar) {
            if (!rolusuRepo.existsById(id)) {
                RolesE rol = rolesRepo.findById(codr).orElseThrow();
                UsuariosE usuario = usuariosRepo.findByLogin(login).orElseThrow();
                rolusuRepo.save(RolusuE.builder().id(id).rol(rol).usuario(usuario).build());
            }
        } else {
            rolusuRepo.deleteById(id);
        }
    }
}