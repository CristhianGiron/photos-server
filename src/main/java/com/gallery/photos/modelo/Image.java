package com.gallery.photos.modelo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Table(name ="image")
public class Image implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id_imagen;  
    @Lob
    private byte[] data;
    @Column(length = 100)
    private String filename;
    @Column(length = 100)
    private String contentType;
    @Column(length = 36, unique = true)
    private String external_id= UUID.randomUUID().toString(); // Generar automáticamente UUID
	private int width;
    private int height;
    private long size;
	@Column(length = 100)
    private String author;// Nuevo campo para el autor
    @Column(length = 500)
    private String tags; // Nuevo campo para etiquetas, separado por comas
	private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
	public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Image() {
        this.external_id = UUID.randomUUID().toString(); // Asegurar que siempre tenga un ID único
    }

	public Integer getId_imagen() {
		return this.id_imagen;
	}

	public void setId_imagen(Integer id_imagen) {
		this.id_imagen = id_imagen;
	}
	public byte[] getData() {
		return this.data;
	}

	public void setData(byte[] data) {
		this.data = data;
	}
	public String getFilename() {
		return this.filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}
	public String getContentType() {
		return this.contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}
	public String getExternal_id() {
		return this.external_id;
	}

	public void setExternal_id(String external_id) {
		this.external_id = external_id;
	}

	public int getWidth() {
		return this.width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getHeight() {
		return this.height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public long getSize() {
		return this.size;
	}

	public void setSize(long size) {
		this.size = size;
	}

	public String getTags() {
		return this.tags;
	}

	public void setTags(String tags) {
		this.tags = tags;
	}
	public String getAuthor() {
		return this.author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}
}

