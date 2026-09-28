package com.uajms.biblioteca.repository;

import com.uajms.biblioteca.model.MenusE;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenusRepo extends JpaRepository<MenusE, Integer> {

    List<MenusE> findByEstado(Integer estado);
}