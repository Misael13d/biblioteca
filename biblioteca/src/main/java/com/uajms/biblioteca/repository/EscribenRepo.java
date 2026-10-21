package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.EscribenE;
import com.uajms.biblioteca.model.EscribenId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EscribenRepo extends JpaRepository<EscribenE, EscribenId> {

    List<EscribenE> findByTexto_Codt(Integer codt);
}