package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.UsuariosE;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuariosRepo extends JpaRepository<UsuariosE, String> {

    Optional<UsuariosE> findByLogin(String login);

    boolean existsByLogin(String login);

    Optional<UsuariosE> findByPersona_Codper(Integer codper);
}
