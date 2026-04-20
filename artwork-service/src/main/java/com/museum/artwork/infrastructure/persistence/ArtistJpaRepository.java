package com.museum.artwork.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ArtistJpaRepository extends JpaRepository<ArtistJpaEntity, UUID> {

    @Query("""
            SELECT a FROM ArtistJpaEntity a
            WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))
            ORDER BY a.name ASC
            """)
    List<ArtistJpaEntity> searchByName(@Param("name") String name);
}
