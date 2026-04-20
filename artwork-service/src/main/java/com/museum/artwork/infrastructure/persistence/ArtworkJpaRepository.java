package com.museum.artwork.infrastructure.persistence;

import com.museum.artwork.domain.model.ArtworkStatus;
import com.museum.artwork.domain.model.ArtworkType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ArtworkJpaRepository extends JpaRepository<ArtworkJpaEntity, UUID> {

    @Query("""
            SELECT aw FROM ArtworkJpaEntity aw, ArtistJpaEntity ar
            WHERE aw.artistId = ar.id
            ORDER BY ar.name ASC, aw.title ASC
            """)
    List<ArtworkJpaEntity> findAllOrderedByArtist();

    List<ArtworkJpaEntity> findByArtistId(UUID artistId);
    List<ArtworkJpaEntity> findByType(ArtworkType type);
    List<ArtworkJpaEntity> findByStatus(ArtworkStatus status);

    @Query("""
            SELECT aw FROM ArtworkJpaEntity aw
            WHERE LOWER(aw.title) LIKE LOWER(CONCAT('%', :title, '%'))
            ORDER BY aw.title ASC
            """)
    List<ArtworkJpaEntity> searchByTitle(@Param("title") String title);

    @Query("""
            SELECT aw FROM ArtworkJpaEntity aw
            WHERE (:artistId IS NULL OR aw.artistId = :artistId)
              AND (:type     IS NULL OR aw.type     = :type)
              AND (:status   IS NULL OR aw.status   = :status)
            ORDER BY aw.title ASC
            """)
    List<ArtworkJpaEntity> filter(@Param("artistId") UUID artistId,
                                  @Param("type")     ArtworkType type,
                                  @Param("status")   ArtworkStatus status);
}
