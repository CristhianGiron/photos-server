package com.gallery.photos.modelo;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "image_view")
public class ImageView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime viewedAt = LocalDateTime.now();

    // Usuario autenticado (puede ser null)
    @ManyToOne
    @JoinColumn(name = "id_cuenta", nullable = true)
    private Cuenta cuenta;

    @ManyToOne
    @JoinColumn(name = "id_image", nullable = false)
    private Image image;

    // Opcionales para vistas anónimas
    private String ipAddress;      // para tracking básico
    private String userAgent;      // opcional para analizar dispositivos
    private String sessionId;      // útil si quieres controlar duplicados en sesiones anónimas
}
