package com.gallery.photos.Dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.gallery.photos.modelo.Notification;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationMessage {
    private Long id;
    private String mensaje;
    private String nombre;
    private int tipo;
    private LocalDateTime hora;
    private boolean leida;

    public NotificationMessage(String mensaje, String nombre,int tipo, LocalDateTime horaEnvio) {
        this.mensaje = mensaje;
        this.nombre = nombre;
        this.tipo = tipo;
        this.hora = horaEnvio;
    }

    public NotificationMessage(Notification n) {
        this.leida = n.isLeida();
        this.id = n.getId();
        this.mensaje = n.getMensaje();
        this.hora = n.getFechaEnvio();
        this.nombre = n.getDestinatario().getPersona().getName();
        this.tipo = n.getTipo();
    }

    // Getters y setters...
}
