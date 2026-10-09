package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.PersonalResponseDTO;
import com.uajms.biblioteca.model.*;
import com.uajms.biblioteca.repository.DatosRepo;
import com.uajms.biblioteca.repository.PersonasRepo;
import com.uajms.biblioteca.repository.TelefonosRepo;
import com.uajms.biblioteca.repository.UsuariosRepo;
import com.uajms.biblioteca.service.FileStorageService;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.uajms.biblioteca.dto.request.PersonalUpdateDTO;
import org.springframework.transaction.annotation.Transactional;
import com.uajms.biblioteca.dto.request.AccesoDTO;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.uajms.biblioteca.dto.request.PasswordUpdateDTO;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.uajms.biblioteca.dto.request.PersonalCreateDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/personal")
public class PersonalController {

    @Autowired
    private PersonasRepo personasRepo;

    @Autowired
    private DatosRepo datosRepo;

    @Autowired
    private UsuariosRepo usuariosRepo;

    @Autowired
    private TelefonosRepo telefonosRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FileStorageService fileStorageService;

    // GET /personal filtros y paginacion
    @GetMapping
    public ResponseEntity<List<PersonalResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) String tipoper,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        //ordenar por codigo de persona, el mas antiguo primero
        Pageable pageable = PageRequest.of(page, size, Sort.by("codper").descending());
        Page<PersonasE> pagina;

        boolean tieneTexto = filtro != null && !filtro.trim().isEmpty();
        boolean tieneTipo = tipoper != null && !tipoper.trim().isEmpty() && !tipoper.equals("T");
        boolean tieneEstado = estado != null;

        String patron = tieneTexto ? "%" + filtro.toLowerCase() + "%" : null;

        //combinaciones posibles
        if (tieneTexto && tieneTipo && tieneEstado) {
            pagina = personasRepo.buscarConFiltros(patron, tipoper, estado, pageable);
        } else if (tieneTexto && tieneTipo) {
            pagina = personasRepo.buscarPorTextoYTipo(patron, tipoper, pageable);
        } else if (tieneTexto && tieneEstado) {
            pagina = personasRepo.buscarPorTextoYEstado(patron, estado, pageable);
        } else if (tieneTipo && tieneEstado) {
            pagina = personasRepo.findByTipoperAndEstado(tipoper, estado, pageable);
        } else if (tieneTexto) {
            pagina = personasRepo.findByNombreContainingIgnoreCaseOrApContainingIgnoreCaseOrAmContainingIgnoreCase(
                    filtro, filtro, filtro, pageable);
        } else if (tieneTipo) {
            pagina = personasRepo.findByTipoper(tipoper, pageable);
        } else if (tieneEstado) {
            pagina = personasRepo.findByEstado(estado, pageable);
        } else {
            pagina = personasRepo.findAll(pageable);
        }

        long total = pagina.getTotalElements();

        List<PersonalResponseDTO> respuesta = pagina.getContent().stream()
                .map(persona -> {
                    PersonalResponseDTO dto = construirDTO(persona);
                    dto.setTotalRegistros(total);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    private PersonalResponseDTO construirDTO(PersonasE persona) {
        // Obtener la cédula
        Optional<DatosE> datos = datosRepo.findByPersona_Codper(persona.getCodper());
        String cedula = datos.map(d -> d.getCi().toString()).orElse("");

        // Obtener los teléfonos
        List<String> telefonos = telefonosRepo.findByPersona_Codper(persona.getCodper())
                .stream()
                .map(t -> t.getId().getNumero())
                .collect(Collectors.toList());

        // Verificar si tiene acceso (registro en USUARIOS)
        String login = "";
        boolean tieneAcceso = false;
        //correccion para loos codper
        Optional<UsuariosE> usuario = usuariosRepo.findByPersona_Codper(persona.getCodper());

        if (usuario.isPresent()) {
            tieneAcceso = true;
            login = usuario.get().getLogin();
        }

        return PersonalResponseDTO.builder()
                .codper(persona.getCodper())
                .nombre(persona.getNombre())
                .ap(persona.getAp())
                .am(persona.getAm())
                .genero(persona.getGenero())
                .estado(persona.getEstado())
                .tipoper(persona.getTipoper())
                .foto(persona.getFoto())
                .cedula(cedula)
                .telefonos(telefonos)
                .tieneAcceso(tieneAcceso)
                .login(login)
                .build();
    }


    // POST /personal nueva persona
    @PostMapping
    public ResponseEntity<PersonalResponseDTO> crear(@Valid @RequestBody PersonalCreateDTO dto) {

        //validar solo si viene el ci
        Integer cedula = null;
        if (dto.getCedula() != null && !dto.getCedula().trim().isEmpty()) {
            cedula = Integer.parseInt(dto.getCedula());
            if (datosRepo.existsById(cedula)) {
                throw new RuntimeException("La cédula ya está registrada.");
            }
        }

        //generar CODPER
        Integer nuevoCodper = personasRepo.findMaxCodper() + 1;

        // crear la persona
        PersonasE persona = PersonasE.builder()
                .codper(nuevoCodper)
                .nombre(dto.getNombre())
                .ap(dto.getAp())
                .am(dto.getAm())
                .genero(dto.getGenero())
                .estado(1)
                .tipoper(dto.getTipoper())
                .foto(dto.getFoto())
                .build();

        personasRepo.save(persona);

        //guardar en DATOS solo si hay cédula
        if (cedula != null) {
            DatosE datos = DatosE.builder()
                    .ci(cedula)
                    .persona(persona)
                    .build();
            datosRepo.save(datos);
        }

        //guardar los teléfonos
        if (dto.getTelefonos() != null && !dto.getTelefonos().isEmpty()) {
            for (String numero : dto.getTelefonos()) {
                if (numero != null && !numero.trim().isEmpty()) {
                    TelefonosE telefono = TelefonosE.builder()
                            .id(new TelefonosId(nuevoCodper, numero.trim()))
                            .persona(persona)
                            .build();
                    telefonosRepo.save(telefono);
                }
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(construirDTO(persona));
    }
// GET /personal/{codper}
    @GetMapping("/{codper}")
    public ResponseEntity<PersonalResponseDTO> obtenerPorCodper(@PathVariable Integer codper) {

        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));

        PersonalResponseDTO respuesta = construirDTO(persona);

        return ResponseEntity.ok(respuesta);
    }

    // PUT /personal/{codper} modificar dtos de la persona
    @PutMapping("/{codper}")
    @Transactional
    public ResponseEntity<PersonalResponseDTO> modificar(
            @PathVariable Integer codper,
            @Valid @RequestBody PersonalUpdateDTO dto
    ) {

        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));

        // cambiar o quedar vacía
        Optional<DatosE> datosActuales = datosRepo.findByPersona_Codper(codper);

        if (dto.getCedula() != null && !dto.getCedula().trim().isEmpty()) {
            // validar cedula
            Integer nuevaCedula = Integer.parseInt(dto.getCedula());

            if (datosActuales.isPresent()) {
                // Ya existía → verificar si cambió
                if (!datosActuales.get().getCi().equals(nuevaCedula)) {
                    // Va a cambiar → validar duplicado en OTRA persona
                    if (datosRepo.existsById(nuevaCedula)) {
                        throw new RuntimeException("La cédula ya está registrada en otra persona.");
                    }

                    // Eliminar la fila antigua (NO modificar la PK)
                    datosRepo.delete(datosActuales.get());
                    datosRepo.flush();   // Forzar DELETE antes del INSERT

                    // Crear la nueva fila con la nueva cédula
                    DatosE nuevoDatos = DatosE.builder()
                            .ci(nuevaCedula)
                            .persona(persona)
                            .build();
                    datosRepo.save(nuevoDatos);
                }
                // Si la cédula es la misma, no hacemos nada
            } else {
                // No existía → validar duplicado ANTES de crear
                if (datosRepo.existsById(nuevaCedula)) {
                    throw new RuntimeException("La cédula ya está registrada en otra persona.");
                }

                DatosE nuevoDatos = DatosE.builder()
                        .ci(nuevaCedula)
                        .persona(persona)
                        .build();
                datosRepo.save(nuevoDatos);
            }
        } else {
            // No viene cédula → si existía antes, eliminar el registro DATOS
            datosActuales.ifPresent(datosRepo::delete);
        }

        //actualizar los datos de la persona
        persona.setNombre(dto.getNombre());
        persona.setAp(dto.getAp());
        persona.setAm(dto.getAm());
        persona.setGenero(dto.getGenero());
        persona.setTipoper(dto.getTipoper());
        persona.setFoto(dto.getFoto());
        personasRepo.save(persona);

        // actualizar teléfonos
        telefonosRepo.deleteByPersona_Codper(codper);

        if (dto.getTelefonos() != null && !dto.getTelefonos().isEmpty()) {
            for (String numero : dto.getTelefonos()) {
                if (numero != null && !numero.trim().isEmpty()) {
                    TelefonosE telefono = TelefonosE.builder()
                            .id(new TelefonosId(codper, numero.trim()))
                            .persona(persona)
                            .build();
                    telefonosRepo.save(telefono);
                }
            }
        }

        return ResponseEntity.ok(construirDTO(persona));
    }

// DELETE /personal/{codper}
    @DeleteMapping("/{codper}")
    public ResponseEntity<PersonalResponseDTO> eliminar(@PathVariable Integer codper) {

        // verificar que la persona exista
        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));

        // verificar que no este ya dado de baja
        if (persona.getEstado() == 0) {
            throw new RuntimeException("La persona ya está dada de baja");
        }

        //cambiar el estado a 0
        persona.setEstado(0);
        personasRepo.save(persona);

        //dar de baja al usuario para sincronizar con la baja de la persona
        usuariosRepo.findByPersona_Codper(codper).ifPresent(u -> {
            u.setEstado(0);
            usuariosRepo.save(u);
        });

        //construir la respuesta
        PersonalResponseDTO respuesta = construirDTO(persona);

        return ResponseEntity.ok(respuesta);
    }

// PATCH /personal/{codper}/habilitar Habilitar persona
    @PatchMapping("/{codper}/habilitar")
    public ResponseEntity<PersonalResponseDTO> habilitar(@PathVariable Integer codper) {

        //verificar que la persona exista
        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));

        //verificarque esté dada de baja
        if (persona.getEstado() == 1) {
            throw new RuntimeException("La persona ya está habilitada");
        }

        // cambiar el estado a 1
        persona.setEstado(1);
        personasRepo.save(persona);

        //actualizar el usuario para sincronizar con el estado de la persona
        usuariosRepo.findByPersona_Codper(codper).ifPresent(u -> {
            u.setEstado(1);
            usuariosRepo.save(u);
        });

        // construir la respuesta
        PersonalResponseDTO respuesta = construirDTO(persona);

        return ResponseEntity.ok(respuesta);
    }

// POST /personal/{codper}/acceso — Asignar usuario y password

    @PostMapping("/{codper}/acceso")
    public ResponseEntity<PersonalResponseDTO> asignarAcceso(
            @PathVariable Integer codper,
            @Valid @RequestBody AccesoDTO dto
    ) {

        //verificar que la persona exista
        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));

        //verificar que las contraseñas coincidan
        if (!dto.getPassword().equals(dto.getRepetirPassword())) {
            throw new RuntimeException("Las contraseñas no coinciden.");
        }

        // verificarque el login no este en uso
        if (usuariosRepo.existsByLogin(dto.getLogin())) {
            throw new RuntimeException("El nombre de usuario ya está en uso.");
        }

        // verificar que la persona no tenga ya un acceso asignado
        if (usuariosRepo.findByPersona_Codper(codper).isPresent()) {
            throw new RuntimeException("La persona ya tiene credenciales de acceso.");
        }

        // crear el usuario
        UsuariosE nuevoUsuario = UsuariosE.builder()
                .login(dto.getLogin())
                .password(passwordEncoder.encode(dto.getPassword()))
                .estado(1)
                .persona(persona)
                .build();

        usuariosRepo.save(nuevoUsuario);

        // construir la respuesta (ahora tieneAcceso = true)
        PersonalResponseDTO respuesta = construirDTO(persona);

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

// PUT /personal/{codper}/password Modificar password
    @PutMapping("/{codper}/password")
    public ResponseEntity<PersonalResponseDTO> modificarPassword(
            @PathVariable Integer codper,
            @Valid @RequestBody PasswordUpdateDTO dto
    ) {

        //verificar que la persona exista
        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));

        // verificar que las contraseñas coincidan
        if (!dto.getPassword().equals(dto.getRepetirPassword())) {
            throw new RuntimeException("Las contraseñas no coinciden.");
        }

        // verificar que la persona tenga acceso (registro en USUARIOS)
        UsuariosE usuario = usuariosRepo.findByPersona_Codper(codper)
                .orElseThrow(() -> new RuntimeException("La persona no tiene credenciales de acceso."));

        //actualizar la contraseña
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuariosRepo.save(usuario);

        //construir la respuesta
        PersonalResponseDTO respuesta = construirDTO(persona);

        return ResponseEntity.ok(respuesta);
    }


// POST /personal/{codper}/foto  modificar la foto
    @PostMapping("/{codper}/foto")
    public ResponseEntity<PersonalResponseDTO> subirFoto(
            @PathVariable Integer codper,
            @RequestParam("archivo") MultipartFile archivo
    ) throws IOException {

        //verificar que la persona exista
        PersonasE persona = personasRepo.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con codper: " + codper));

        //eliminar foto anterior)
        if (persona.getFoto() != null && !persona.getFoto().isEmpty()) {
            fileStorageService.eliminarFoto(persona.getFoto());
        }

        //guardar la nueva foto
        String nombreFoto = fileStorageService.guardarFoto(archivo, codper);

        //actualizar
        persona.setFoto(nombreFoto);
        personasRepo.save(persona);

        //respuesta
        PersonalResponseDTO respuesta = construirDTO(persona);

        return ResponseEntity.ok(respuesta);
    }


}
