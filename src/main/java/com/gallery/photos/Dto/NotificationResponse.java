package com.gallery.photos.Dto;

import java.util.List;

public class NotificationResponse {
    private List<NotificationMessage> notificaciones;
    private boolean hayNoLeidas;

    public NotificationResponse(List<NotificationMessage> notificaciones, boolean hayNoLeidas) {
        this.notificaciones = notificaciones;
        this.hayNoLeidas = hayNoLeidas;
    }

    public List<NotificationMessage> getNotificaciones() {
        return notificaciones;
    }

    public boolean isHayNoLeidas() {
        return hayNoLeidas;
    }
}

