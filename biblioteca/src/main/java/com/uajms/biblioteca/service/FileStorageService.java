package com.uajms.biblioteca.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${app.upload.documentos.dir}")
    private String documentosDir;

    // guardar foto
    public String guardarFoto(MultipartFile archivo, Integer codper) throws IOException {

        if (archivo.isEmpty()) {
            throw new RuntimeException("El archivo esta vacio.");
        }

        String nombreOriginal = archivo.getOriginalFilename();
        String extension = obtenerExtension(nombreOriginal);
        if (!extension.matches("(?i)\\.(jpg|jpeg|png)")) {
            throw new RuntimeException("Solo se permiten archivos .jpg .jpeg o .png");
        }

        String nombreFinal = codper + extension;

        Path carpeta = Paths.get(uploadDir).toAbsolutePath();
        if (!Files.exists(carpeta)) {
            Files.createDirectories(carpeta);
        }

        Path destino = carpeta.resolve(nombreFinal);
        Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        return nombreFinal;
    }

    // eliminar foto
    public void eliminarFoto(String nombreArchivo) throws IOException {
        if (nombreArchivo == null || nombreArchivo.isEmpty()) return;

        Path archivo = Paths.get(uploadDir).toAbsolutePath().resolve(nombreArchivo);
        Files.deleteIfExists(archivo);
    }

    // guardar documento pdf
    public String guardarDocumento(MultipartFile archivo, Integer codt, Integer codtipo) throws IOException {

        if (archivo.isEmpty()) {
            throw new RuntimeException("El archivo esta vacio.");
        }

        String nombreOriginal = archivo.getOriginalFilename();
        String extension = obtenerExtension(nombreOriginal);
        if (!extension.equalsIgnoreCase(".pdf")) {
            throw new RuntimeException("Solo se permiten archivos .pdf");
        }

        // nombre final codt codtipo para evitar colisiones
        String nombreFinal = codt + "_" + codtipo + ".pdf";

        Path carpeta = Paths.get(documentosDir).toAbsolutePath();
        if (!Files.exists(carpeta)) {
            Files.createDirectories(carpeta);
        }

        Path destino = carpeta.resolve(nombreFinal);
        Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        return nombreFinal;
    }

    // eliminar documento pdf
    public void eliminarDocumento(String nombreArchivo) throws IOException {
        if (nombreArchivo == null || nombreArchivo.isEmpty()) return;

        Path archivo = Paths.get(documentosDir).toAbsolutePath().resolve(nombreArchivo);
        Files.deleteIfExists(archivo);
    }

    // sacar extension
    private String obtenerExtension(String nombre) {
        if (nombre == null || !nombre.contains(".")) return "";
        return nombre.substring(nombre.lastIndexOf("."));
    }
}