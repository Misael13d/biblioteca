package com.uajms.biblioteca.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/documentos")
public class DocumentoController {

    @Value("${app.upload.documentos.dir}")
    private String documentosDir;

    // get /documentos nombre sirve el pdf con token
    @GetMapping("/{nombre}")
    public ResponseEntity<Resource> verDocumento(@PathVariable String nombre) throws MalformedURLException {

        // prevenir path traversal
        if (nombre.contains("..") || nombre.contains("/") || nombre.contains("\\")) {
            return ResponseEntity.badRequest().build();
        }

        // solo pdf
        if (!nombre.toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest().build();
        }

        Path ruta = Paths.get(documentosDir).toAbsolutePath().resolve(nombre);
        Resource recurso = new UrlResource(ruta.toUri());

        if (!recurso.exists() || !recurso.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .body(recurso);
    }
}