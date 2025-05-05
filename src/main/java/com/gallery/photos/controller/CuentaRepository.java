package com.gallery.photos.controller;

import com.gallery.photos.modelo.Cuenta;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;



public interface CuentaRepository extends CrudRepository<Cuenta, Integer> {

    @Query("SELECT c FROM Cuenta c WHERE c.externalId = ?1")
    Optional<Cuenta> findByExternalId(String externalId);

    @Query("SELECT c FROM Cuenta c WHERE c.email = ?1")
    Cuenta findByEmail(String email);

    @Query("SELECT c FROM Cuenta c WHERE c.externalId IN ?1")
    List<Cuenta> findAllByExternalIdIn(List<String> externalIds);
    List<Cuenta> findAll();

}


