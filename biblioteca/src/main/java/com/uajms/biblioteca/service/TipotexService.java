package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.TipotexCreateDTO;
import com.uajms.biblioteca.dto.response.TipotexResponseDTO;
import com.uajms.biblioteca.model.*;
import com.uajms.biblioteca.repository.TextosRepo;
import com.uajms.biblioteca.repository.TipotexRepo;
import com.uajms.biblioteca.repository.TiposRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TipotexService {

    @Autowired private TipotexRepo tipotexRepo;
    @Autowired private TextosRepo textosRepo;
    @Autowired private TiposRepo tiposRepo;
    @Autowired private FileStorageService fileStorageService;

    public List<TipotexResponseDTO> listar(Integer codt) {
        if (!textosRepo.existsById(codt)) {
            throw new RuntimeException("Texto no encontrado con codigo: " + codt);
        }
        return tipotexRepo.findByTexto_Codt(codt).stream().map(this::construirDTO).collect(Collectors.toList());
    }

    public TipotexResponseDTO asignar(Integer codt, TipotexCreateDTO dto) {
        TextosE texto = textosRepo.findById(codt)
                .orElseThrow(() -> new RuntimeException("Texto no encontrado con codigo: " + codt));
        TiposE tipo = tiposRepo.findById(dto.getCodtipo())
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado con codigo: " + dto.getCodtipo()));

        TipotexId id = new TipotexId(codt, dto.getCodtipo());
        if (tipotexRepo.existsById(id)) {
            throw new RuntimeException("El tipo ya esta asignado a este texto.");
        }

        TipotexE tipotex = TipotexE.builder().id(id).texto(texto).tipo(tipo).docum(null).build();
        tipotexRepo.save(tipotex);
        return construirDTO(tipotex);
    }

    public void quitar(Integer codt, Integer codtipo) throws IOException {
        TipotexId id = new TipotexId(codt, codtipo);
        TipotexE tipotex = tipotexRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("El tipo no esta asignado a este texto."));

        if (tipotex.getDocum() != null && !tipotex.getDocum().isEmpty()) {
            fileStorageService.eliminarDocumento(tipotex.getDocum());
        }
        tipotexRepo.delete(tipotex);
    }

    public TipotexResponseDTO subirDocumento(Integer codt, Integer codtipo, MultipartFile archivo) throws IOException {
        TipotexId id = new TipotexId(codt, codtipo);
        TipotexE tipotex = tipotexRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("El tipo no esta asignado a este texto."));

        if (tipotex.getDocum() != null && !tipotex.getDocum().isEmpty()) {
            fileStorageService.eliminarDocumento(tipotex.getDocum());
        }

        String nombreArchivo = fileStorageService.guardarDocumento(archivo, codt, codtipo);
        tipotex.setDocum(nombreArchivo);
        tipotexRepo.save(tipotex);
        return construirDTO(tipotex);
    }

    public TipotexResponseDTO eliminarDocumento(Integer codt, Integer codtipo) throws IOException {
        TipotexId id = new TipotexId(codt, codtipo);
        TipotexE tipotex = tipotexRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("El tipo no esta asignado a este texto."));

        if (tipotex.getDocum() == null || tipotex.getDocum().isEmpty()) {
            throw new RuntimeException("El tipo no tiene documento asignado.");
        }

        fileStorageService.eliminarDocumento(tipotex.getDocum());
        tipotex.setDocum(null);
        tipotexRepo.save(tipotex);
        return construirDTO(tipotex);
    }

    private TipotexResponseDTO construirDTO(TipotexE tipotex) {
        return TipotexResponseDTO.builder()
                .codt(tipotex.getId().getCodt()).codtipo(tipotex.getId().getCodtipo())
                .tipoNombre(tipotex.getTipo().getNombre()).sw(tipotex.getTipo().getSw())
                .docum(tipotex.getDocum()).build();
    }
}