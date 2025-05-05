package com.gallery.photos.modelo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetadataPER {
    private String name;
    private String last_name;
    private String birthdate;
    private String gender;

    private String email;
    private String password;
    private String rol; // para buscar el rol asociado
    private String external_id;
}
