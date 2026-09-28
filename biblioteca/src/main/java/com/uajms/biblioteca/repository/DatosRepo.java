package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.DatosE;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DatosRepo extends JpaRepository<DatosE, Integer> {

    Optional<DatosE> findByPersona_Codper(Integer codper);
}