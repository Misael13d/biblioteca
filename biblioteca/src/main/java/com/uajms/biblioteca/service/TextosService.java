package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.TextosCreateDTO;
import com.uajms.biblioteca.dto.request.TextosUpdateDTO;
import com.uajms.biblioteca.dto.response.TextosResponseDTO;
import com.uajms.biblioteca.model.TextosE;
import com.uajms.biblioteca.repository.AreasRepo;
import com.uajms.biblioteca.repository.EditorialesRepo;
import com.uajms.biblioteca.repository.TextosRepo;
import com.uajms.biblioteca.repository.TipotexRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TextosService {

    @Autowired private TextosRepo textosRepo;
    @Autowired private AreasRepo areasRepo;
    @Autowired private EditorialesRepo editorialesRepo;
    @Autowired private TipotexRepo tipotexRepo;

    public List<TextosResponseDTO> listar(String filtro, Integer coda, Integer code, Integer codtipo, Integer estado, Pageable pageable) {
        String patron = (filtro != null && !filtro.trim().isEmpty()) ? "%" + filtro.toLowerCase().trim() + "%" : null;
        Page<TextosE> pagina = textosRepo.buscarConFiltros(patron, coda, code, codtipo, estado, pageable);

        long total = pagina.getTotalElements();
        return pagina.getContent().stream().map(t -> {
            TextosResponseDTO dto = construirDTO(t);
            dto.setTotalRegistros(total);
            return dto;
        }).collect(Collectors.toList());
    }

    public TextosResponseDTO crear(TextosCreateDTO dto) {
        if (!areasRepo.existsById(dto.getCoda())) throw new RuntimeException("El área no existe con código: " + dto.getCoda());
        if (!editorialesRepo.existsById(dto.getCode())) throw new RuntimeException("La editorial no existe con código: " + dto.getCode());

        Integer nuevoCodt = textosRepo.findMaxCodt() + 1;
        TextosE texto = TextosE.builder()
                .codt(nuevoCodt).titulo(dto.getTitulo().trim()).resumen(dto.getResumen())
                .isbn(dto.getIsbn()).edicion(dto.getEdicion()).fechapub(dto.getFechapub())
                .area(areasRepo.findById(dto.getCoda()).get())
                .editorial(editorialesRepo.findById(dto.getCode()).get())
                .estado(1).build();

        textosRepo.save(texto);
        return construirDTO(texto);
    }

    public TextosResponseDTO modificar(Integer codt, TextosUpdateDTO dto) {
        TextosE texto = textosRepo.findById(codt).orElseThrow(() -> new RuntimeException("Texto no encontrado."));
        if (!areasRepo.existsById(dto.getCoda())) throw new RuntimeException("El área no existe.");
        if (!editorialesRepo.existsById(dto.getCode())) throw new RuntimeException("La editorial no existe.");

        texto.setTitulo(dto.getTitulo().trim());
        texto.setResumen(dto.getResumen());
        texto.setIsbn(dto.getIsbn());
        texto.setEdicion(dto.getEdicion());
        texto.setFechapub(dto.getFechapub());
        texto.setArea(areasRepo.findById(dto.getCoda()).get());
        texto.setEditorial(editorialesRepo.findById(dto.getCode()).get());

        textosRepo.save(texto);
        return construirDTO(texto);
    }

    public TextosResponseDTO eliminar(Integer codt) {
        TextosE texto = textosRepo.findById(codt).orElseThrow(() -> new RuntimeException("Texto no encontrado."));
        if (texto.getEstado() == 0) throw new RuntimeException("El texto ya está dado de baja.");
        texto.setEstado(0);
        textosRepo.save(texto);
        return construirDTO(texto);
    }

    public TextosResponseDTO habilitar(Integer codt) {
        TextosE texto = textosRepo.findById(codt).orElseThrow(() -> new RuntimeException("Texto no encontrado."));
        if (texto.getEstado() == 1) throw new RuntimeException("El texto ya está habilitado.");
        texto.setEstado(1);
        textosRepo.save(texto);
        return construirDTO(texto);
    }

    private TextosResponseDTO construirDTO(TextosE texto) {
        List<String> tiposList = tipotexRepo.findByTexto_Codt(texto.getCodt()).stream()
                .map(tt -> tt.getTipo().getNombre()).collect(Collectors.toList());
        String tiposString = String.join(", ", tiposList);

        return TextosResponseDTO.builder()
                .codt(texto.getCodt()).titulo(texto.getTitulo()).resumen(texto.getResumen())
                .isbn(texto.getIsbn()).edicion(texto.getEdicion()).fechapub(texto.getFechapub())
                .coda(texto.getArea().getCoda()).areaNombre(texto.getArea().getNombre())
                .code(texto.getEditorial().getCode()).editorialNombre(texto.getEditorial().getNombre())
                .estado(texto.getEstado()).tipos(tiposString.isEmpty() ? "Sin tipo" : tiposString)
                .build();
    }
}