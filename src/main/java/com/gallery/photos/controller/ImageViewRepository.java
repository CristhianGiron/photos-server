package com.gallery.photos.controller;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gallery.photos.modelo.ImageView;

public interface ImageViewRepository extends JpaRepository<ImageView, Long> {
    @Query("SELECT COUNT(v) FROM ImageView v WHERE v.image.id = :imageId")
    long countViewsByImageId(@Param("imageId") Long imageId);
}
