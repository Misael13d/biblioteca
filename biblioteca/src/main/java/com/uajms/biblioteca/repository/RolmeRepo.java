package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.RolmeE;
import com.uajms.biblioteca.model.RolmeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolmeRepo extends JpaRepository<RolmeE, RolmeId> {

    List<RolmeE> findByRol_Codr(Integer codr);
    boolean existsByRol_CodrAndMenu_Codm(Integer codr, Integer codm);
}
