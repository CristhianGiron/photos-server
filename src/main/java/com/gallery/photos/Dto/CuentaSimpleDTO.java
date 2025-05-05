package com.gallery.photos.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CuentaSimpleDTO {
    private Long id;
    private String email;
    private String external_id;
    private String name;
    private String imageUrl;

    // Getters y Setters
}