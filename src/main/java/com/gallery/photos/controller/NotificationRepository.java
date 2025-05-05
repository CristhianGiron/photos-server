package com.gallery.photos.controller;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gallery.photos.modelo.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByOrderByFechaEnvioDesc();


    List<Notification> findByDestinatarioExternalIdOrderByFechaEnvioDesc(String externalId);
}

