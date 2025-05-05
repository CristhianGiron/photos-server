package com.gallery.photos.modelo;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class Comunicado {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String mensaje;
    private int tipo;
    private LocalDateTime fecha;

    @ManyToOne
    @JoinColumn(name = "emisor_id")
    private Cuenta emisor;

    @OneToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "comunicado_destinatarios",
        joinColumns = @JoinColumn(name = "comunicado_id"),
        inverseJoinColumns = @JoinColumn(name = "cuenta_id")
    )
    private List<Cuenta> destinatarios;

    private boolean enviado; // Para verificar si ya fue enviado
}



