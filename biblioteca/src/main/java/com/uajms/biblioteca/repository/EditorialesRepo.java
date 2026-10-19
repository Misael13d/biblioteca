package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.EditorialesE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EditorialesRepo extends JpaRepository <EditorialesE, Integer> {

    @Query("SELECT COALESCE(MAX(e.code), 0) FROM EditorialesE e")
    Integer findMaxCode();

    // nombre + estado
    Page<EditorialesE> findByNombreContainingIgnoreCaseAndEstado(
            String nombre, Integer estado, Pageable pageable);

    // solo nombre
    Page<EditorialesE> findByNombreContainingIgnoreCase(
            String nombre, Pageable pageable);

    // solo estado
    Page<EditorialesE> findByEstado(Integer estado, Pageable pageable);

    //verificar que no exista la editorial
    boolean existsByNombre(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);
}
