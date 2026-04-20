package com.museum.artwork.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Artist {

    private final UUID id;
    private String name;
    private LocalDate birthDate;
    private String birthPlace;
    private String nationality;
    private String biography;
    private byte[] photo;
    private final Instant createdAt;
    private Instant updatedAt;

    public Artist(UUID id, String name, LocalDate birthDate, String birthPlace,
                  String nationality, String biography, byte[] photo,
                  Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.birthDate = birthDate;
        this.birthPlace = birthPlace;
        this.nationality = nationality;
        this.biography = biography;
        this.photo = photo;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    public static Artist create(String name, LocalDate birthDate, String birthPlace,
                                String nationality, String biography, byte[] photo) {
        Instant now = Instant.now();
        return new Artist(UUID.randomUUID(), name, birthDate, birthPlace,
                nationality, biography, photo, now, now);
    }

    public void update(String name, LocalDate birthDate, String birthPlace,
                       String nationality, String biography, byte[] photo) {
        if (name != null) this.name = name;
        if (birthDate != null) this.birthDate = birthDate;
        if (birthPlace != null) this.birthPlace = birthPlace;
        if (nationality != null) this.nationality = nationality;
        if (biography != null) this.biography = biography;
        if (photo != null) this.photo = photo;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getBirthPlace() { return birthPlace; }
    public String getNationality() { return nationality; }
    public String getBiography() { return biography; }
    public byte[] getPhoto() { return photo; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
