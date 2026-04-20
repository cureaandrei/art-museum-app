package com.museum.artwork.application.dto;

import java.math.BigDecimal;

public record MoneyDto(BigDecimal amount, String currency) {
}
