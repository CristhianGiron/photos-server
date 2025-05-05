package com.gallery.photos.rest;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gallery.photos.Dto.ComunicadoDTO;
import com.gallery.photos.Dto.NotificationMessage;
import com.gallery.photos.Services.ComunicadoService;
import com.gallery.photos.Services.NotificationService;
import com.gallery.photos.modelo.Comunicado;
import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.modelo.Notification;
import com.gallery.photos.modelo.Persona;

@Controller
public class NotificationController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private NotificationService notificacionService;

    // Puedes llamarlo desde cualquier parte del backend
    public void sendNotification(String message) {
        messagingTemplate.convertAndSend("/topic/notifications", message);
    }

    public void sendNotificationToUser(Cuenta cuenta, Comunicado comunicado) {
        notificacionService.saveNofication(cuenta, comunicado);
        try {
            NotificationMessage payload = new NotificationMessage(
                    comunicado.getMensaje(),
                    comunicado.getEmisor().getPersona().getName(),
                    comunicado.getTipo(),
                    comunicado.getFecha());
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            String contenido = mapper.writeValueAsString(payload);

            System.out.println(contenido);
            messagingTemplate.convertAndSendToUser(cuenta.getExternalId(), "/queue/notifications", contenido);
        } catch (Exception e) {
            System.out.println(
                    "eutyrseydfiutdsiuvyitfue66666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666666");
            System.out.println(e);
            // TODO: handle exception
        }

    }

    @MessageMapping("/send") // si React envía algo a /app/send
    public void receiveAndBroadcast(String msg) {
        messagingTemplate.convertAndSend("/topic/notifications", msg);
    }

}
