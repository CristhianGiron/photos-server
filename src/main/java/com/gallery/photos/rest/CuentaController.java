package com.gallery.photos.rest;

import com.gallery.photos.Security.Utilidades;
import com.gallery.photos.controller.CuentaRepository;
import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.modelo.MetadataCue;
import com.gallery.photos.modelo.Persona;
import com.gallery.photos.modelo.Rol;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.validation.Valid;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;





@RestController
@RequestMapping("/api/v1")
public class CuentaController {

    @Autowired
    private CuentaRepository cuentaRepository;

    private static final String SECRET_KEY = "D/PHlj5vKxsdxNtk4qAyM8+I3Iv4bI7RjWW+pCzwMYY0VVxG1X2RnfncWsyPUzQ6OfcPWefToLhH5X4A0IZH6g=="; // Usa un secreto más fuerte en producción
    private static final long TOKEN_VALIDITY_MS = 86_400_000; // 1 día

    // Utilidad para encriptar contraseñas (aunque aquí no se usa directamente)
    public String encriptarClave(String clave) {
        return BCrypt.hashpw(clave, BCrypt.gensalt());
    }

    @PostMapping("/inicio_sesion")
    public ResponseEntity<?> inicioSesion(@Valid @RequestBody MetadataCue cuentaWS) {
        HashMap<String, Object> response = new HashMap<>();
    
        Cuenta cuenta = cuentaRepository.findByEmail(cuentaWS.getEmail());
    
        if (cuenta == null || !Utilidades.verificar(cuentaWS.getPassword(), cuenta.getPassword())) {
            response.put("evento", "Cuenta no encontrada");
            return ResponseEntity.status(401).body(response);
        }

        // Obtener el nombre de los roles asociados a la cuenta
        List<String> roles = cuenta.getRoles().stream()
        .map(rol -> rol.getNombre())  // Asumiendo que 'getNombre()' es el método para obtener el nombre del rol
        .collect(Collectors.toList());

        // Agregar los roles a la respuesta
        response.put("rol", roles);
    
        // Usuario encontrado (verificación de clave omitida temporalmente)
        response.put("token", generarToken(cuenta));
        response.put("external", cuenta.getPersona().getExternal_id());
        response.put("email", cuenta.getEmail());
        response.put("name", cuenta.getPersona().getName());
        response.put("roles", roles);
    
        return ResponseEntity.ok(response);
    }
    

private String generarToken(Cuenta cuenta) {
    // Convertir los roles de la cuenta en autoridades
    List<GrantedAuthority> authorities = cuenta.getRoles().stream()
            .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getNombre())) // Añadir el prefijo "ROLE_"
            .collect(Collectors.toList());
    // Crear el token JWT
    String token = Jwts.builder()
            .setId(cuenta.getExternalId())  // Usar el external_id de la cuenta como ID del token
            .setSubject(cuenta.getEmail())   // Usar el email de la cuenta como el 'subject'
            .setIssuedAt(new Date(System.currentTimeMillis()))  // Establecer la fecha de emisión
            .setExpiration(new Date(System.currentTimeMillis() + TOKEN_VALIDITY_MS))  // Establecer la expiración
            .claim("authorities", authorities.stream()
                    .map(GrantedAuthority::getAuthority)  // Convertir las autoridades en una lista de strings
                    .collect(Collectors.toList()))  // Añadir la lista al claim "authorities"
            .signWith(SignatureAlgorithm.HS256, SECRET_KEY.getBytes())  // Firmar el token con una clave secreta
            .compact();  // Construir el token

    return "Bearer " + token;  // Retornar el token con el prefijo "Bearer"
}


@PostMapping("/token_prueba")
public ResponseEntity<?> tokenPrueba() {
    // Crear una cuenta de ejemplo (simulada)
    Cuenta cuenta = new Cuenta();
    cuenta.setEmail("test@fake.com");
    cuenta.setExternalId(UUID.randomUUID().toString());

    // Crear el rol
    Rol rol = new Rol();
    rol.setNombre("Admin");  // o "User", según tu lógica
    
    // Asignar el rol a la cuenta
    cuenta.setRoles(new HashSet<>(Collections.singletonList(rol)));

    // Crear datos de persona (si es necesario)
    Persona persona = new Persona();
    persona.setName("Tester");
    
    // Asociar persona a la cuenta
    cuenta.setPersona(persona);

    // Generar el token con los roles de la cuenta
    String token = generarToken(cuenta);

    // Crear respuesta
    HashMap<String, Object> res = new HashMap<>();
    res.put("token", token);

    return ResponseEntity.ok(res);
}


}
