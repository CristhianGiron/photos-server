package com.gallery.photos.controller;
import com.gallery.photos.modelo.Image;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ImageRepository extends JpaRepository<Image, Long>, JpaSpecificationExecutor<Image> {
    @Query("SELECT i FROM Image i WHERE i.external_id = :externalId")
    Optional<Image> findByExternalId(@Param("externalId") String externalId);
}
