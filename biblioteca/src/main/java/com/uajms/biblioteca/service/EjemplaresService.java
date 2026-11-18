package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.EjemplaresCreateDTO;
import com.uajms.biblioteca.dto.request.EjemplaresUpdateDTO;
import com.uajms.biblioteca.dto.response.EjemplaresResponseDTO;
import com.uajms.biblioteca.model.EjemplaresE;
import com.uajms.biblioteca.model.TextosE;
import com.uajms.biblioteca.model.UsuariosE;
import com.uajms.biblioteca.repository.EjemplaresRepo;
import com.uajms.biblioteca.repository.TextosRepo;
import com.uajms.biblioteca.repository.UsuariosRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EjemplaresService {

    @Autowired private EjemplaresRepo ejemplaresRepo;
    @Autowired private TextosRepo textosRepo;
    @Autowired private UsuariosRepo usuariosRepo;

    public List<EjemplaresResponseDTO> listar(Integer codt, Integer estado, Pageable pageable) {
        if (!textosRepo.existsById(codt)) throw new RuntimeException("Texto no encontrado con codigo: " + codt);

        Page<EjemplaresE> pagina = (estado != null)
                ? ejemplaresRepo.findByTexto_CodtAndEstado(codt, estado, pageable)
                : ejemplaresRepo.findByTexto_Codt(codt, pageable);

        long total = pagina.getTotalElements();
        return pagina.getContent().stream().map(e -> {
            EjemplaresResponseDTO dto = construirDTO(e);
            dto.setTotalRegistros(total);
            return dto;
        }).collect(Collectors.toList());
    }

    public EjemplaresResponseDTO crear(Integer codt, EjemplaresCreateDTO dto, String login) {
        TextosE texto = textosRepo.findById(codt).orElseThrow(() -> new RuntimeException("Texto no encontrado."));
        if (ejemplaresRepo.existsById(dto.getCodinv())) throw new RuntimeException("El numero de inventario ya existe.");

        UsuariosE usuario = usuariosRepo.findByLogin(login).orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        EjemplaresE ejemplar = EjemplaresE.builder()
                .codinv(dto.getCodinv()).disponible(1).estado(1)
                .texto(texto).responsable(usuario).anuladoPor(null).build();

        ejemplaresRepo.save(ejemplar);
        return construirDTO(ejemplar);
    }

    @Transactional
    public EjemplaresResponseDTO modificar(Integer codt, Integer codinv, EjemplaresUpdateDTO dto) {
        EjemplaresE ejemplar = ejemplaresRepo.findById(codinv).orElseThrow(() -> new RuntimeException("Ejemplar no encontrado."));
        if (!ejemplar.getTexto().getCodt().equals(codt)) throw new RuntimeException("El ejemplar no pertenece al texto.");

        if (dto.getCodinvNuevo().equals(codinv)) return construirDTO(ejemplar);
        if (ejemplaresRepo.existsById(dto.getCodinvNuevo())) throw new RuntimeException("El nuevo numero de inventario ya existe.");

        ejemplaresRepo.delete(ejemplar);
        ejemplaresRepo.flush();

        EjemplaresE nuevo = EjemplaresE.builder()
                .codinv(dto.getCodinvNuevo()).disponible(ejemplar.getDisponible())
                .estado(ejemplar.getEstado()).texto(ejemplar.getTexto())
                .responsable(ejemplar.getResponsable()).anuladoPor(ejemplar.getAnuladoPor()).build();

        ejemplaresRepo.save(nuevo);
        return construirDTO(nuevo);
    }

    public EjemplaresResponseDTO eliminar(Integer codt, Integer codinv, String login) {
        EjemplaresE ejemplar = ejemplaresRepo.findById(codinv).orElseThrow(() -> new RuntimeException("Ejemplar no encontrado."));
        if (!ejemplar.getTexto().getCodt().equals(codt)) throw new RuntimeException("El ejemplar no pertenece al texto.");
        if (ejemplar.getEstado() == 0) throw new RuntimeException("El ejemplar ya esta dado de baja.");
        if (ejemplar.getDisponible() == 0) throw new RuntimeException("No se puede dar de baja un ejemplar prestado.");

        UsuariosE usuario = usuariosRepo.findByLogin(login).orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        ejemplar.setEstado(0);
        ejemplar.setAnuladoPor(usuario);
        ejemplaresRepo.save(ejemplar);
        return construirDTO(ejemplar);
    }

    public EjemplaresResponseDTO habilitar(Integer codt, Integer codinv) {
        EjemplaresE ejemplar = ejemplaresRepo.findById(codinv).orElseThrow(() -> new RuntimeException("Ejemplar no encontrado."));
        if (!ejemplar.getTexto().getCodt().equals(codt)) throw new RuntimeException("El ejemplar no pertenece al texto.");
        if (ejemplar.getEstado() == 1) throw new RuntimeException("El ejemplar ya esta habilitado.");

        ejemplar.setEstado(1);
        ejemplar.setAnuladoPor(null);
        ejemplaresRepo.save(ejemplar);
        return construirDTO(ejemplar);
    }
    public List<EjemplaresResponseDTO> listarDisponibles() {
        // Trae ejemplares donde DISPONIBLE = 1 y ESTADO = 1
        return ejemplaresRepo.findAll().stream()
                .filter(e -> e.getDisponible() == 1 && e.getEstado() == 1)
                .map(this::construirDTO)
                .collect(Collectors.toList());
    }

    private EjemplaresResponseDTO construirDTO(EjemplaresE ejemplar) {
        return EjemplaresResponseDTO.builder()
                .codinv(ejemplar.getCodinv()).disponible(ejemplar.getDisponible()).estado(ejemplar.getEstado())
                .codt(ejemplar.getTexto().getCodt()).tituloTexto(ejemplar.getTexto().getTitulo())
                .perResp(ejemplar.getResponsable().getLogin())
                .perAnula(ejemplar.getAnuladoPor() != null ? ejemplar.getAnuladoPor().getLogin() : null)
                .build();
    }
}