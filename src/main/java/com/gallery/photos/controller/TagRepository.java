package com.gallery.photos.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gallery.photos.modelo.Tag;

public interface TagRepository extends JpaRepository<Tag, Integer> {
    List<Tag> findByNameContainingIgnoreCase(String name);
    boolean existsByName(String name); // útil si no quieres duplicados
    Optional<Tag> findByName(String name);

}
