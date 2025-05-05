package com.gallery.photos.controller;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gallery.photos.modelo.Collection;

public interface CollectionRepository extends JpaRepository<Collection, Long> {

    @Query("SELECT c FROM Collection c WHERE c.cuenta.id_cuenta = :cuentaId")
    List<Collection> findByCuentaId(@Param("cuentaId") Long cuentaId);
}



