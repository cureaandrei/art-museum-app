package com.museum.artwork.infrastructure.mapper;

import com.museum.artwork.application.dto.ArtistDto;
import com.museum.artwork.domain.model.Artist;
import com.museum.artwork.infrastructure.persistence.ArtistJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ArtistMapper {

    public ArtistJpaEntity toJpa(Artist a) {
        ArtistJpaEntity e = new ArtistJpaEntity();
        e.setId(a.getId());
        e.setName(a.getName());
        e.setBirthDate(a.getBirthDate());
        e.setBirthPlace(a.getBirthPlace());
        e.setNationality(a.getNationality());
        e.setBiography(a.getBiography());
        e.setPhoto(a.getPhoto());
        e.setCreatedAt(a.getCreatedAt());
        e.setUpdatedAt(a.getUpdatedAt());
        return e;
    }

    public Artist toDomain(ArtistJpaEntity e) {
        return new Artist(
                e.getId(), e.getName(), e.getBirthDate(), e.getBirthPlace(),
                e.getNationality(), e.getBiography(), e.getPhoto(),
                e.getCreatedAt(), e.getUpdatedAt());
    }

    public ArtistDto toDto(Artist a) {
        return new ArtistDto(
                a.getId(), a.getName(), a.getBirthDate(), a.getBirthPlace(),
                a.getNationality(), a.getBiography(), a.getPhoto() != null && a.getPhoto().length > 0);
    }
}
