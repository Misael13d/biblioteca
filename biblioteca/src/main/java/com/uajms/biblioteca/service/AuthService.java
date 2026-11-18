package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.LoginRequestDTO;
import com.uajms.biblioteca.dto.response.AuthResponseDTO;
import com.uajms.biblioteca.model.PersonasE;
import com.uajms.biblioteca.model.UsuariosE;
import com.uajms.biblioteca.repository.DatosRepo;
import com.uajms.biblioteca.repository.UsuariosRepo;
import com.uajms.biblioteca.security.jwt.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AuthService {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UsuariosRepo usuariosRepo;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private DatosRepo datosRepo;

    public AuthResponseDTO login(LoginRequestDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getLogin(), loginDTO.getPassword())
        );

        UsuariosE usuario = usuariosRepo.findByLogin(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        PersonasE persona = usuario.getPersona();

        StringBuilder userBuilder = new StringBuilder();
        userBuilder.append(persona.getNombre());
        if (persona.getAp() != null && !persona.getAp().isEmpty()) userBuilder.append(" ").append(persona.getAp());
        if (persona.getAm() != null && !persona.getAm().isEmpty()) userBuilder.append(" ").append(persona.getAm());

        String nombreCompleto = userBuilder.toString();

        String cedula = datosRepo.findByPersona_Codper(persona.getCodper())
                .map(d -> d.getCi().toString())
                .orElse("");

        String token = jwtUtils.generateToken(usuario.getLogin());

        return AuthResponseDTO.builder()
                .fecha(LocalDate.now().toString())
                .cedula(cedula)
                .user(nombreCompleto)
                .token(token)
                .username(usuario.getLogin())
                .foto(persona.getFoto())
                .codper(persona.getCodper())
                .build();
    }
}