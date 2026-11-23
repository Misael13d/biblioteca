package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.MenuAsignacionDTO;
import com.uajms.biblioteca.dto.response.ProcesoAsignacionDTO;
import com.uajms.biblioteca.dto.response.RolAsignacionDTO;
import com.uajms.biblioteca.service.AsignacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/asignaciones")
public class AsignacionesController {

    @Autowired
    private AsignacionService asignacionService;

    @GetMapping("/menus/{codm}/procesos")
    public ResponseEntity<List<ProcesoAsignacionDTO>> listarProcesos(@PathVariable Integer codm) {
        return ResponseEntity.ok(asignacionService.listarProcesosDeMenu(codm));
    }

    @PostMapping("/menus/{codm}/procesos/{codp}")
    public ResponseEntity<Void> asignarProceso(@PathVariable Integer codm, @PathVariable Integer codp) {
        asignacionService.toggleProcesoMenu(codm, codp, true);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/menus/{codm}/procesos/{codp}")
    public ResponseEntity<Void> quitarProceso(@PathVariable Integer codm, @PathVariable Integer codp) {
        asignacionService.toggleProcesoMenu(codm, codp, false);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/roles/{codr}/menus")
    public ResponseEntity<List<MenuAsignacionDTO>> listarMenus(@PathVariable Integer codr) {
        return ResponseEntity.ok(asignacionService.listarMenusDeRol(codr));
    }

    @PostMapping("/roles/{codr}/menus/{codm}")
    public ResponseEntity<Void> asignarMenu(@PathVariable Integer codr, @PathVariable Integer codm) {
        asignacionService.toggleMenuRol(codr, codm, true);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/roles/{codr}/menus/{codm}")
    public ResponseEntity<Void> quitarMenu(@PathVariable Integer codr, @PathVariable Integer codm) {
        asignacionService.toggleMenuRol(codr, codm, false);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/usuarios/{login}/roles")
    public ResponseEntity<List<RolAsignacionDTO>> listarRoles(@PathVariable String login) {
        return ResponseEntity.ok(asignacionService.listarRolesDeUsuario(login));
    }

    @PostMapping("/usuarios/{login}/roles/{codr}")
    public ResponseEntity<Void> asignarRol(@PathVariable String login, @PathVariable Integer codr) {
        asignacionService.toggleRolUsuario(login, codr, true);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/usuarios/{login}/roles/{codr}")
    public ResponseEntity<Void> quitarRol(@PathVariable String login, @PathVariable Integer codr) {
        asignacionService.toggleRolUsuario(login, codr, false);
        return ResponseEntity.ok().build();
    }
}