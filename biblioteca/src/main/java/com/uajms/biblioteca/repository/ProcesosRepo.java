package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.ProcesosE;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcesosRepo extends JpaRepository<ProcesosE, Integer> {
}