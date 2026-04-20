package com.museum.artwork.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SaleJpaRepository extends JpaRepository<SaleJpaEntity, UUID> {

    @Query("""
            SELECT s FROM SaleJpaEntity s
            WHERE s.saleDate >= :from AND s.saleDate < :to
            ORDER BY s.saleDate ASC
            """)
    List<SaleJpaEntity> findBetween(@Param("from") Instant from, @Param("to") Instant to);
}
