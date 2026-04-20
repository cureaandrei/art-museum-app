package com.museum.artwork.infrastructure.mapper;

import com.museum.artwork.application.dto.MoneyDto;
import com.museum.artwork.application.dto.SaleDto;
import com.museum.artwork.domain.model.Money;
import com.museum.artwork.domain.model.Sale;
import com.museum.artwork.infrastructure.persistence.MoneyEmbeddable;
import com.museum.artwork.infrastructure.persistence.SaleJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class SaleMapper {

    public SaleJpaEntity toJpa(Sale s) {
        SaleJpaEntity e = new SaleJpaEntity();
        e.setId(s.getId());
        e.setArtworkId(s.getArtworkId());
        e.setArtworkTitle(s.getArtworkTitle());
        e.setSoldByUserId(s.getSoldByUserId());
        e.setSaleDate(s.getSaleDate());
        e.setSalePrice(new MoneyEmbeddable(s.getSalePrice().amount(), s.getSalePrice().currency()));
        return e;
    }

    public Sale toDomain(SaleJpaEntity e) {
        Money price = new Money(e.getSalePrice().getAmount(), e.getSalePrice().getCurrency());
        return new Sale(e.getId(), e.getArtworkId(), e.getArtworkTitle(),
                e.getSoldByUserId(), e.getSaleDate(), price);
    }

    public SaleDto toDto(Sale s) {
        return new SaleDto(s.getId(), s.getArtworkId(), s.getArtworkTitle(),
                s.getSoldByUserId(), s.getSaleDate(),
                new MoneyDto(s.getSalePrice().amount(), s.getSalePrice().currency()));
    }
}
