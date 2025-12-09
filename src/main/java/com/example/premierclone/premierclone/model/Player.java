package com.example.premierclone.premierclone.model;

import jakarta.persistence.*;

@Entity
@Table(name = "player")
public class Player {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String name;

    private String position;
    private Integer number;
    private String nationality;

    @ManyToOne
    @JoinColumn(name="team_id")
    private Team team;

    // Image blob
    @Column(name="image_filename")
    private String imageFilename;

    @Column(name="image_content_type")
    private String imageContentType;

    @Lob
    @Column(name="image_data", columnDefinition = "LONGBLOB")
    private byte[] imageData;

    @Column(name="image_size")
    private Integer imageSize;

    public Player() {}

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }

    public String getImageFilename() { return imageFilename; }
    public void setImageFilename(String imageFilename) { this.imageFilename = imageFilename; }

    public String getImageContentType() { return imageContentType; }
    public void setImageContentType(String imageContentType) { this.imageContentType = imageContentType; }

    public byte[] getImageData() { return imageData; }
    public void setImageData(byte[] imageData) { this.imageData = imageData; }

    public Integer getImageSize() { return imageSize; }
    public void setImageSize(Integer imageSize) { this.imageSize = imageSize; }
}
