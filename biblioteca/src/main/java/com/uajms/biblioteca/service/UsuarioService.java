package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.MenuResponseDTO;
import com.uajms.biblioteca.dto.response.ProcesoResponseDTO;
import com.uajms.biblioteca.dto.response.RolResponseDTO;
import com.uajms.biblioteca.model.MenusE;
import com.uajms.biblioteca.model.PersonasE;
import com.uajms.biblioteca.model.RolusuE;
import com.uajms.biblioteca.model.UsuariosE;
import com.uajms.biblioteca.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    @Autowired private RolusuRepo rolusuRepo;
    @Autowired private RolmeRepo rolmeRepo;
    @Autowired private MeproRepo meproRepo;
    @Autowired private UsuariosRepo usuariosRepo;
    @Autowired private PersonasRepo personasRepo;
    @Autowired private FileStorageService fileStorageService;

    public List<RolResponseDTO> obtenerRoles(String login) {
        return rolusuRepo.findByUsuario_Login(login).stream()
                .filter(ru -> ru.getRol().getEstado() == 1)
                .map(ru -> RolResponseDTO.builder()
                        .codr(ru.getRol().getCodr())
                        .nombre(ru.getRol().getNombre())
                        .build())
                .collect(Collectors.toList());
    }

    public List<MenuResponseDTO> obtenerMenus(Integer codr) {
        List<MenusE> menus = rolmeRepo.findByRol_Codr(codr).stream()
                .filter(rm -> rm.getMenu().getEstado() == 1)
                .map(rm -> rm.getMenu())
                .collect(Collectors.toList());

        return menus.stream().map(menu -> {
            List<ProcesoResponseDTO> procesos = meproRepo.findByMenu_Codm(menu.getCodm()).stream()
                    .filter(mp -> mp.getProceso().getEstado() == 1)
                    .map(mp -> ProcesoResponseDTO.builder()
                            .codp(mp.getProceso().getCodp())
                            .nombre(mp.getProceso().getNombre())
                            .enlace(mp.getProceso().getEnlace())
                            .build())
                    .collect(Collectors.toList());

            return MenuResponseDTO.builder()
                    .codm(menu.getCodm()).nombre(menu.getNombre()).procesos(procesos).build();
        }).collect(Collectors.toList());
    }

    public Map<String, String> cambiarFoto(String login, MultipartFile archivo) throws IOException {
        UsuariosE usuario = usuariosRepo.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        PersonasE persona = usuario.getPersona();

        if (persona.getFoto() != null && !persona.getFoto().isEmpty()) {
            fileStorageService.eliminarFoto(persona.getFoto());
        }

        String nombreFoto = fileStorageService.guardarFoto(archivo, persona.getCodper());
        persona.setFoto(nombreFoto);
        personasRepo.save(persona);

        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("foto", nombreFoto);
        respuesta.put("mensaje", "Foto actualizada correctamente.");
        return respuesta;
    }
}