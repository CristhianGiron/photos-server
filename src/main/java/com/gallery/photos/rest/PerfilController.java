package com.gallery.photos.rest;

import com.gallery.photos.Services.PerfilService;
import com.gallery.photos.controller.CuentaRepository;
import com.gallery.photos.controller.PersonaRepository;
import com.gallery.photos.controller.RolRepository;
import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.modelo.MetadataPER;
import com.gallery.photos.modelo.Persona;
import com.gallery.photos.modelo.Rol;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
/*
@RestController
@RequestMapping("/api/v1")
public class PerfilController {

    @Autowired
    private PersonaRepository personaRepository;
    @Autowired
    private CuentaRepository cuentaRepository; // Asegúrate de tener este repositorio
    @Autowired
    private RolRepository rolRepository;

    @CrossOrigin(origins = "http://localhost:3000")
    @PostMapping("/persona/upload")
    public ResponseEntity<String> uploadPersona(@RequestParam("file") MultipartFile file,
            @RequestPart("data") MetadataPER data) {
        try {
            if (cuentaRepository.findByEmail(data.getEmail()) != null) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("El usuario ya existe.");
            }

            if (file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El archivo no puede estar vacío.");
            }

            // Buscar el rol por nombre
            Rol rol = rolRepository.findByNombre(data.getRol());
            if (rol == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El rol no existe.");
            }

            // Crear la entidad Persona
            Persona persona = new Persona();
            persona.setName(data.getName());
            persona.setLast_name(data.getLast_name());
            persona.setBirthdate(data.getBirthdate());
            persona.setGender(data.getGender());
            persona.setFilename(file.getOriginalFilename());
            persona.setContentType(file.getContentType());
            persona.setData(file.getBytes());

            // Crear la Cuenta
            Cuenta cuenta = new Cuenta();
            cuenta.setEmail(data.getEmail());
            cuenta.setPassword("{noop}" + data.getPassword()); // Encoder real en producción
            cuenta.setPersona(persona);
            cuenta.setState(true);
            Set<Rol> roles = new HashSet<>();
            roles.add(rol);
            cuenta.setRoles(roles);

            persona.setCuenta(cuenta); // vínculo bidireccional

            // Guardar
            personaRepository.save(persona); // esto debería cascader a Cuenta también
            cuentaRepository.save(cuenta); // puedes omitir si Cascade.ALL está activo desde Persona

            return ResponseEntity.status(HttpStatus.OK).body("Perfil y cuenta creados con éxito.");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al subir el perfil.");
        }
    }

    @PreAuthorize("hasRole('ROLE_Admin')")
    @GetMapping("/persona")
    public ResponseEntity<?> getPersonaByExternalId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            // Obtener los roles del usuario autenticado
            List<String> Listroles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority) // Obtener el nombre del rol
                    .collect(Collectors.toList());

            // Obtener el email del usuario autenticado
            String email = authentication.getName();

            // Buscar la cuenta asociada al email
            Cuenta cuenta = cuentaRepository.findByEmail(email);
            if (cuenta == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cuenta no encontrada.");
            }

            // Obtener la persona asociada a la cuenta
            Persona persona = cuenta.getPersona();
            if (persona == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No hay un perfil asociado a esta cuenta.");
            }

            // Construir la URL de la imagen
            // Definir los roles antes de usar el objeto de respuesta
            return ResponseEntity.ok(new Object() {
                public final String imageUrl = "http://localhost:8080/api/v1/persona/images/"
                        + persona.getExternal_id();
                public final String birthdate = persona.getBirthdate();
                public final String name = persona.getName();
                public final String gender = persona.getGender();
                public final String lastname = persona.getLast_name();
                public final String email = cuenta.getEmail();
                public final List<String> roles = Listroles; // Usar la variable roles aquí
            });
    }

    @GetMapping("/persona/images/{external_id}")
    public ResponseEntity<byte[]> getProfileImage(@PathVariable String external_id) {
        // Buscar el perfil por external_id
        Optional<Persona> personaOptional = personaRepository.findByExternalId(external_id);

        if (personaOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); // No se encontró el perfil
        }

        Persona persona = personaOptional.get();

        // Devolver la imagen como respuesta con el tipo de contenido adecuado
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, persona.getContentType()) // Establecer el tipo de contenido
                .body(persona.getData()); // La imagen en formato byte[]
    }

    @PreAuthorize("hasRole('ROLE_Admin')")
    @PutMapping("/persona/update")
    public ResponseEntity<String> updatePerfil(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestPart("data") MetadataPER data) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    
        // Obtener el email del usuario autenticado
        String email = authentication.getName();
    
        // Buscar la cuenta asociada al email
        Cuenta cuenta = cuentaRepository.findByEmail(email);
        if (cuenta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cuenta no encontrada.");
        }
    
        // Obtener la persona asociada a la cuenta
        Persona persona = cuenta.getPersona();
        if (persona == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No hay un perfil asociado a esta cuenta.");
        }
    
        try {
            // Actualizar datos si se proporciona un nuevo archivo
            if (file != null && !file.isEmpty()) {
                persona.setFilename(file.getOriginalFilename());
                persona.setContentType(file.getContentType());
                persona.setData(file.getBytes());
            }
    
            // Actualizar campos básicos
            persona.setName(data.getName());
            persona.setLast_name(data.getLast_name());
            persona.setGender(data.getGender());
            persona.setBirthdate(data.getBirthdate());
            cuenta.setEmail(data.getEmail());
    
            // Guardar los cambios
            personaRepository.save(persona);
    
            return ResponseEntity.status(HttpStatus.OK).body("Perfil actualizado con éxito.");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al actualizar el perfil.");
        }
    }
    
}*/

@RestController
@RequestMapping("/api/v1")
public class PerfilController {

    @Autowired
    private PerfilService perfilService;

    @PostMapping("/persona/upload")
    public ResponseEntity<String> uploadPersona(
        @RequestParam("file") MultipartFile file,
        @RequestPart("data") MetadataPER data) {
        return perfilService.uploadPersona(file, data);
    }
    @GetMapping("/persona")
    public ResponseEntity<?> getPersonaByExternalId() {
        return perfilService.getPersonaByExternalId();
    }

    @GetMapping("/persona/images/{external_id}")
    public ResponseEntity<byte[]> getProfileImage(@PathVariable String external_id) {
        return perfilService.getProfileImage(external_id);
    }

    @PutMapping("/persona/update")
    public ResponseEntity<String> updatePerfil(@RequestParam(value = "file", required = false) MultipartFile file,
                                               @RequestPart("data") MetadataPER data) {
        return perfilService.updatePerfil(file, data);
    }
}
