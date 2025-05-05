package com.gallery.photos.Services;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.imaging.ImageInfo;
import org.apache.commons.imaging.ImageReadException;
import org.apache.commons.imaging.Imaging;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.gallery.photos.Dto.CategoryDTO;
import com.gallery.photos.Dto.CuentaSimpleDTO;
import com.gallery.photos.Dto.ImageResponse;
import com.gallery.photos.Dto.ImageUploadRequest;
import com.gallery.photos.Dto.LicenseDTO;
import com.gallery.photos.Dto.TagDTO;
import com.gallery.photos.controller.CategoryRepository;
import com.gallery.photos.controller.CuentaRepository;
import com.gallery.photos.controller.ImageRepository;
import com.gallery.photos.controller.LicenseRepository;
import com.gallery.photos.controller.MessageRepository;
import com.gallery.photos.controller.TagRepository;
import com.gallery.photos.modelo.Category;
import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.modelo.Image;
import com.gallery.photos.modelo.License;
import com.gallery.photos.modelo.Message;
import com.gallery.photos.modelo.Persona;
import com.gallery.photos.modelo.Tag;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

@Service
public class ImageService {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private LicenseRepository licenseRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MessageRepository messageRepository;

    // Método para guardar una nueva imagen
    public Image saveImage(MultipartFile file, ImageUploadRequest request) throws IOException {
        Image image = new Image();
        System.out.println("ffDatos recibidos: " + request.toString());
        System.out.println("ffDatos recibidos1: " + file.getOriginalFilename());
        image.setTitle(request.getTitle());
        image.setDescription(request.getDescription());
        image.setFilename(file.getOriginalFilename());
        image.setContentType(file.getContentType());
        image.setData(file.getBytes());
        image.setSize(file.getSize());

        byte[] imageData = file.getBytes();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageData);
        int width = 0;
        int height = 0;
        try {
            // Obtener metadatos con Apache Commons Imaging
            ImageInfo imageInfo = Imaging.getImageInfo(inputStream, file.getOriginalFilename());
            width = imageInfo.getWidth();
            height = imageInfo.getHeight();
        } catch (ImageReadException e) {
            // Manejar el error y lanzar una excepción o manejar de otro modo
            throw new RuntimeException("Error al leer los metadatos de la imagen.", e);
        }

        // Establecer las dimensiones de la imagen
        image.setWidth(width);
        image.setHeight(height);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        // Relación con cuenta
        Cuenta cuenta = cuentaRepository.findByEmail(email);
        image.setCuenta(cuenta);

        // Relación con licencia
        if (request.getLicenseId() != null) {
            License license = licenseRepository.findById(request.getLicenseId())
                    .orElseThrow(() -> new RuntimeException("Licencia no encontrada"));
            image.setLicense(license);
        }

        // Tags
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            Set<Tag> tags = new HashSet<>(tagRepository.findAllById(request.getTagIds()));
            image.setTags(tags);
        }

        // Categorías
        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            List<Category> categoryList = categoryRepository.findAllById(request.getCategoryIds());
            Set<Category> categories = new HashSet<>(categoryList);
            image.setCategories(categories);
        }

        return imageRepository.save(image);
    }

    // Método para mapear la entidad Image a DTO
    public ImageResponse mapToDTO(Image image) {
        ImageResponse dto = new ImageResponse();
        dto.setId(image.getId_imagen());
        dto.setTitle(image.getTitle());
        dto.setDescription(image.getDescription());
        dto.setFilename(image.getFilename());
        dto.setContentType(image.getContentType());
        dto.setSize(image.getSize());
        dto.setExternalId(image.getExternal_id());
        dto.setCreatedAt(image.getCreatedAt());
        dto.setUpdatedAt(image.getUpdatedAt());
        dto.setHeigth(image.getHeight());
        dto.setWidth(image.getWidth());

        // Generar la URL de la imagen
        dto.setUrl("http://photos-server-production.up.railway.app/api/v1/images/" + image.getExternal_id());

        // Cuenta
        try {
            CuentaSimpleDTO cuentaDTO = new CuentaSimpleDTO();
            cuentaDTO.setId(image.getCuenta().getId_cuenta());
            cuentaDTO.setEmail(image.getCuenta().getEmail());
            cuentaDTO.setName(image.getCuenta().getPersona().getName() + " " + image.getCuenta().getPersona().getLast_name());
            cuentaDTO.setImageUrl("http://photos-server-production.up.railway.app/api/v1/images/"+ image.getCuenta().getPersona().getExternal_id());
            dto.setCuenta(cuentaDTO);
        } catch (Exception e) {
            System.out.println("Error " + e);// TODO: handle exception
        }

        // License
        if (image.getLicense() != null) {
            LicenseDTO licenseDTO = new LicenseDTO();
            licenseDTO.setId(image.getLicense().getId());
            licenseDTO.setName(image.getLicense().getName());
            licenseDTO.setUrl(image.getLicense().getUrl());
            dto.setLicense(licenseDTO);
        }

        // Tags
        if (image.getTags() != null) {
            Set<TagDTO> tagDTOs = image.getTags().stream().map(tag -> {
                TagDTO tagDTO = new TagDTO();
                tagDTO.setId(tag.getId());
                tagDTO.setName(tag.getName());
                return tagDTO;
            }).collect(Collectors.toSet());
            dto.setTags(tagDTOs);
        }

        // Categories
        if (image.getCategories() != null) {
            Set<CategoryDTO> categoryDTOs = image.getCategories().stream().map(cat -> {
                CategoryDTO catDTO = new CategoryDTO();
                catDTO.setId(cat.getId());
                catDTO.setName(cat.getName());
                return catDTO;
            }).collect(Collectors.toSet());
            dto.setCategories(categoryDTOs);
        }

        return dto;
    }

public Page<ImageResponse> getPaginatedImages(String filter, int page, int perPage) {
    Pageable pageable = PageRequest.of(page - 1, perPage);

    // Si no hay filtro, devolvemos todo
    if (filter == null || filter.trim().isEmpty()) {
        return imageRepository.findAll(pageable)
                .map(this::mapToDTO);
    }

    // Caso contrario, filtramos
    Specification<Image> spec = buildGeneralFilterSpec(filter);
    return imageRepository.findAll(spec, pageable)
            .map(this::mapToDTO);
}

private Specification<Image> buildGeneralFilterSpec(String filter) {
    return (root, query, cb) -> {
        String lowerFilter = "%" + filter.toLowerCase() + "%";

        // Joins
        Join<Image, Cuenta> cuentaJoin = root.join("cuenta", JoinType.LEFT);
        Join<Cuenta, Persona> personaJoin = cuentaJoin.join("persona", JoinType.LEFT);
        Join<Image, Category> categoryJoin = root.joinSet("categories", JoinType.LEFT);
        Join<Image, Tag> tagJoin = root.joinSet("tags", JoinType.LEFT);

        return cb.or(
            cb.like(cb.lower(root.get("title")), lowerFilter),
            cb.like(cb.lower(root.get("description")), lowerFilter),
            cb.like(cb.lower(root.get("filename")), lowerFilter),
            cb.like(cb.lower(personaJoin.get("name")), lowerFilter),
            cb.like(cb.lower(personaJoin.get("last_name")), lowerFilter),
            cb.like(cb.lower(categoryJoin.get("name")), lowerFilter),
            cb.like(cb.lower(tagJoin.get("name")), lowerFilter)
        );
    };
}



    // Método para obtener todos los DTOs de imagen
    public List<ImageResponse> getAllImageDTOs() {
        return imageRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Método para obtener solo las imágenes de mayor calidad (por tamaño)
    public List<ImageResponse> getTopQualityImages() {
        return imageRepository.findAll() // Obtiene todas las imágenes
                .stream()
                .map(this::mapToDTO) // Convierte cada imagen a DTO
                .filter(image -> image.getExternalId() != null) // Filtra imágenes que tienen un external_id
                .sorted((img1, img2) -> Long.compare(img2.getSize(), img1.getSize())) // Ordena las imágenes por tamaño
                                                                                      // (descendente)
                .limit(6) // Limita el número de imágenes (en este caso, 6 imágenes de mayor tamaño)
                .collect(Collectors.toList()); // Recoge las imágenes en una lista
    }

    public ImageResponse getFeaturedImageOfTheMonth() {
        List<Image> images = imageRepository.findAll();

        if (images.isEmpty())
            return null;

        // Obtener el mes actual (0 = enero, 11 = diciembre)
        int monthIndex = LocalDate.now().getMonthValue() - 1;

        // Selección cíclica basada en el mes
        Image selected = images.get(monthIndex % images.size());

        // Suponiendo que tienes un método para mapear a DTO
        return mapToDTO(selected);
    }

    

    public List<Message> getAllActiveMessages() {
        return messageRepository.findByActiveTrue();
    }

    public Message getMessageOfTheMonth() {
        List<Message> activeMessages = getAllActiveMessages();
        int index = YearMonth.now().getMonthValue() - 1; // 0-based index
        return activeMessages.isEmpty() ? null : activeMessages.get(index % activeMessages.size());
    }

    // Método para obtener una imagen por su externalId
    public Optional<Image> getImageByExternalId(String externalId) {
        return imageRepository.findByExternalId(externalId);
    }

    // Método para obtener la imagen por su externalId y devolverla como byte[]
    public ResponseEntity<byte[]> getProfileImage(String external_id) {
        Optional<Image> personaOptional = imageRepository.findByExternalId(external_id);

        if (personaOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); // No se encontró el perfil
        }

        Image persona = personaOptional.get();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, persona.getContentType())
                .body(persona.getData());
    }

}
