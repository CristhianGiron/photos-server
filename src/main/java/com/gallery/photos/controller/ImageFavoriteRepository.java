package com.gallery.photos.controller;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.modelo.Image;
import com.gallery.photos.modelo.ImageFavorite;

public interface ImageFavoriteRepository extends JpaRepository<ImageFavorite, Long> {
    @Query("SELECT COUNT(f) FROM ImageFavorite f WHERE f.image.id = :imageId")
    long countFavoritesByImageId(@Param("imageId") Long imageId);
    boolean existsByCuentaAndImage(Cuenta cuenta, Image image);
    Optional<ImageFavorite> findByCuentaAndImage(Cuenta cuenta, Image image);
}
