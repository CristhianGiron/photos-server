package com.gallery.photos.modelo;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

@Entity
@Table(name = "persona")
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_persona;

    @Column(length = 100)
    private String name;  // Disponible para todos

    @Column(length = 100)
    private String last_name;

    @Column(length = 100)
    private String birthdate;

    @Column (length =100)
    private String gender;

    @Lob
    private byte[] data;  // Solo disponible para admin

    @Column(length = 100)
    private String filename;

    @Column(length = 100)
    private String contentType;

    @Column(length = 36, unique = true)
    private String external_id = UUID.randomUUID().toString();

    @OneToOne(mappedBy = "persona", cascade = CascadeType.ALL)
    private Cuenta cuenta;

}
