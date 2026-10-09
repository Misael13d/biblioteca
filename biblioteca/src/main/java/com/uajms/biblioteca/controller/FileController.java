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
@RequestMapping("/uploads")
public class FileController {

    @Value("${app.upload.dir}")
    private String uploadDir;

    @GetMapping("/{nombre}")
    public ResponseEntity<Resource> verFoto(@PathVariable String nombre) throws MalformedURLException {

        // Prevenir path traversal (ej: ../../etc/passwd)
        if (nombre.contains("..") || nombre.contains("/") || nombre.contains("\\")) {
            return ResponseEntity.badRequest().build();
        }

        Path ruta = Paths.get(uploadDir).toAbsolutePath().resolve(nombre);
        Resource recurso = new UrlResource(ruta.toUri());

        if (!recurso.exists() || !recurso.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        // Determinar el tipo MIME según la extensión
        String nombreLower = nombre.toLowerCase();
        MediaType mediaType = MediaType.IMAGE_JPEG;
        if (nombreLower.endsWith(".png")) {
            mediaType = MediaType.IMAGE_PNG;
        } else if (nombreLower.endsWith(".jpeg") || nombreLower.endsWith(".jpg")) {
            mediaType = MediaType.IMAGE_JPEG;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(recurso);
    }
}