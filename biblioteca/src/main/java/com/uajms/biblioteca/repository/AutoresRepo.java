package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.AutoresE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AutoresRepo extends JpaRepository<AutoresE, Integer> {

    @Query("SELECT COALESCE(MAX(a.coda), 0) FROM AutoresE a")
    Integer findMaxCoda();

    // busqueda por texto nombre ap am
    Page<AutoresE> findByNombreContainingIgnoreCaseOrApContainingIgnoreCaseOrAmContainingIgnoreCase(
            String nombre, String ap, String am, Pageable pageable);

    // solo estado
    Page<AutoresE> findByEstado(Integer estado, Pageable pageable);

    // texto mas estado
    @Query("SELECT a FROM AutoresE a " +
            "WHERE (LOWER(a.nombre) LIKE :patron OR LOWER(a.ap) LIKE :patron OR LOWER(a.am) LIKE :patron) " +
            "AND a.estado = :estado")
    Page<AutoresE> buscarPorTextoYEstado(
            @Param("patron") String patron,
            @Param("estado") Integer estado,
            Pageable pageable);
}