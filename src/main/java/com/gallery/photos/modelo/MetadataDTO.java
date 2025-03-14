package com.gallery.photos.modelo;

import java.util.List;

public class MetadataDTO {
    private String author;
    private List<String> tags;

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
