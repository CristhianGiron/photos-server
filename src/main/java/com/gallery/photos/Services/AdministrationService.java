package com.gallery.photos.Services;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gallery.photos.Dto.CategoryDTO;
import com.gallery.photos.Dto.LicenseDTO;
import com.gallery.photos.Dto.TagDTO;
import com.gallery.photos.controller.CategoryRepository;
import com.gallery.photos.controller.LicenseRepository;
import com.gallery.photos.controller.TagRepository;
import com.gallery.photos.modelo.Category;
import com.gallery.photos.modelo.License;
import com.gallery.photos.modelo.Tag;

@Service
public class AdministrationService {
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private LicenseRepository licenseRepository;

    @Autowired
    private TagRepository tagRepository;

    // Método para mapear la entidad Image a DTO
    public CategoryDTO mapToDTOCategory(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        return dto;
    }

    public LicenseDTO mapToDTOLicence(License license) {
        LicenseDTO dto = new LicenseDTO();
        dto.setId(license.getId());
        dto.setName(license.getName());
        dto.setUrl(license.getUrl());
        return dto;
    }

    public TagDTO mapToDTOTag(Tag license) {
        TagDTO dto = new TagDTO();
        dto.setId(license.getId());
        dto.setName(license.getName());
        return dto;
    }

    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::mapToDTOCategory)
                .collect(Collectors.toList());
    }

    public List<LicenseDTO> getAllLicences() {
        return licenseRepository.findAll()
                .stream()
                .map(this::mapToDTOLicence)
                .collect(Collectors.toList());
    }

    public List<TagDTO> getAllTags() {
        return tagRepository.findAll()
                .stream()
                .map(this::mapToDTOTag)
                .collect(Collectors.toList());
    }

    public boolean setCategories(CategoryDTO dto) {
        Optional<Category> optional = categoryRepository.findByName(dto.getName());

        Category category;
        boolean esNuevo = false;
        if (optional.isPresent()) {
            // Actualizar categoría existente
            category = optional.get();
            // Si solo quieres cambiar la descripción en un futuro, puedes agregar campos
            // aquí
        } else {
            esNuevo = true;
            // Crear nueva
            category = new Category();
            category.setName(dto.getName());
        }

        categoryRepository.save(category);
        return esNuevo;
    }

    public boolean setLicenses(LicenseDTO dto) {
        Optional<License> optional = licenseRepository.findByName(dto.getName());

        License license;
        boolean esNuevo = false;
        if (optional.isPresent()) {
            license = optional.get();
        } else {
            esNuevo=true;
            license = new License();
            license.setName(dto.getName());
        }

        license.setDescription(dto.getDescription());
        license.setUrl(dto.getUrl());

        licenseRepository.save(license);
        return esNuevo;
    }

    public boolean setTags(TagDTO dto) {
        Optional<Tag> optional = tagRepository.findByName(dto.getName());

        Tag tag;
        boolean esNuevo = false;
        if (optional.isPresent()) {
            tag = optional.get();
        } else {
            esNuevo=true;
            tag = new Tag();
            tag.setName(dto.getName());
        }

        tagRepository.save(tag);
        return esNuevo;
    }

}
