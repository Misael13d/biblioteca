package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.*;
import com.uajms.biblioteca.dto.response.PersonalResponseDTO;
import com.uajms.biblioteca.model.*;
import com.uajms.biblioteca.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PersonalService {

    @Autowired private PersonasRepo personasRepo;
    @Autowired private DatosRepo datosRepo;
    @Autowired private UsuariosRepo usuariosRepo;
    @Autowired private TelefonosRepo telefonosRepo;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private FileStorageService fileStorageService;

    public List<PersonalResponseDTO> listar(String filtro, String tipoper, Integer estado, Pageable pageable) {
        boolean tieneTexto = filtro != null && !filtro.trim().isEmpty();
        boolean tieneTipo = tipoper != null && !tipoper.trim().isEmpty() && !tipoper.equals("T");
        boolean tieneEstado = estado != null;

        String patron = tieneTexto ? "%" + filtro.toLowerCase() + "%" : null;
        Page<PersonasE> pagina;

        if (tieneTexto && tieneTipo && tieneEstado) {
            pagina = personasRepo.buscarConFiltros(patron, tipoper, estado, pageable);
        } else if (tieneTexto && tieneTipo) {
            pagina = personasRepo.buscarPorTextoYTipo(patron, tipoper, pageable);
        } else if (tieneTexto && tieneEstado) {
            pagina = personasRepo.buscarPorTextoYEstado(patron, estado, pageable);
        } else if (tieneTipo && tieneEstado) {
            pagina = personasRepo.findByTipoperAndEstado(tipoper, estado, pageable);
        } else if (tieneTexto) {
            pagina = personasRepo.findByNombreContainingIgnoreCaseOrApContainingIgnoreCaseOrAmContainingIgnoreCase(filtro, filtro, filtro, pageable);
        } else if (tieneTipo) {
            pagina = personasRepo.findByTipoper(tipoper, pageable);
        } else if (tieneEstado) {
            pagina = personasRepo.findByEstado(estado, pageable);
        } else {
            pagina = personasRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();
        return pagina.getContent().stream().map(p -> {
            PersonalResponseDTO dto = construirDTO(p);
            dto.setTotalRegistros(total);
            return dto;
        }).collect(Collectors.toList());
    }

    public PersonalResponseDTO obtener(Integer codper) {
        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));
        return construirDTO(persona);
    }

    public PersonalResponseDTO crear(PersonalCreateDTO dto) {
        Integer cedula = null;
        if (dto.getCedula() != null && !dto.getCedula().trim().isEmpty()) {
            cedula = Integer.parseInt(dto.getCedula());
            if (datosRepo.existsById(cedula)) throw new RuntimeException("La cédula ya está registrada.");
        }

        Integer nuevoCodper = personasRepo.findMaxCodper() + 1;

        PersonasE persona = PersonasE.builder()
                .codper(nuevoCodper).nombre(dto.getNombre()).ap(dto.getAp()).am(dto.getAm())
                .genero(dto.getGenero()).estado(1).tipoper(dto.getTipoper()).foto(dto.getFoto()).build();
        personasRepo.save(persona);

        if (cedula != null) {
            datosRepo.save(DatosE.builder().ci(cedula).persona(persona).build());
        }

        if (dto.getTelefonos() != null) {
            for (String numero : dto.getTelefonos()) {
                if (numero != null && !numero.trim().isEmpty()) {
                    telefonosRepo.save(TelefonosE.builder().id(new TelefonosId(nuevoCodper, numero.trim())).persona(persona).build());
                }
            }
        }
        return construirDTO(persona);
    }

    @Transactional
    public PersonalResponseDTO modificar(Integer codper, PersonalUpdateDTO dto) {
        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));

        Optional<DatosE> datosActuales = datosRepo.findByPersona_Codper(codper);

        if (dto.getCedula() != null && !dto.getCedula().trim().isEmpty()) {
            Integer nuevaCedula = Integer.parseInt(dto.getCedula());
            if (datosActuales.isPresent()) {
                if (!datosActuales.get().getCi().equals(nuevaCedula)) {
                    if (datosRepo.existsById(nuevaCedula)) throw new RuntimeException("La cédula ya está registrada en otra persona.");
                    datosRepo.delete(datosActuales.get());
                    datosRepo.flush();
                    datosRepo.save(DatosE.builder().ci(nuevaCedula).persona(persona).build());
                }
            } else {
                if (datosRepo.existsById(nuevaCedula)) throw new RuntimeException("La cédula ya está registrada en otra persona.");
                datosRepo.save(DatosE.builder().ci(nuevaCedula).persona(persona).build());
            }
        } else {
            datosActuales.ifPresent(datosRepo::delete);
        }

        persona.setNombre(dto.getNombre()); persona.setAp(dto.getAp()); persona.setAm(dto.getAm());
        persona.setGenero(dto.getGenero()); persona.setTipoper(dto.getTipoper()); persona.setFoto(dto.getFoto());
        personasRepo.save(persona);

        telefonosRepo.deleteByPersona_Codper(codper);
        if (dto.getTelefonos() != null) {
            for (String numero : dto.getTelefonos()) {
                if (numero != null && !numero.trim().isEmpty()) {
                    telefonosRepo.save(TelefonosE.builder().id(new TelefonosId(codper, numero.trim())).persona(persona).build());
                }
            }
        }
        return construirDTO(persona);
    }

    public PersonalResponseDTO eliminar(Integer codper) {
        PersonasE persona = personasRepo.findById(codper).orElseThrow(() -> new RuntimeException("Persona no encontrada."));
        if (persona.getEstado() == 0) throw new RuntimeException("La persona ya está dada de baja");

        persona.setEstado(0);
        personasRepo.save(persona);
        usuariosRepo.findByPersona_Codper(codper).ifPresent(u -> { u.setEstado(0); usuariosRepo.save(u); });
        return construirDTO(persona);
    }

    public PersonalResponseDTO habilitar(Integer codper) {
        PersonasE persona = personasRepo.findById(codper).orElseThrow(() -> new RuntimeException("Persona no encontrada."));
        if (persona.getEstado() == 1) throw new RuntimeException("La persona ya está habilitada");

        persona.setEstado(1);
        personasRepo.save(persona);
        usuariosRepo.findByPersona_Codper(codper).ifPresent(u -> { u.setEstado(1); usuariosRepo.save(u); });
        return construirDTO(persona);
    }

    public PersonalResponseDTO asignarAcceso(Integer codper, AccesoDTO dto) {
        PersonasE persona = personasRepo.findById(codper).orElseThrow(() -> new RuntimeException("Persona no encontrada."));
        if (!dto.getPassword().equals(dto.getRepetirPassword())) throw new RuntimeException("Las contraseñas no coinciden.");
        if (usuariosRepo.existsByLogin(dto.getLogin())) throw new RuntimeException("El nombre de usuario ya está en uso.");
        if (usuariosRepo.findByPersona_Codper(codper).isPresent()) throw new RuntimeException("La persona ya tiene credenciales de acceso.");

        UsuariosE nuevoUsuario = UsuariosE.builder()
                .login(dto.getLogin()).password(passwordEncoder.encode(dto.getPassword())).estado(1).persona(persona).build();
        usuariosRepo.save(nuevoUsuario);
        return construirDTO(persona);
    }

    public PersonalResponseDTO modificarPassword(Integer codper, PasswordUpdateDTO dto) {
        PersonasE persona = personasRepo.findById(codper).orElseThrow(() -> new RuntimeException("Persona no encontrada."));
        if (!dto.getPassword().equals(dto.getRepetirPassword())) throw new RuntimeException("Las contraseñas no coinciden.");

        UsuariosE usuario = usuariosRepo.findByPersona_Codper(codper)
                .orElseThrow(() -> new RuntimeException("La persona no tiene credenciales de acceso."));
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuariosRepo.save(usuario);
        return construirDTO(persona);
    }

    public PersonalResponseDTO subirFoto(Integer codper, MultipartFile archivo) throws IOException {
        PersonasE persona = personasRepo.findById(codper).orElseThrow(() -> new RuntimeException("Persona no encontrada."));
        if (persona.getFoto() != null && !persona.getFoto().isEmpty()) {
            fileStorageService.eliminarFoto(persona.getFoto());
        }
        persona.setFoto(fileStorageService.guardarFoto(archivo, codper));
        personasRepo.save(persona);
        return construirDTO(persona);
    }

    public List<PersonalResponseDTO> listarEstudiantes() {
        // Trae solo personas de tipo p
        return personasRepo.findByTipoperAndEstado("P", 1, PageRequest.of(0, 1000)).stream()
                .map(this::construirDTO)
                .collect(Collectors.toList());
    }

    // Préstamos: público (P) y administrativo (A) con cédula registrada
    public List<PersonalResponseDTO> listarPrestatarios() {
        return personasRepo.findPrestatariosActivos().stream()
                .map(this::construirDTO)
                .filter(p -> p.getCedula() != null && !p.getCedula().isEmpty())
                .collect(Collectors.toList());
    }

    private PersonalResponseDTO construirDTO(PersonasE persona) {
        String cedula = datosRepo.findByPersona_Codper(persona.getCodper()).map(d -> d.getCi().toString()).orElse("");
        List<String> telefonos = telefonosRepo.findByPersona_Codper(persona.getCodper()).stream()
                .map(t -> t.getId().getNumero()).collect(Collectors.toList());

        String login = "";
        boolean tieneAcceso = false;
        Optional<UsuariosE> usuario = usuariosRepo.findByPersona_Codper(persona.getCodper());
        if (usuario.isPresent()) {
            tieneAcceso = true;
            login = usuario.get().getLogin();
        }

        return PersonalResponseDTO.builder()
                .codper(persona.getCodper()).nombre(persona.getNombre()).ap(persona.getAp()).am(persona.getAm())
                .genero(persona.getGenero()).estado(persona.getEstado()).tipoper(persona.getTipoper()).foto(persona.getFoto())
                .cedula(cedula).telefonos(telefonos).tieneAcceso(tieneAcceso).login(login).build();
    }
}