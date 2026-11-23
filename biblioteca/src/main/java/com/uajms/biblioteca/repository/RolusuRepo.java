package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.RolusuE;
import com.uajms.biblioteca.model.RolusuId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolusuRepo extends JpaRepository<RolusuE, RolusuId> {

    List<RolusuE> findByUsuario_Login(String login);
    boolean existsByUsuario_LoginAndRol_Codr(String login, Integer codr);
}