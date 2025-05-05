package com.gallery.photos.controller;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gallery.photos.modelo.ImageDownload;

public interface ImageDownloadRepository extends JpaRepository<ImageDownload, Long> {
   @Query("SELECT COUNT(d) FROM ImageDownload d WHERE d.image.id = :imageId")
    Long countDownloadsByImageId(@Param("imageId") Long imageId);
}
