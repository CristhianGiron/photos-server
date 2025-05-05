package com.gallery.photos.modelo;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetadataDTO {
    private String author;
    private List<String> tags;
    private int views;
    private int downloads;
    private int likes;
}
