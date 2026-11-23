package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.MdevolE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MdevolRepo extends JpaRepository<MdevolE, Integer> {

    @Query("SELECT COALESCE(MAX(m.codd), 0) FROM MdevolE m")
    Integer findMaxCodd();

    @Query("SELECT m FROM MdevolE m WHERE " +
            "(:filtro IS NULL OR LOWER(m.prestamo.datos.persona.nombre) LIKE :filtro OR LOWER(m.prestamo.datos.persona.ap) LIKE :filtro) AND " +
            "(:estado IS NULL OR m.estado = :estado) AND " +
            "(:fini IS NULL OR m.fecha >= :fini) AND " +
            "(:ffin IS NULL OR m.fecha <= :ffin)")
    Page<MdevolE> buscarConFiltros(
            @Param("filtro") String filtro,
            @Param("fini") java.time.LocalDate fini,
            @Param("ffin") java.time.LocalDate ffin,
            @Param("estado") Integer estado,
            Pageable pageable);
}