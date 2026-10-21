package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.TipotexE;
import com.uajms.biblioteca.model.TipotexId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipotexRepo extends JpaRepository<TipotexE, TipotexId> {

    List<TipotexE> findByTexto_Codt(Integer codt);
}