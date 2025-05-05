package com.gallery.photos.modelo;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@Table(name ="cuenta")
public class Cuenta implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_cuenta;

	@OneToOne(cascade = CascadeType.REFRESH)
    @JoinColumn(name = "id_persona", nullable = false, referencedColumnName = "id_persona")
    private Persona persona;

	@Column(length = 100)
    private String email;

	@Column(length = 60)
    private String password;

	private Boolean state;

    @Column(name = "external_id", length = 36)
    private String externalId = UUID.randomUUID().toString();

	private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

	@ManyToMany
    @JoinTable(
        name = "cuenta_rol",
        joinColumns = @JoinColumn(name = "id_cuenta"),
        inverseJoinColumns = @JoinColumn(name = "id_rol")
    )
    private Set<Rol> roles;

    @OneToMany(mappedBy = "cuenta")
    private List<Image> images;

    @OneToMany(mappedBy = "cuenta")
    private List<Collection> collections;

	
	@PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
