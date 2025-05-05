package com.gallery.photos.rest;

import java.util.List;

import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gallery.photos.Dto.CategoryDTO;
import com.gallery.photos.Dto.ComunicadoDTO;
import com.gallery.photos.Dto.LicenseDTO;
import com.gallery.photos.Dto.NotificationResponse;
import com.gallery.photos.Dto.TagDTO;
import com.gallery.photos.Services.AdministrationService;
import com.gallery.photos.Services.ComunicadoService;
import com.gallery.photos.Services.NotificationService;

@RestController
@RequestMapping("/api/v1")
public class AdministrationController {

    @Autowired
    AdministrationService administrationService;
    @Autowired
    private NotificationService notificacionService;

    @GetMapping("/categories")
    public ResponseEntity<?> getCategory() {

        return ResponseEntity.ok(administrationService.getAllCategories());
    }

    @GetMapping("/licences")
    public ResponseEntity<?> getLicence() {
        return ResponseEntity.ok(administrationService.getAllLicences());
    }

    @GetMapping("/tags")
    public ResponseEntity<?> getTag() {
        return ResponseEntity.ok(administrationService.getAllTags());
    }

    @Autowired
    private ComunicadoService comunicadoService;

    @PostMapping("/comunicados")
    public ResponseEntity<?> crearComunicado(@RequestBody ComunicadoDTO dto) {

        comunicadoService.crearComunicado(dto);
        return ResponseEntity.ok("Comunicado creado.");
    }

    @GetMapping("/notificaciones")
    public ResponseEntity<NotificationResponse> getNotificaciones() {
        return ResponseEntity.ok(notificacionService.obtenerNotificaciones());
    }

    @DeleteMapping("/notificaciones/{id}")
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/notificaciones/{id}/archivar")
    public ResponseEntity<Void> archivarNotificacion(@PathVariable Long id) {
        notificacionService.archivarNotificacion(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/notificaciones/{id}/leida")
    public ResponseEntity<Void> marcarLeida(@PathVariable Long id) {
        System.out.println("////////////////////////////////////////");
        System.out.println(id);
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/notificaciones/leer/{id}")
    public ResponseEntity<?> marcarComoLeida(@PathVariable Long id) {
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/category/upload")
    public ResponseEntity<String> crearCategoria(@RequestBody CategoryDTO dto) {
        boolean creado = administrationService.setCategories(dto);
        if (creado) {
            return ResponseEntity.status(HttpStatus.CREATED).body("Categoría creada exitosamente.");
        } else {
            return ResponseEntity.ok("Categoría actualizada exitosamente.");
        }
    }

    @PostMapping("/license/upload")
    public ResponseEntity<String> crearLicencia(@RequestBody LicenseDTO dto) {
        boolean creado = administrationService.setLicenses(dto);
        if (creado) {
            return ResponseEntity.status(HttpStatus.CREATED).body("Categoría creada exitosamente.");
        } else {
            return ResponseEntity.ok("Licencia actualizada exitosamente.");
        }
    }

    @PostMapping("/tag/upload")
    public ResponseEntity<String> crearTag(@RequestBody TagDTO dto) {
        boolean creado = administrationService.setTags(dto);
        if (creado) {
            return ResponseEntity.status(HttpStatus.CREATED).body("Tag creado exitosamente.");
        } else {
            return ResponseEntity.ok("Tag actualizado exitosamente.");
        }
    }
}