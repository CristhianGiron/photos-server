package com.gallery.photos.Dto;

import java.time.LocalDateTime;
import java.util.Set;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImageResponse {
    private Long id;
    private String title;
    private String description;
    private String filename;
    private String contentType;
    private long size;
    private long width;
    private long heigth;
    private String externalId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String url;
    private CuentaSimpleDTO cuenta;
    private LicenseDTO license;
    private Set<TagDTO> tags;
    private Set<CategoryDTO> categories;

    // Getters y Setters
}

