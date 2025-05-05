package com.gallery.photos.Services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gallery.photos.Dto.NotificationMessage;
import com.gallery.photos.modelo.Comunicado;
import com.gallery.photos.modelo.Cuenta;
import com.gallery.photos.rest.NotificationController;

@Component
public class NotificationScheduler {
    @Autowired
    private ComunicadoService comunicadoService;
    @Autowired
    private NotificationController notificationController;

    @Scheduled(fixedRate = 5000) // cada 5 segundos
    public void notificar() {
        System.out.println("========== INICIANDO ENVÍO DE COMUNICADOS PENDIENTES ==========");

        // Obtener comunicados no enviados
        List<Comunicado> pendientes = comunicadoService.obtenerPendientes();
        System.out.println("Comunicados pendientes encontrados: " + pendientes.size());
        
        for (Comunicado c : pendientes) {
            System.out.println("Procesando comunicado ID: " + c.getId());
            System.out.println(c.getDestinatarios().size());
        
            for (Cuenta user : c.getDestinatarios()) {
                System.out.println("Enviando comunicado a usuario: " + user.getEmail());
        
                try {
                    notificationController.sendNotificationToUser(user, c);
                } catch (Exception e) {
                    System.err.println("Error al enviar a " + user.getEmail() + ": " + e.getMessage());
                    // Aquí podrías registrar en base de datos si deseas rastrear errores de envío
                }
            }
        
            // Marcar como enviado para evitar duplicados
            comunicadoService.marcarComoEnviado(c);
            System.out.println("Comunicado ID " + c.getId() + " marcado como enviado.");
        }
        
        System.out.println("========== FIN DEL ENVÍO DE COMUNICADOS ==========");
        

    }
}
