package com.gallery.photos.controller;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gallery.photos.modelo.License;

public interface LicenseRepository extends JpaRepository<License, Integer> {
    boolean existsByName(String name); // útil si no quieres duplicados
    Optional<License> findByName(String name);

}

