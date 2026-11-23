package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.MprestamoCreateDTO;
import com.uajms.biblioteca.dto.response.MprestamoResponseDTO;
import com.uajms.biblioteca.model.*;
import com.uajms.biblioteca.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrestamoService {

    @Autowired private MprestamoRepo prestamoRepo;
    @Autowired private DprestamoRepo dprestamoRepo;
    @Autowired private EjemplaresRepo ejemplaresRepo;
    @Autowired private DatosRepo datosRepo;
    @Autowired private UsuariosRepo usuariosRepo;

    public List<MprestamoResponseDTO> listar(String filtro, Integer codp, LocalDate fini, LocalDate ffin, Integer estado, Pageable pageable) {
        String patron = (filtro != null && !filtro.trim().isEmpty()) ? "%" + filtro.toLowerCase() + "%" : null;

        // pasamos el codp al repositorio
        Page<MprestamoE> pagina = prestamoRepo.buscarConFiltros(patron, codp, fini, ffin, estado, pageable);

        long total = pagina.getTotalElements();
        return pagina.getContent().stream().map(m -> {
            MprestamoResponseDTO dto = construirDTO(m);
            dto.setTotalRegistros(total);
            return dto;
        }).collect(Collectors.toList());
    }

    // NUEVO (sección 8.2): préstamos del usuario autenticado, para el módulo móvil
    public List<MprestamoResponseDTO> listarPorLogin(String loginUsuario, boolean soloActivos) {
        UsuariosE usuario = usuariosRepo.findByLogin(loginUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario logueado no encontrado."));

        // login -> usuarios.codper -> datos.ci (MPRESTAMO guarda la CI, no el login)
        DatosE datos = datosRepo.findByPersona_Codper(usuario.getPersona().getCodper()).orElse(null);

        // Un usuario sin ficha de estudiante (por ejemplo, un bibliotecario sin DATOS) no tiene préstamos.
        if (datos == null) return List.of();

        List<MprestamoResponseDTO> prestamos = prestamoRepo.findByDatos_CiOrderByCodpDesc(datos.getCi())
                .stream().map(this::construirDTO).collect(Collectors.toList());

        if (!soloActivos) return prestamos;

        // "Activo" = préstamo no anulado (estado 1) y con al menos un ejemplar no devuelto (detalle estado 1).
        // OJO: la devolución no cambia MPRESTAMO.ESTADO, solo DPRESTAMO.ESTADO (ver DevolucionService).
        return prestamos.stream()
                .filter(p -> p.getEstado() != null && p.getEstado() == 1)
                .filter(p -> p.getDetalles() != null && p.getDetalles().stream()
                        .anyMatch(d -> d.getEstado() != null && d.getEstado() == 1))
                .collect(Collectors.toList());
    }

    @Transactional
    public MprestamoResponseDTO crear(MprestamoCreateDTO dto, String loginUsuario) {
        DatosE datos = datosRepo.findById(dto.getCi())
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con CI: " + dto.getCi()));

        UsuariosE usuario = usuariosRepo.findByLogin(loginUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario logueado no encontrado."));

        Integer nuevoCodp = prestamoRepo.findMaxCodp() + 1;

        MprestamoE prestamo = MprestamoE.builder()
                .codp(nuevoCodp).fecha(dto.getFecha()).fini(dto.getFini()).ffin(dto.getFfin())
                .tipopres(dto.getTipopres()).estado(1).datos(datos).usuario(usuario).build();
        prestamoRepo.save(prestamo);

        for (Integer codinv : dto.getListaCodinv()) {
            EjemplaresE ejemplar = ejemplaresRepo.findById(codinv)
                    .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado: " + codinv));

            if (ejemplar.getDisponible() == 0) {
                throw new RuntimeException("El ejemplar " + codinv + " ya está prestado.");
            }

            DprestamoE detalle = DprestamoE.builder()
                    .id(new DprestamoId(nuevoCodp, codinv)).prestamo(prestamo)
                    .ejemplar(ejemplar).estado(1).build();
            dprestamoRepo.save(detalle);

            ejemplar.setDisponible(0);
            ejemplaresRepo.save(ejemplar);
        }
        return construirDTO(prestamo);
    }

    @Transactional
    public MprestamoResponseDTO eliminar(Integer codp) {
        MprestamoE prestamo = prestamoRepo.findById(codp)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado."));

        if (prestamo.getEstado() == 0) throw new RuntimeException("El préstamo ya está dado de baja.");

        dprestamoRepo.findByPrestamo_Codp(codp).forEach(detalle -> {
            EjemplaresE ejemplar = detalle.getEjemplar();
            ejemplar.setDisponible(1); // Vuelve a estar libre
            ejemplaresRepo.save(ejemplar);
            detalle.setEstado(0);
            dprestamoRepo.save(detalle);
        });

        prestamo.setEstado(0);
        prestamoRepo.save(prestamo);
        return construirDTO(prestamo);
    }

    private MprestamoResponseDTO construirDTO(MprestamoE m) {
        List<MprestamoResponseDTO.DetallePrestamoDTO> detalles = dprestamoRepo.findByPrestamo_Codp(m.getCodp()).stream()
                .map(d -> MprestamoResponseDTO.DetallePrestamoDTO.builder()
                        .codinv(d.getEjemplar().getCodinv())
                        .tituloEjemplar(d.getEjemplar().getTexto().getTitulo())
                        .estado(d.getEstado())
                        .build())
                .collect(Collectors.toList());

        String nombreEst = m.getDatos().getPersona().getNombre() + " " +
                (m.getDatos().getPersona().getAp() != null ? m.getDatos().getPersona().getAp() : "") + " " +
                (m.getDatos().getPersona().getAm() != null ? m.getDatos().getPersona().getAm() : "");

        return MprestamoResponseDTO.builder()
                .codp(m.getCodp()).fecha(m.getFecha()).fini(m.getFini()).ffin(m.getFfin())
                .tipopres(m.getTipopres()).estado(m.getEstado()).ci(m.getDatos().getCi())
                .estudianteNombre(nombreEst.trim()).login(m.getUsuario().getLogin())
                .detalles(detalles).build();
    }
}