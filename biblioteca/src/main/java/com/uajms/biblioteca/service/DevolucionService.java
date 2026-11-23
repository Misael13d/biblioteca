package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.MdevolCreateDTO;
import com.uajms.biblioteca.dto.response.MdevolResponseDTO;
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
public class DevolucionService {

    @Autowired private MdevolRepo mdevolRepo;
    @Autowired private DdevolRepo ddevolRepo;
    @Autowired private MprestamoRepo mprestamoRepo;
    @Autowired private DprestamoRepo dprestamoRepo;
    @Autowired private EjemplaresRepo ejemplaresRepo;
    @Autowired private UsuariosRepo usuariosRepo;

    public List<MdevolResponseDTO> listar(String filtro, LocalDate fini, LocalDate ffin, Integer estado, Pageable pageable) {
        String patron = (filtro != null && !filtro.trim().isEmpty()) ? "%" + filtro.toLowerCase() + "%" : null;
        Page<MdevolE> pagina = mdevolRepo.buscarConFiltros(patron, fini, ffin, estado, pageable);

        long total = pagina.getTotalElements();
        return pagina.getContent().stream().map(m -> {
            MdevolResponseDTO dto = construirDTO(m);
            dto.setTotalRegistros(total);
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public MdevolResponseDTO crear(MdevolCreateDTO dto, String loginUsuario) {
        MprestamoE prestamo = mprestamoRepo.findById(dto.getCodp())
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado."));

        UsuariosE usuario = usuariosRepo.findByLogin(loginUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        Integer nuevoCodd = mdevolRepo.findMaxCodd() + 1;

        MdevolE devolucion = MdevolE.builder()
                .codd(nuevoCodd).fecha(dto.getFecha()).estado(1)
                .usuario(usuario).prestamo(prestamo).build();
        mdevolRepo.save(devolucion);

        for (Integer codinv : dto.getListaCodinv()) {
            EjemplaresE ejemplar = ejemplaresRepo.findById(codinv)
                    .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado: " + codinv));

            // 1. Registrar la devolución en DDEVOL
            DdevolE detalle = DdevolE.builder()
                    .id(new DdevolId(nuevoCodd, codinv)).devolucion(devolucion).ejemplar(ejemplar).build();
            ddevolRepo.save(detalle);

            // 2. Liberar el ejemplar (DISPONIBLE = 1)
            ejemplar.setDisponible(1);
            ejemplaresRepo.save(ejemplar);

            // 3. Actualizar el detalle del préstamo a ESTADO = 0 (Devuelto)
            DprestamoId dpId = new DprestamoId(dto.getCodp(), codinv);
            DprestamoE dprestamo = dprestamoRepo.findById(dpId).orElse(null);
            if (dprestamo != null) {
                dprestamo.setEstado(0);
                dprestamoRepo.save(dprestamo);
            }
        }
        return construirDTO(devolucion);
    }

    //Anular Devolución
    @Transactional
    public MdevolResponseDTO anular(Integer codd) {
        MdevolE devolucion = mdevolRepo.findById(codd)
                .orElseThrow(() -> new RuntimeException("Devolución no encontrada."));
        if (devolucion.getEstado() == 0) throw new RuntimeException("La devolución ya está anulada.");

        //Buscar todos los ejemplares de esta devolución
        List<DdevolE> detalles = ddevolRepo.findByDevolucion_Codd(codd);

        for (DdevolE det : detalles) {
            EjemplaresE ejemplar = det.getEjemplar();

            //Volver a marcarlo como NO DISPONIBLE (Prestado)
            ejemplar.setDisponible(0);
            ejemplaresRepo.save(ejemplar);

            //Volver a marcar el detalle del préstamo como ESTADO = 1 (Prestado)
            DprestamoId dpId = new DprestamoId(devolucion.getPrestamo().getCodp(), ejemplar.getCodinv());
            DprestamoE dprestamo = dprestamoRepo.findById(dpId).orElse(null);
            if (dprestamo != null) {
                dprestamo.setEstado(1);
                dprestamoRepo.save(dprestamo);
            }
        }

        //Marcar la cabecera de la devolución como inactiva (ESTADO = 0)
        devolucion.setEstado(0);
        mdevolRepo.save(devolucion);

        return construirDTO(devolucion);
    }

    private MdevolResponseDTO construirDTO(MdevolE m) {
        List<MdevolResponseDTO.DetalleDevolucionDTO> detalles = ddevolRepo.findByDevolucion_Codd(m.getCodd()).stream()
                .map(d -> MdevolResponseDTO.DetalleDevolucionDTO.builder()
                        .codinv(d.getEjemplar().getCodinv())
                        .tituloEjemplar(d.getEjemplar().getTexto().getTitulo())
                        .build())
                .collect(Collectors.toList());

        String nombreEst = m.getPrestamo().getDatos().getPersona().getNombre() + " " +
                (m.getPrestamo().getDatos().getPersona().getAp() != null ? m.getPrestamo().getDatos().getPersona().getAp() : "");

        return MdevolResponseDTO.builder()
                .codd(m.getCodd()).fecha(m.getFecha()).estado(m.getEstado())
                .login(m.getUsuario().getLogin()).codp(m.getPrestamo().getCodp())
                .estudianteNombre(nombreEst.trim()).detalles(detalles).build();
    }
}