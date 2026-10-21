package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.MenusE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MenusRepo extends JpaRepository<MenusE, Integer> {

    @Query("SELECT COALESCE(MAX(m.codm), 0) FROM MenusE m")
    Integer findMaxCodm();

    // nombre + estado
    Page<MenusE> findByNombreContainingIgnoreCaseAndEstado(
            String nombre, Integer estado, Pageable pageable);

    // solo nombre
    Page<MenusE> findByNombreContainingIgnoreCase(
            String nombre, Pageable pageable);

    // solo estado
    Page<MenusE> findByEstado(Integer estado, Pageable pageable);

    // validar duplicado sin importar mayusculas
    boolean existsByNombreIgnoreCase(String nombre);
}