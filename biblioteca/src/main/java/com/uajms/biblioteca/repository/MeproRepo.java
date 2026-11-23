package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.MeproE;
import com.uajms.biblioteca.model.MeproId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeproRepo extends JpaRepository<MeproE, MeproId> {

    List<MeproE> findByMenu_Codm(Integer codm);
    boolean existsByMenu_CodmAndProceso_Codp(Integer codm, Integer codp);
}