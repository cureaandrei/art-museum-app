package com.museum.artwork.infrastructure.persistence;

import com.museum.artwork.domain.model.Sale;
import com.museum.artwork.domain.repository.SaleRepository;
import com.museum.artwork.infrastructure.mapper.SaleMapper;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SaleRepositoryAdapter implements SaleRepository {

    private final SaleJpaRepository jpa;
    private final SaleMapper mapper;

    public SaleRepositoryAdapter(SaleJpaRepository jpa, SaleMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Sale save(Sale sale) {
        return mapper.toDomain(jpa.save(mapper.toJpa(sale)));
    }

    @Override
    public Optional<Sale> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Sale> findAll() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Sale> findBetween(Instant from, Instant to) {
        return jpa.findBetween(from, to).stream().map(mapper::toDomain).toList();
    }
}
