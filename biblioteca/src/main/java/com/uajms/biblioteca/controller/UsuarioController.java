package com.uajms.biblioteca.controller;


import com.uajms.biblioteca.dto.response.MenuResponseDTO;
import com.uajms.biblioteca.dto.response.ProcesoResponseDTO;
import com.uajms.biblioteca.dto.response.RolResponseDTO;
import com.uajms.biblioteca.model.MenusE;
import com.uajms.biblioteca.model.MeproE;
import com.uajms.biblioteca.model.RolusuE;
import com.uajms.biblioteca.repository.MeproRepo;
import com.uajms.biblioteca.repository.RolmeRepo;
import com.uajms.biblioteca.repository.RolusuRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired
    private RolusuRepo rolusuRepo;

    @Autowired
    private RolmeRepo rolmeRepo;

    @Autowired
    private MeproRepo meproRepo;

    //Obtener los roles del usuario
    @GetMapping("/roles")
    public ResponseEntity<List<RolResponseDTO>> obtenerRoles(Authentication authentication) {

        String login = authentication.getName();

        List<RolusuE> rolesUsuario = rolusuRepo.findByUsuario_Login(login);

        List<RolResponseDTO> roles = rolesUsuario.stream()
                .filter(ru -> ru.getRol().getEstado() == 1)
                .map(ru -> RolResponseDTO.builder()
                        .codr(ru.getRol().getCodr())
                        .nombre(ru.getRol().getNombre())
                        .build())
                .collect(Collectors.toList());

        return ResponseEntity.ok(roles);
    }

    //Obtener los menús y procesos según el rol seleccionado
    @GetMapping("/menus/{codr}")
    public ResponseEntity<List<MenuResponseDTO>> obtenerMenus(@PathVariable Integer codr) {

        //Obtener los menús asignados al rol
        List<MenusE> menus = rolmeRepo.findByRol_Codr(codr).stream()
                .filter(rm -> rm.getMenu().getEstado() == 1)
                .map(rm -> rm.getMenu())
                .collect(Collectors.toList());

        //Para cada menú obtener sus procesos
        List<MenuResponseDTO> respuesta = menus.stream()
                .map(menu -> {
                    List<ProcesoResponseDTO> procesos = meproRepo.findByMenu_Codm(menu.getCodm()).stream()
                            .filter(mp -> mp.getProceso().getEstado() == 1)
                            .map(mp -> ProcesoResponseDTO.builder()
                                    .codp(mp.getProceso().getCodp())
                                    .nombre(mp.getProceso().getNombre())
                                    .enlace(mp.getProceso().getEnlace())
                                    .build())
                            .collect(Collectors.toList());

                    return MenuResponseDTO.builder()
                            .codm(menu.getCodm())
                            .nombre(menu.getNombre())
                            .procesos(procesos)
                            .build();
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }
}
