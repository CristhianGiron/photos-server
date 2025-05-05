package com.gallery.photos.Dto;

import java.util.Set;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImageUploadRequest {
    private String title;
    private String description;
    private Long cuentaId = 1L;
    private Integer licenseId;
    private Set<Integer> tagIds;
    private Set<Integer> categoryIds;


    @Override
public String toString() {
    return "ImageUploadRequest{" +
            "title='" + title + '\'' +
            ", description='" + description + '\'' +
            ", cuentaId=" + cuentaId +
            ", licenseId=" + licenseId +
            ", tagIds=" + tagIds +
            ", categoryIds=" + categoryIds +
            '}';
}

    // Getters y Setters
}

