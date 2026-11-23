package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.DdevolE;
import com.uajms.biblioteca.model.DdevolId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DdevolRepo extends JpaRepository<DdevolE, DdevolId> {
    List<DdevolE> findByDevolucion_Codd(Integer codd);
}