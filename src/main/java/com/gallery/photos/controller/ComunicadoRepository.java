package com.gallery.photos.controller;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gallery.photos.modelo.Comunicado;

public interface ComunicadoRepository extends JpaRepository<Comunicado, String> {
    
    List<Comunicado> findByEnviadoFalse();
}


