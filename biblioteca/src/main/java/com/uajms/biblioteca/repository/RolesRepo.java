package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.RolesE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RolesRepo extends JpaRepository<RolesE, Integer> {

    @Query("SELECT COALESCE(MAX(r.codr), 0) FROM RolesE r")
    Integer findMaxCodr();

    // nombre + estado
    Page<RolesE> findByNombreContainingIgnoreCaseAndEstado(
            String nombre, Integer estado, Pageable pageable);

    // solo nombre
    Page<RolesE> findByNombreContainingIgnoreCase(
            String nombre, Pageable pageable);

    // solo estado
    Page<RolesE> findByEstado(Integer estado, Pageable pageable);

    // validar duplicado sin importar mayusculas
    boolean existsByNombreIgnoreCase(String nombre);
}