package com.gallery.photos.modelo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
@Table(name ="image")
public class Image implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_imagen;  
    @Lob
    private byte[] data;
    @Column(length = 100)
    private String filename;
	@Column(length = 100)
    private String title;
	@Column(length = 200)
    private String description;
    @Column(length = 100)
    private String contentType;
    @Column(length = 36, unique = true)
    private String external_id= UUID.randomUUID().toString(); // Generar automáticamente UUID
	@Column(length = 10)
	private int width;
	@Column(length = 10)
    private int height;
	@Column(length = 10)
    private long size;
	private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

	@ManyToOne
    @JoinColumn(name = "id_cuenta")
    private Cuenta cuenta;

    @ManyToOne
    @JoinColumn(name = "id_license")
    private License license;

    @ManyToMany
    @JoinTable(
        name = "image_tag",
        joinColumns = @JoinColumn(name = "id_image"),
        inverseJoinColumns = @JoinColumn(name = "id_tag")
    )
    private Set<Tag> tags;

    @ManyToMany
    @JoinTable(
        name = "image_category",
        joinColumns = @JoinColumn(name = "id_image"),
        inverseJoinColumns = @JoinColumn(name = "id_category")
    )
    private Set<Category> categories;

    @OneToMany(mappedBy = "image")
    private List<ImageView> views;

    @OneToMany(mappedBy = "image")
    private List<ImageLike> likes;

    @OneToMany(mappedBy = "image")
    private List<ImageFavorite> favorites;

    @OneToMany(mappedBy = "image")
    private List<ImageDownload> downloads;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Image() {
        this.external_id = UUID.randomUUID().toString(); // Asegurar que siempre tenga un ID único
    }
}

