package com.gallery.photos.Dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class ComunicadoDTO {
    private String mensaje;
    private int tipo;
    private List<String> destinatariosIds; // UUIDs de usuarios
    private boolean paraTodos; // Nuevo campo para indicar si va a todos los usuarios

    public boolean isParaTodos() {
        return paraTodos;
    }

    public void setParaTodos(boolean paraTodos) {
        this.paraTodos = paraTodos;
    }
}

