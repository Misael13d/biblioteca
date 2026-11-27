package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.PersonasE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonasRepo extends JpaRepository<PersonasE, Integer> {

    @Query("SELECT COALESCE(MAX(p.codper), 0) FROM PersonasE p")
    Integer findMaxCodper();

    // busqueda solo por texto nombre, ap, am
    Page<PersonasE> findByNombreContainingIgnoreCaseOrApContainingIgnoreCaseOrAmContainingIgnoreCase(
            String nombre, String ap, String am, Pageable pageable);

    // busqueda por tipo y estado
    Page<PersonasE> findByTipoperAndEstado(String tipoper, Integer estado, Pageable pageable);

    // busqueda solo por tipo
    Page<PersonasE> findByTipoper(String tipoper, Pageable pageable);

    // busqueda solo por estado
    Page<PersonasE> findByEstado(Integer estado, Pageable pageable);

    // prestatarios habilitados: público (P) y administrativo (A)
    @Query("SELECT p FROM PersonasE p WHERE p.estado = 1 AND p.tipoper IN ('P','A') ORDER BY p.nombre, p.ap, p.am")
    java.util.List<PersonasE> findPrestatariosActivos();

    // busqueda combinada texto  tipo  estado
    @Query("SELECT p FROM PersonasE p " +
            "WHERE (LOWER(p.nombre) LIKE :patron OR LOWER(p.ap) LIKE :patron OR LOWER(p.am) LIKE :patron) " +
            "AND p.tipoper = :tipoper " +
            "AND p.estado = :estado")

    Page<PersonasE> buscarConFiltros(
            @Param("patron") String patron,
            @Param("tipoper") String tipoper,
            @Param("estado") Integer estado,
            Pageable pageable);

    // busqueda texto + tipo
    @Query("SELECT p FROM PersonasE p " +
            "WHERE (LOWER(p.nombre) LIKE :patron OR LOWER(p.ap) LIKE :patron OR LOWER(p.am) LIKE :patron) " +
            "AND p.tipoper = :tipoper")
    Page<PersonasE> buscarPorTextoYTipo(
            @Param("patron") String patron,
            @Param("tipoper") String tipoper,
            Pageable pageable);

    // busqueda texto + estado
    @Query("SELECT p FROM PersonasE p " +
            "WHERE (LOWER(p.nombre) LIKE :patron OR LOWER(p.ap) LIKE :patron OR LOWER(p.am) LIKE :patron) " +
            "AND p.estado = :estado")
    Page<PersonasE> buscarPorTextoYEstado(
            @Param("patron") String patron,
            @Param("estado") Integer estado,
            Pageable pageable);
}

