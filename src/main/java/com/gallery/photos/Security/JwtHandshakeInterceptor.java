package com.gallery.photos.Security;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import com.gallery.photos.controller.CuentaRepository;
import com.gallery.photos.modelo.Cuenta;

import io.jsonwebtoken.JwtException;
@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {

        // Extraer token del query param
        String uri = request.getURI().toString();
        System.out.println("Probando...................................................");
        System.out.println(uri);
        String token = null;

        if (uri.contains("token=")) {
            token = uri.substring(uri.indexOf("token=") + 6);
            System.out.println(token);
        }

        if (token != null) {
            try {
                String email = jwtUtil.getEmailFromToken(token);
                System.out.println(email);
                Cuenta cuenta = cuentaRepository.findByEmail(email);

                if (cuenta != null) {
                    attributes.put("externalId", cuenta.getExternalId());
                    System.out.println("WebSocket autenticado como: " + email);
                    System.out.println("WebSocket id autenticado como: " + cuenta.getExternalId());
                    return true;
                }
            } catch (JwtException e) {
                System.out.println("JWT inválido: " + e.getMessage());
            }
        }

        System.out.println("Handshake rechazado: token inválido o cuenta no encontrada");
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }
}

/*
@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {
    @Autowired
    CuentaRepository cuentaRepository;
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {

        // externalId de prueba (harcodeado)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Cuenta cuenta = cuentaRepository.findByEmail(email);
        
        System.out.println("Emvias datos de cuenta: ");
        System.out.println(email);
        attributes.put("externalId","a6631835-20a1-4285-85ac-bf0b12dab0ed");
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }
}*/
