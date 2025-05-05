package com.gallery.photos.rest;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gallery.photos.Services.ImageInteractionService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/image-interactions")
public class ImageInteractionController {

    @Autowired
    private ImageInteractionService interactionService;

    @PostMapping("/download/{imageId}")
    public ResponseEntity<?> recordDownload(@PathVariable String imageId) {
        interactionService.saveDownload(imageId);
        return ResponseEntity.ok("Download recorded");
    }

    @PostMapping("/favorite/{imageId}")
    public ResponseEntity<?> recordFavorite(@PathVariable String imageId) {
        interactionService.saveFavorite(imageId);
        return ResponseEntity.ok("Favorite recorded");
    }

    @PostMapping("/like/{imageId}")
    public ResponseEntity<?> recordLike(@PathVariable String imageId) {
        interactionService.saveLike(imageId);
        return ResponseEntity.ok("Like recorded");
    }

    @GetMapping("/like/{externalId}/exists")
    public ResponseEntity<?> hasLikedImage(@PathVariable String externalId) {
        boolean exists = interactionService.hasUserLikedImage(externalId);
        return ResponseEntity.ok(exists);
    }

    @PostMapping("/view/{imageId}")
    public ResponseEntity<?> recordView(@PathVariable String imageId, HttpServletRequest request) {
        interactionService.saveView(imageId, request);
        return ResponseEntity.ok("View recorded");
    }
    
    

    @DeleteMapping("/like/{imageId}")
    public ResponseEntity<?> removeLike(@PathVariable String imageId) {
        interactionService.removeLike(imageId);
        return ResponseEntity.ok("Like eliminado");
    }

    @DeleteMapping("/remove_favorite/{imageId}")
    public ResponseEntity<?> removeFavorite(@PathVariable String imageId) {
        interactionService.removeFavorite(imageId);
        return ResponseEntity.ok("Favorite eliminado");
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Long>> getImageStats(@PathVariable String id) {
        return ResponseEntity.ok(interactionService.getStatsForImage(id));
    }
}
