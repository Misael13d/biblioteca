package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.TextosE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TextosRepo extends JpaRepository<TextosE, Integer> {

    @Query("SELECT COALESCE(MAX(t.codt), 0) FROM TextosE t")
    Integer findMaxCodt();

    // filtros combinables titulo area editorial estado
    @Query("SELECT t FROM TextosE t WHERE " +
            "(:patron IS NULL OR LOWER(t.titulo) LIKE :patron) AND " +
            "(:coda IS NULL OR t.area.coda = :coda) AND " +
            "(:code IS NULL OR t.editorial.code = :code) AND " +
            "(:estado IS NULL OR t.estado = :estado)")
    Page<TextosE> buscarConFiltros(
            @Param("patron") String patron,
            @Param("coda") Integer coda,
            @Param("code") Integer code,
            @Param("estado") Integer estado,
            Pageable pageable);
}