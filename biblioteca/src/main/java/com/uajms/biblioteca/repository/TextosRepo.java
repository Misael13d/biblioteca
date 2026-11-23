package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.TextosE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TextosRepo extends JpaRepository<TextosE, Integer> {

    @Query("SELECT COALESCE(MAX(t.codt), 0) FROM TextosE t")
    Integer findMaxCodt();

    // filtros combinables titulo area editorial estado
    @Query("SELECT t FROM TextosE t WHERE " +
            "(CAST(:patron AS string) IS NULL OR LOWER(t.titulo) LIKE :patron) AND " +
            "(CAST(:coda AS integer) IS NULL OR t.area.coda = :coda) AND " +
            "(CAST(:code AS integer) IS NULL OR t.editorial.code = :code) AND " +
            "(CAST(:codtipo AS integer) IS NULL OR t.codt IN (SELECT tt.texto.codt FROM TipotexE tt WHERE tt.tipo.codtipo = :codtipo)) AND " +
            "(CAST(:estado AS integer) IS NULL OR t.estado = :estado)")
    Page<TextosE> buscarConFiltros(
            @Param("patron") String patron,
            @Param("coda") Integer coda,
            @Param("code") Integer code,
            @Param("codtipo") Integer codtipo,
            @Param("estado") Integer estado,
            Pageable pageable);

    @Query("SELECT t FROM TextosE t WHERE " +
            "(:titulo IS NULL OR LOWER(t.titulo) LIKE :titulo) AND " +
            "(:coda IS NULL OR t.area.coda = :coda) AND " +
            "(:code IS NULL OR t.editorial.code = :code) AND " +
            "(:codtipo IS NULL OR t.codt IN (SELECT tt.texto.codt FROM TipotexE tt WHERE tt.tipo.codtipo = :codtipo)) AND " +
            "(:autor IS NULL OR t.codt IN (SELECT e.texto.codt FROM EscribenE e WHERE LOWER(e.autor.nombre) LIKE :autor OR LOWER(e.autor.ap) LIKE :autor))")
    List<TextosE> buscarAvanzada(
            @Param("titulo") String titulo,
            @Param("autor") String autor,
            @Param("coda") Integer coda,
            @Param("code") Integer code,
            @Param("codtipo") Integer codtipo);
}