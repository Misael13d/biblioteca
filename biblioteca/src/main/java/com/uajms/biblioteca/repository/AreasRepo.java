package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.AreasE;
import com.uajms.biblioteca.model.UsuariosE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AreasRepo extends JpaRepository<AreasE, Integer> {

    @Query("SELECT COALESCE(MAX(a.coda), 0) FROM AreasE a")
    Integer findMaxCoda();

    // nombre + estado
    Page<AreasE> findByNombreContainingIgnoreCaseAndEstado(
            String nombre, Integer estado, Pageable pageable);

    // solo nombre
    Page<AreasE> findByNombreContainingIgnoreCase(
            String nombre, Pageable pageable);

    // solo estado
    Page<AreasE> findByEstado(Integer estado, Pageable pageable);

    //verificar que no exista el area
    boolean existsByNombre(String nombre);


    // validar duplicado sin importar mayúsculas/minúsculas
    boolean existsByNombreIgnoreCase(String nombre);
}