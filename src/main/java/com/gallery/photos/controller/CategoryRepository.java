package com.gallery.photos.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gallery.photos.modelo.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findByNameContainingIgnoreCase(String name);
    boolean existsByName(String name); // útil si no quieres duplicados
    Optional<Category> findByName(String name);

}
