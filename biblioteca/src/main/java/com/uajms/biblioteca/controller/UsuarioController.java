package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.MenuResponseDTO;
import com.uajms.biblioteca.dto.response.RolResponseDTO;
import com.uajms.biblioteca.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired private UsuarioService usuarioService;

    @GetMapping("/roles")
    public ResponseEntity<List<RolResponseDTO>> obtenerRoles(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.obtenerRoles(authentication.getName()));
    }

    @GetMapping("/menus/{codr}")
    public ResponseEntity<List<MenuResponseDTO>> obtenerMenus(@PathVariable Integer codr) {
        return ResponseEntity.ok(usuarioService.obtenerMenus(codr));
    }

    @PostMapping("/foto")
    public ResponseEntity<Map<String, String>> cambiarFoto(
            Authentication authentication,
            @RequestParam("archivo") MultipartFile archivo
    ) throws IOException {
        return ResponseEntity.ok(usuarioService.cambiarFoto(authentication.getName(), archivo));
    }
}