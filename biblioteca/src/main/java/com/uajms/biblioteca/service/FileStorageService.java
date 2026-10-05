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

    //guarda el archivo
    public String guardarFoto(MultipartFile archivo, Integer codper) throws IOException {

        //verificar que no estee vacio
        if (archivo.isEmpty()) {
            throw new RuntimeException("El archivo está vacío.");
        }

        //verificar la extension
        String nombreOriginal = archivo.getOriginalFilename();
        String extension = obtenerExtension(nombreOriginal);
        if (!extension.matches("(?i)\\.(jpg|jpeg|png)")) {
            throw new RuntimeException("Solo se permiten archivos .jpg, .jpeg o .png");
        }

        //renombrar la foto
        String nombreFinal = codper + extension;

        //crear la carpeta
        Path carpeta = Paths.get(uploadDir).toAbsolutePath();
        if (!Files.exists(carpeta)) {
            Files.createDirectories(carpeta);
        }

        // Guardar el archivo
        Path destino = carpeta.resolve(nombreFinal);
        Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        return nombreFinal;
    }

    //eliminar un foto
    public void eliminarFoto(String nombreArchivo) throws IOException {
        if (nombreArchivo == null || nombreArchivo.isEmpty()) return;

        Path archivo = Paths.get(uploadDir).toAbsolutePath().resolve(nombreArchivo);
        Files.deleteIfExists(archivo);
    }

    //sacar la extension de un archivo
    private String obtenerExtension(String nombre) {
        if (nombre == null || !nombre.contains(".")) return "";
        return nombre.substring(nombre.lastIndexOf("."));
    }
}