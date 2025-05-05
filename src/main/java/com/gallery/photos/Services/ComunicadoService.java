package com.gallery.photos.Services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.gallery.photos.Dto.ComunicadoDTO;
import com.gallery.photos.controller.ComunicadoRepository;
import com.gallery.photos.controller.CuentaRepository;
import com.gallery.photos.modelo.Comunicado;
import com.gallery.photos.modelo.Cuenta;

@Service
public class ComunicadoService {
    @Autowired
    private ComunicadoRepository comunicadoRepository;
    @Autowired
    private CuentaRepository cuentaRepository;

    public void crearComunicado(ComunicadoDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();
        Cuenta emisor = cuentaRepository.findByEmail(email);
        if (emisor == null) {
            throw new RuntimeException("Cuenta no encontrada para el email: " + email);
        }

        Comunicado comunicado = new Comunicado();
        comunicado.setMensaje(dto.getMensaje());
        comunicado.setFecha(LocalDateTime.now());
        comunicado.setEmisor(emisor);
        comunicado.setTipo(dto.getTipo());
        comunicado.setEnviado(false);

        List<Cuenta> destinatarios;

        if (dto.isParaTodos()) {
            destinatarios = StreamSupport
                    .stream(cuentaRepository.findAll().spliterator(), false)
                    //.filter(c -> !c.getId_cuenta().equals(emisor.getId_cuenta()))
                    .collect(Collectors.toList());
        } else {
            // Protegemos en caso de null
            List<String> ids = dto.getDestinatariosIds() != null ? dto.getDestinatariosIds() : List.of();
            destinatarios = cuentaRepository.findAllByExternalIdIn(ids);
        }

        comunicado.setDestinatarios(destinatarios);
        comunicadoRepository.save(comunicado);
    }

    public List<Comunicado> obtenerPendientes() {
        return comunicadoRepository.findByEnviadoFalse();
    }

    public void marcarComoEnviado(Comunicado comunicado) {
        comunicado.setEnviado(true);
        comunicadoRepository.save(comunicado);
    }
}
