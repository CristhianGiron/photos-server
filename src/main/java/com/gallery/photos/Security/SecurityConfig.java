package com.gallery.photos.Security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JWTMiddleFilter jwtMiddleFilter;

    // Constructor que inyecta el JWTMiddleFilter
    public SecurityConfig(JWTMiddleFilter jwtMiddleFilter) {
        this.jwtMiddleFilter = jwtMiddleFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Deshabilitar CSRF para APIs
            .authorizeHttpRequests(auth -> auth
                // Permitir acceso sin autenticación a ciertos endpoints
                .requestMatchers(HttpMethod.GET, "/api/v1/images/features", "/api/v1/image-interactions/*/stats").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/persona/upload", "/api/v1/token_prueba", "/api/v1/inicio_sesion").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/images/*", "/api/v1/images").permitAll() // Permitir acceso a imágenes con cualquier ID
                .requestMatchers(HttpMethod.GET, "/api/v1/messaje/monthly", "/api/v1/persona/images/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/categories", "/api/v1/licences", "/api/v1/tags").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/image-interactions/view/*").permitAll()
                .requestMatchers("/ws/**").permitAll()
                .anyRequest().authenticated() // Requiere autenticación para todos los demás endpoints
            )
            .sessionManagement(sess -> sess
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // No mantener sesiones
            )
            .addFilterBefore(jwtMiddleFilter, UsernamePasswordAuthenticationFilter.class)// Filtro JWT
            .cors(cors->cors.configurationSource(corsConfigurationSource()));

        return http.build();
    }
    @Bean
public CorsConfigurationSource corsConfigurationSource(){
    CorsConfiguration configuration= new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("https://gironpics.netlify.app"));
    configuration.setAllowedMethods(List.of("GET","POST","PUT","DELETE", "PATCH"));
    configuration.setAllowCredentials(true);
    configuration.setAllowedHeaders(List.of("Authorization","Content-Type"));//aca va los metodos donde se enviara informacion
    UrlBasedCorsConfigurationSource source= new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**",configuration);
    return source;
}
}


