package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.BusquedaResponseDTO;
import com.uajms.biblioteca.model.TextosE;
import com.uajms.biblioteca.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusquedaService {

    @Autowired private TextosRepo textosRepo;
    @Autowired private EscribenRepo escribenRepo;
    @Autowired private TipotexRepo tipotexRepo;

    public List<BusquedaResponseDTO> buscar(String titulo, String autor, Integer coda, Integer code, Integer codtipo) {
        List<TextosE> textos = textosRepo.buscarAvanzada(titulo, autor, coda, code, codtipo);

        return textos.stream().map(t -> {
            // extraer autores
            String nombresAutores = escribenRepo.findByTexto_Codt(t.getCodt()).stream()
                    .map(e -> e.getAutor().getNombre() + " " + (e.getAutor().getAp() != null ? e.getAutor().getAp() : ""))
                    .collect(Collectors.joining(", "));

            // extraer tipo y documento
            var tipotex = tipotexRepo.findByTexto_Codt(t.getCodt()).stream()
                    .filter(tt -> tt.getTipo().getSw() == 1 && tt.getDocum() != null)
                    .findFirst().orElse(null);

            String tipoNombre = tipotex != null ? tipotex.getTipo().getNombre() : "Impreso";
            String docum = tipotex != null ? tipotex.getDocum() : null;

            return BusquedaResponseDTO.builder()
                    .codt(t.getCodt())
                    .titulo(t.getTitulo())
                    .autores(nombresAutores.isEmpty() ? "Sin autor" : nombresAutores)
                    .area(t.getArea().getNombre())
                    .editorial(t.getEditorial().getNombre())
                    .fecha(t.getFechapub() != null ? t.getFechapub().toString() : "")
                    .tipo(tipoNombre)
                    .docum(docum)
                    .build();
        }).collect(Collectors.toList());
    }
}