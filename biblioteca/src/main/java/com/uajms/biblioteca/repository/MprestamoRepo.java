package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.MprestamoE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MprestamoRepo extends JpaRepository<MprestamoE, Integer> {

    // Obtener el último código para autogenerar el siguiente
    @Query("SELECT COALESCE(MAX(m.codp), 0) FROM MprestamoE m")
    Integer findMaxCodp();

    // Consulta dinámica para la lista de préstamos con filtros
    @Query("SELECT m FROM MprestamoE m WHERE " +
            "(:codp IS NULL OR m.codp = :codp) AND " +
            "(:estado IS NULL OR m.estado = :estado) AND " +
            "(:fini IS NULL OR m.fecha >= :fini) AND " +
            "(:ffin IS NULL OR m.fecha <= :ffin) AND " +
            "(:filtro IS NULL OR LOWER(m.datos.persona.nombre) LIKE :filtro OR LOWER(m.datos.persona.ap) LIKE :filtro)")
    Page<MprestamoE> buscarConFiltros(
            @Param("filtro") String filtro,
            @Param("codp") Integer codp,
            @Param("fini") java.time.LocalDate fini,
            @Param("ffin") java.time.LocalDate ffin,
            @Param("estado") Integer estado,
            Pageable pageable);

    List<MprestamoE> findByDatos_CiOrderByCodpDesc(Integer ci);
}