package com.gallery.photos.Services;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.gallery.photos.Dto.NotificationMessage;
import com.gallery.photos.Dto.NotificationResponse;
import com.gallery.photos.controller.CuentaRepository;
import com.gallery.photos.controller.NotificationRepository;
import com.gallery.photos.modelo.Comunicado;
import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.modelo.Notification;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificacionRepository;
    @Autowired
    private CuentaRepository cuentaRepository;

    public NotificationResponse obtenerNotificaciones() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String email = auth.getName();
            Cuenta cuenta = cuentaRepository.findByEmail(email);

            List<Notification> todas = notificacionRepository
                    .findByDestinatarioExternalIdOrderByFechaEnvioDesc(cuenta.getExternalId())
                    .stream()
                    .filter(n -> !n.isArchivada())
                    .toList();

            List<NotificationMessage> mensajes = todas.stream()
                    .map(NotificationMessage::new)
                    .collect(Collectors.toList());

            boolean hayNoLeidas = todas.stream().anyMatch(n -> !n.isLeida());

            return new NotificationResponse(mensajes, hayNoLeidas);
        }

        return new NotificationResponse(Collections.emptyList(), false);
    }

    public void marcarComoLeida(Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("Usuario no autenticado");
        }

        String email = auth.getName();
        Cuenta cuenta = cuentaRepository.findByEmail(email);

        Notification notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));

        if (!notificacion.getDestinatario().getId_cuenta().equals(cuenta.getId_cuenta())) {
            throw new RuntimeException("No autorizado para modificar esta notificación");
        }

        notificacion.setLeida(true);
        notificacionRepository.save(notificacion);
    }

    public void saveNofication(Cuenta cuenta, Comunicado comunicado) {
        Cuenta destinatario = cuentaRepository.findByExternalId(cuenta.getExternalId())
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        Notification notificacion = new Notification();
        notificacion.setDestinatario(destinatario);
        notificacion.setMensaje(comunicado.getMensaje());
        notificacion.setTipo(comunicado.getTipo());
        notificacion.setFechaEnvio(comunicado.getFecha());
        notificacionRepository.save(notificacion);
    }

    public void archivarNotificacion(Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("Usuario no autenticado");
        }

        String email = auth.getName();
        Cuenta cuenta = cuentaRepository.findByEmail(email);

        Notification notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));

        if (!notificacion.getDestinatario().getId_cuenta().equals(cuenta.getId_cuenta())) {
            throw new RuntimeException("No autorizado para modificar esta notificación");
        }

        notificacion.setArchivada(true);
        notificacionRepository.save(notificacion);
    }

    public void eliminarNotificacion(Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("Usuario no autenticado");
        }

        String email = auth.getName();
        Cuenta cuenta = cuentaRepository.findByEmail(email);

        Notification notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));

        if (!notificacion.getDestinatario().getId_cuenta().equals(cuenta.getId_cuenta())) {
            throw new RuntimeException("No autorizado para eliminar esta notificación");
        }

        notificacionRepository.delete(notificacion);
    }

}
