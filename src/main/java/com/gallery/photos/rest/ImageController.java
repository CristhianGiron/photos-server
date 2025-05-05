package com.gallery.photos.rest;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.gallery.photos.Dto.ImageResponse;
import com.gallery.photos.Dto.ImageUploadRequest;
import com.gallery.photos.Services.ImageService;
import com.gallery.photos.modelo.Image;
import com.gallery.photos.modelo.Message;

@RestController
@RequestMapping("/api/v1/")
public class ImageController {

    @Autowired
    private ImageService imageService;

    @PostMapping(value = "upload/image")
    public ResponseEntity<ImageResponse> uploadImage(
            @RequestPart("file") MultipartFile file,
            @RequestPart("data") ImageUploadRequest imageData) {
        System.out.println("Datos recibidos: " + imageData.toString());
        System.out.println("Datos recibidos1: " + file.getOriginalFilename());
        try {
            Image image = imageService.saveImage(file, imageData);
            ImageResponse response = imageService.mapToDTO(image);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            System.out.println("Error" + e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    // Método para obtener imágenes paginadas


    @GetMapping("/images")
    public ResponseEntity<Page<ImageResponse>> getImages(
        @RequestParam(required = false) String q,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "12") int perPage
    ) {
        Page<ImageResponse> result = imageService.getPaginatedImages(q, page, perPage);
    
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(result);
    }
    

    @GetMapping("images/features")
    public ResponseEntity<List<ImageResponse>> getTopQualityImages() {
        List<ImageResponse> images = imageService.getTopQualityImages();
        return ResponseEntity.ok(images);
    }

    @GetMapping("images/featured")
    public ResponseEntity<ImageResponse> getFeaturedImage() {
        ImageResponse featured = imageService.getFeaturedImageOfTheMonth();
        return featured != null ? ResponseEntity.ok(featured) : ResponseEntity.noContent().build();
    }

    @GetMapping("images/{external_id}")
    public ResponseEntity<byte[]> getImage(@PathVariable String external_id) {
        return imageService.getProfileImage(external_id);
    }

    // Obtiene todos los mensajes activos
    @GetMapping("messaje/all")
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(imageService.getAllActiveMessages());
    }

    // Obtiene el mensaje decorativo del mes
    @GetMapping("messaje/monthly")
    public ResponseEntity<Message> getMessageOfTheMonth() {
        Message message = imageService.getMessageOfTheMonth();
        if (message != null) {
            return ResponseEntity.ok(message);
        } else {
            return ResponseEntity.noContent().build();
        }
    }
}
