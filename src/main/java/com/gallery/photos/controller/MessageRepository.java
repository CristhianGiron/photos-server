package com.gallery.photos.controller;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gallery.photos.modelo.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByActiveTrue();
}
