package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.TiposE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TiposRepo extends JpaRepository <TiposE, Integer> {

    @Query("SELECT COALESCE(MAX(t.codtipo), 0) FROM TiposE t")
    Integer findMaxCodtipo();

    // nombre + estado
    Page<TiposE> findByNombreContainingIgnoreCaseAndEstado(
            String nombre, Integer estado, Pageable pageable);

    // solo nombre
    Page<TiposE> findByNombreContainingIgnoreCase(
            String nombre, Pageable pageable);

    // solo estado
    Page<TiposE> findByEstado(Integer estado, Pageable pageable);

    //verificar que no exista el area
    boolean existsByNombre(String nombre);


    // validar duplicado sin importar mayúsculas/minúsculas
    boolean existsByNombreIgnoreCase(String nombre);
}
