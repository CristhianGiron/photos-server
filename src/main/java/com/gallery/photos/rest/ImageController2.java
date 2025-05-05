package com.gallery.photos.rest;

import com.gallery.photos.controller.ImageRepository;
import com.gallery.photos.modelo.Image;
import com.gallery.photos.modelo.MetadataDTO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.apache.commons.imaging.ImageInfo;
import org.apache.commons.imaging.ImageReadException;
import org.apache.commons.imaging.Imaging;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/*
@RestController
@RequestMapping("/api/v1")
public class ImageController {

    @Autowired
    private ImageRepository imageRepository;

    // Subir una imagen sin asociarla a una persona
    @PostMapping("/upload")
    public ResponseEntity<String> uploadImage(@RequestParam("file") MultipartFile file, @RequestPart("metadata") MetadataDTO metadata) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El archivo no puede estar vacío.");
            }
            System.out.println("Método recibido: POST"); //Verifica si esto se imprime
            // Leer bytes de la imagen
            byte[] imageData = file.getBytes();
            ByteArrayInputStream inputStream = new ByteArrayInputStream(imageData);
            int width = 0;
            int height = 0;
            long size = file.getSize();
            try {
                // Obtener metadatos con Apache Commons Imaging
                ImageInfo imageInfo = Imaging.getImageInfo(inputStream, file.getOriginalFilename());
                width = imageInfo.getWidth();
                height = imageInfo.getHeight();
            } catch (ImageReadException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error al leer los metadatos de la imagen.");
            }
            Image image = new Image();
            image.setFilename(file.getOriginalFilename());
            image.setContentType(file.getContentType());
            image.setData(file.getBytes());
            image.setExternal_id(UUID.randomUUID().toString()); // Genera un nuevo UUID aquí
            image.setWidth(width);
            image.setHeight(height);
            image.setSize(size);
            image.setAuthor(metadata.getAuthor());
            image.setTags(String.join(",", metadata.getTags())); // Guardar tags como texto separado por comas
            image.setViews(metadata.getViews());
            image.setLikes(metadata.getLikes());
            image.setDownloads(metadata.getDownloads());
            imageRepository.save(image);

            return ResponseEntity.status(HttpStatus.OK).body("Imagen subida con éxito.");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al subir la imagen.");
        }
    }

    
    //Obtener una imagen por ID (numérico o UUID)
    @GetMapping("/images/{identifier}")
    public ResponseEntity<byte[]> getImage(@PathVariable String identifier) {
        Optional<Image> imageOptional;
        // Detectar si el identifier es un número (ID) o un UUID
        if (identifier.matches("\\d+")) {
            Long id = Long.parseLong(identifier);
            imageOptional = imageRepository.findById(id);
        } else {
            imageOptional = imageRepository.findByExternalId(identifier);
        }
        if (imageOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Image image = imageOptional.get();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(image.getContentType()));
        headers.setContentLength(image.getData().length);

        return new ResponseEntity<>(image.getData(), headers, HttpStatus.OK);
    }

    // Eliminar una imagen por ID
    @DeleteMapping("/images/delete/{id}")
    public ResponseEntity<String> deleteImage(@PathVariable String identifier) {
        Optional<Image> imageOptional = imageRepository.findByExternalId(identifier);
        Image image = imageOptional.get();
        if (imageRepository.existsById(image.getId_imagen())) {
            imageRepository.deleteById(image.getId_imagen());
            return ResponseEntity.ok("Imagen eliminada correctamente.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Imagen no encontrada.");
        }
    }

    // Obtener imágenes con paginación
    @GetMapping("/images")
    public ResponseEntity<?> getImages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "24") int per_page) {

        Pageable pageable = PageRequest.of(page - 1, per_page);
        Page<Image> imagePage = imageRepository.findAll(pageable);
//
        List<Object> images = imagePage.getContent().stream()
            .filter(image -> image.getExternal_id() != null)
            .map(image -> new Object() {
                public final String src = "http://localhost:8080/api/v1/images/" + image.getExternal_id();
                public final String title = image.getFilename();
                public final int width = image.getWidth();
                public final int height = image.getHeight();
                public final long size = image.getSize();
                public final int views = image.getViews();
                public final int likes = image.getLikes();
                public final int downloads = image.getDownloads();
;               public final String author = image.getAuthor();
                public final List<String> tags = image.getTags() != null 
                    ? Arrays.asList(image.getTags().split(",")) 
                    : new ArrayList<>();
                public final LocalDateTime createdAt = image.getCreatedAt();
                public final LocalDateTime updatedAt = image.getUpdatedAt();

            })
            .collect(Collectors.toList());
        return ResponseEntity.ok(new Object() {
            public final int total = (int) imageRepository.count();
            public final int totalHits = (int) imagePage.getTotalElements();
            public final List<Object> hits = images;
        });
    }

     //Obtener imágenes destacadas
     @GetMapping("/images/features")
     public ResponseEntity<?> getFeatures() {
 
         List<Image> imagePage = imageRepository.findAll();
 //
         List<Object> images = imagePage.stream()
             .filter(image -> image.getExternal_id() != null).sorted((img1,img2)->Long.compare(img2.getSize(),img1.getSize())).limit(6)
             .map(image -> new Object() {
                 public final String src = "http://localhost:8080/api/v1/images/" + image.getExternal_id();
                 public final String title = image.getFilename();
                 public final int width = image.getWidth();
                 public final int height = image.getHeight();
                 public final long size = image.getSize();
                 public final int views = image.getViews();
                 public final int likes = image.getLikes();
                 public final int downloads = image.getDownloads();
 ;               public final String author = image.getAuthor();
                 public final List<String> tags = image.getTags() != null 
                     ? Arrays.asList(image.getTags().split(",")) 
                     : new ArrayList<>();
                 public final LocalDateTime createdAt = image.getCreatedAt();
                 public final LocalDateTime updatedAt = image.getUpdatedAt();
 
             })
             .collect(Collectors.toList());
         return ResponseEntity.ok(new Object() {
             public final List<Object> hits = images;
         });
     }
    

    @PatchMapping("/images/{identifier}/stats")
    public ResponseEntity<String> updateImageStats(
            @PathVariable String identifier,
            @RequestParam(required = false) Integer views,
            @RequestParam(required = false) Integer likes,
            @RequestParam(required = false) Integer downloads) {
        
        Optional<Image> imageOptional;
        
        // Detectar si el identifier es un número (ID) o un UUID
        if (identifier.matches("\\d+")) {
            Long id = Long.parseLong(identifier);
            imageOptional = imageRepository.findById(id);
        } else {
            imageOptional = imageRepository.findByExternalId(identifier);
        }

        if (imageOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Imagen no encontrada.");
        }

        Image image = imageOptional.get();

        // Solo actualiza los campos si se envían en la solicitud
        if (views != null) image.setViews(views);
        if (likes != null) image.setLikes(likes);
        if (downloads != null) image.setDownloads(downloads);

        imageRepository.save(image);

        return ResponseEntity.ok("Estadísticas de la imagen actualizadas.");
    }


}*/
