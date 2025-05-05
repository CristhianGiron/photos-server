package com.gallery.photos.Security;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

@Component
public class JwtUtil {
    private static final String SECRET = "D/PHlj5vKxsdxNtk4qAyM8+I3Iv4bI7RjWW+pCzwMYY0VVxG1X2RnfncWsyPUzQ6OfcPWefToLhH5X4A0IZH6g==";

    private static final SecretKey secretKey = new SecretKeySpec(SECRET.getBytes(), "HmacSHA256");

    public Claims getClaims(String token) throws JwtException {
        return Jwts.parser()
                   .verifyWith(secretKey)
                   .build()
                   .parseSignedClaims(token)
                   .getPayload();
    }

    public String getEmailFromToken(String token) throws JwtException {
        return getClaims(token).getSubject();
    }
}

