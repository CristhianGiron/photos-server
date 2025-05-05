package com.gallery.photos.controller;
import com.gallery.photos.modelo.Persona;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonaRepository extends JpaRepository<Persona, Long> {
        @Query("SELECT i FROM Persona i WHERE i.external_id = :externalId")
        Optional<Persona> findByExternalId(@Param("externalId") String externalId);
        @Query("SELECT p FROM Persona p ORDER BY p.id_persona ASC")
        Optional<Persona> findTopByOrderByidAsc();  // Asegúrate de que 'id_persona' se usa aquí
}
