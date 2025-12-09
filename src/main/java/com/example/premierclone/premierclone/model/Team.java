package com.example.premierclone.premierclone.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "team")
public class Team {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String name;

    private String stadium;

    // Image fields (BLOB)
    @Column(name="image_filename")
    private String imageFilename;

    @Column(name="image_content_type")
    private String imageContentType;

    @Lob
    @Column(name="image_data", columnDefinition = "LONGBLOB")
    private byte[] imageData;

    @Column(name="image_size")
    private Integer imageSize;

    @Column(name="image_updated_at")
    private LocalDateTime imageUpdatedAt;

    public Team() {}

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStadium() { return stadium; }
    public void setStadium(String stadium) { this.stadium = stadium; }

    public String getImageFilename() { return imageFilename; }
    public void setImageFilename(String imageFilename) { this.imageFilename = imageFilename; }

    public String getImageContentType() { return imageContentType; }
    public void setImageContentType(String imageContentType) { this.imageContentType = imageContentType; }

    public byte[] getImageData() { return imageData; }
    public void setImageData(byte[] imageData) { this.imageData = imageData; }

    public Integer getImageSize() { return imageSize; }
    public void setImageSize(Integer imageSize) { this.imageSize = imageSize; }

    public LocalDateTime getImageUpdatedAt() { return imageUpdatedAt; }
    public void setImageUpdatedAt(LocalDateTime imageUpdatedAt) { this.imageUpdatedAt = imageUpdatedAt; }
}
