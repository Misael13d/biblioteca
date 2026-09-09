package com.uajms.biblioteca.controller;


import com.uajms.biblioteca.model.PersonasE;
import com.uajms.biblioteca.repository.PersonasRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.uajms.biblioteca.model.UsuariosE;
import com.uajms.biblioteca.dto.response.AuthResponseDTO;
import com.uajms.biblioteca.dto.request.LoginRequestDTO;
import com.uajms.biblioteca.dto.request.RegisterRequestDTO;
import com.uajms.biblioteca.repository.UsuariosRepo;
import com.uajms.biblioteca.security.jwt.JwtUtils;

import jakarta.validation.Valid;



@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuariosRepo usuariosRepo;

    @Autowired
    private PersonasRepo personasRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getLogin(), loginDTO.getPassword())
            );

            String token = jwtUtils.generateToken(authentication.getName());

            AuthResponseDTO response = AuthResponseDTO.builder()
                    .login(authentication.getName())
                    .message("Inicio de sesión exitoso.")
                    .jwt(token)
                    .status(true)
                    .build();

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            AuthResponseDTO response = AuthResponseDTO.builder()
                    .message("Usuario o contraseña incorrectos.")
                    .status(false)
                    .build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerDTO) {

        // Verificar si el login ya existe
        if (usuariosRepo.existsByLogin(registerDTO.getLogin())) {
            AuthResponseDTO response = AuthResponseDTO.builder()
                    .message("El nombre de usuario ya está registrado.")
                    .status(false)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Crear la persona CON codper manual
        PersonasE persona = PersonasE.builder()
                .codper(registerDTO.getCodper())
                .nombre(registerDTO.getNombre())
                .ap(registerDTO.getAp())
                .am(registerDTO.getAm())
                .genero(registerDTO.getGenero())
                .estado(1)
                .tipoper("A")
                .foto(null)
                .build();

        personasRepo.save(persona);

        // Crear el usuario
        UsuariosE nuevoUsuario = UsuariosE.builder()
                .login(registerDTO.getLogin())
                .password(passwordEncoder.encode(registerDTO.getPassword()))
                .estado(1)
                .persona(persona)
                .build();

        usuariosRepo.save(nuevoUsuario);

        String token = jwtUtils.generateToken(nuevoUsuario.getLogin());

        AuthResponseDTO response = AuthResponseDTO.builder()
                .login(nuevoUsuario.getLogin())
                .message("Usuario registrado con éxito.")
                .jwt(token)
                .status(true)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}