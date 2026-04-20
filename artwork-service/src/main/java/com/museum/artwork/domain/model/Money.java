package com.museum.artwork.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {
    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        if (amount.signum() < 0) throw new IllegalArgumentException("amount must be non-negative");
        if (currency.length() != 3) throw new IllegalArgumentException("currency must be ISO-4217 (3 chars)");
    }

    public static Money of(BigDecimal amount, String currency) {
        return new Money(amount, currency);
    }

    public static Money ron(BigDecimal amount) {
        return new Money(amount, "RON");
    }
}
