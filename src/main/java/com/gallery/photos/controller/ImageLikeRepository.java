package com.gallery.photos.controller;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.modelo.Image;
import com.gallery.photos.modelo.ImageLike;

public interface ImageLikeRepository extends JpaRepository<ImageLike, Long> {
    @Query("SELECT COUNT(l) FROM ImageLike l WHERE l.image.id = :imageId")
    long countLikesByImageId(@Param("imageId") Long imageId);
    boolean existsByCuentaAndImage(Cuenta cuenta, Image image);
    Optional<ImageLike> findByCuentaAndImage(Cuenta cuenta, Image image);

}