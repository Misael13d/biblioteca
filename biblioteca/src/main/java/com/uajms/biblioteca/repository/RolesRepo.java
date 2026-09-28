package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.RolesE;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolesRepo extends JpaRepository<RolesE, Integer> {

    List<RolesE> findByEstado(Integer estado);
}
