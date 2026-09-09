package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.PersonasE;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonasRepo extends JpaRepository<PersonasE, Integer> {
}
