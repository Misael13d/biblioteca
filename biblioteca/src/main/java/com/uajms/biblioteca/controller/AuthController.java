package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.LoginRequestDTO;
import com.uajms.biblioteca.dto.request.RegisterRequestDTO;
import com.uajms.biblioteca.dto.response.AuthResponseDTO;
import com.uajms.biblioteca.model.DatosE;
import com.uajms.biblioteca.model.PersonasE;
import com.uajms.biblioteca.model.UsuariosE;
import com.uajms.biblioteca.repository.DatosRepo;
import com.uajms.biblioteca.repository.PersonasRepo;
import com.uajms.biblioteca.repository.UsuariosRepo;
import com.uajms.biblioteca.security.jwt.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.time.LocalDate; //para la fecha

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

    @Autowired
    private DatosRepo datosRepo;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginDTO) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getLogin(), loginDTO.getPassword())
        );

        // Obtener el usuario completo desde la BD
        UsuariosE usuario = usuariosRepo.findByLogin(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // Obtener la persona asociada al usuario
        PersonasE persona = usuario.getPersona();

        // nombre completo
        StringBuilder userBuilder = new StringBuilder();
        userBuilder.append(persona.getNombre());
        if (persona.getAp() != null && !persona.getAp().isEmpty()) {
            userBuilder.append(" ").append(persona.getAp());
        }
        if (persona.getAm() != null && !persona.getAm().isEmpty()) {
            userBuilder.append(" ").append(persona.getAm());
        }
        String nombreCompleto = userBuilder.toString();

        // Obtener la cédula desde la tabla DATOS
        String cedula = datosRepo.findByPersona_Codper(persona.getCodper())
                .map(d -> d.getCi().toString())
                .orElse("");

        // Generar el token JWT
        String token = jwtUtils.generateToken(usuario.getLogin());

        // respuesta para el localstarage
        AuthResponseDTO response = AuthResponseDTO.builder()
                .fecha(LocalDate.now().toString()) //para la fecha
                .cedula(cedula)
                .user(nombreCompleto)
                .token(token)
                .username(usuario.getLogin())
                .foto(persona.getFoto())
                .codper(persona.getCodper())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerDTO) {

        //verificar que el login no exista
        if (usuariosRepo.existsByLogin(registerDTO.getLogin())) {
            throw new RuntimeException("El login ya está registrado.");
        }

        //verificar que la cedula no exista
        Integer cedula = Integer.parseInt(registerDTO.getCedula());
        if (datosRepo.existsById(cedula)) {
            throw new RuntimeException("La cédula ya está registrada.");
        }

        //generar CODPER automaticamente
        Integer nuevoCodper = personasRepo.findMaxCodper() + 1;

        //crear la persona con el codper generado
        PersonasE persona = PersonasE.builder()
                .codper(nuevoCodper)
                .nombre(registerDTO.getNombre())
                .ap(registerDTO.getAp())
                .am(registerDTO.getAm())
                .genero(registerDTO.getGenero())
                .estado(1)
                .tipoper("A")
                .foto(null)
                .build();

        personasRepo.save(persona);

        //crear el registro en DATOS
        DatosE datos = DatosE.builder()
                .ci(cedula)
                .persona(persona)
                .build();

        datosRepo.save(datos);

        //crear el usuario
        UsuariosE nuevoUsuario = UsuariosE.builder()
                .login(registerDTO.getLogin())
                .password(passwordEncoder.encode(registerDTO.getPassword()))
                .estado(1)
                .persona(persona)
                .build();

        usuariosRepo.save(nuevoUsuario);

        String token = jwtUtils.generateToken(nuevoUsuario.getLogin());

        AuthResponseDTO response = AuthResponseDTO.builder()
                .fecha(LocalDate.now().toString())
                .cedula(registerDTO.getCedula())
                .user(registerDTO.getNombre())
                .token(token)
                .username(nuevoUsuario.getLogin())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}