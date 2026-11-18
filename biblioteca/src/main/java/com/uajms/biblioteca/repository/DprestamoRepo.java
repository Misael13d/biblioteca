package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.DprestamoE;
import com.uajms.biblioteca.model.DprestamoId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DprestamoRepo extends JpaRepository<DprestamoE, DprestamoId> {

    // Buscar todos los detalles de un préstamo en específico
    List<DprestamoE> findByPrestamo_Codp(Integer codp);
}