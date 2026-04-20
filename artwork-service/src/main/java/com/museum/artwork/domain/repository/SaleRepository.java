package com.museum.artwork.domain.repository;

import com.museum.artwork.domain.model.Sale;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaleRepository {
    Sale save(Sale sale);
    Optional<Sale> findById(UUID id);
    List<Sale> findAll();
    List<Sale> findBetween(Instant from, Instant to);
}
