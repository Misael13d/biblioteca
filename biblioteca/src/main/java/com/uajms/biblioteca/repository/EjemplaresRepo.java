package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.EjemplaresE;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EjemplaresRepo extends JpaRepository<EjemplaresE, Integer> {

    // listar ejemplares de un texto con filtro de estado
    Page<EjemplaresE> findByTexto_CodtAndEstado(Integer codt, Integer estado, Pageable pageable);

    // listar todos los ejemplares de un texto sin filtro
    Page<EjemplaresE> findByTexto_Codt(Integer codt, Pageable pageable);

    // verificar si existe el codinv en algun texto
    boolean existsById(Integer codinv);
}