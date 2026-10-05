package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.TelefonosE;
import com.uajms.biblioteca.model.TelefonosId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TelefonosRepo extends JpaRepository<TelefonosE, TelefonosId> {

    List<TelefonosE> findByPersona_Codper(Integer codper);

    void deleteByPersona_Codper(Integer codper);
}