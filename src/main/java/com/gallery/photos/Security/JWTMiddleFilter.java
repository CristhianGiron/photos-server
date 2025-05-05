package com.gallery.photos.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;



@Component
public class JWTMiddleFilter extends OncePerRequestFilter {

    private final String HEADER = "Authorization";
    private final String PREFIX = "Bearer ";
    private final String SECRET = "D/PHlj5vKxsdxNtk4qAyM8+I3Iv4bI7RjWW+pCzwMYY0VVxG1X2RnfncWsyPUzQ6OfcPWefToLhH5X4A0IZH6g==";


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HEADER);

        if (header == null || !header.startsWith(PREFIX)) {
            // No hay token -> sigue la cadena sin verificar
            chain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = validateToken(request);
            if (claims.get("authorities") != null) {
                setUpSpringAuthentication(claims);
            } else {
                SecurityContextHolder.clearContext();
            }
        } catch (ExpiredJwtException | UnsupportedJwtException | MalformedJwtException | SignatureException
                | IllegalArgumentException e) {
            SecurityContextHolder.clearContext(); // Limpia por si acaso
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Token inválido o expirado.");
            return;
        }

        chain.doFilter(request, response);
    }


    private Claims validateToken(HttpServletRequest request) {
        String jwtToken = request.getHeader(HEADER).replace(PREFIX, "");
        
        // Crea el SecretKey a partir de la clave secreta
        SecretKey secretKey = new SecretKeySpec(SECRET.getBytes(), "HmacSHA256");

        // Usa el método `verifyWith()` para validar el JWT
        return Jwts.parser()   // Utiliza `parserBuilder()` en lugar de `parser()`
                   .verifyWith(secretKey)  // Aquí la clave es un SecretKey
                   .build()  // Construye el parser
                   .parseSignedClaims(jwtToken) // Parsea el JWT
                   .getPayload();  // Obtiene el cuerpo de las reclamaciones
    }

    private void setUpSpringAuthentication(Claims claims) {
        @SuppressWarnings("unchecked")
        List<String> authorities = (List<String>) claims.get("authorities");

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(claims.getSubject(), null,
                authorities.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList()));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

}

