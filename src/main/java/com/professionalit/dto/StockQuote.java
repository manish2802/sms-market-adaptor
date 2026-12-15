package com.professionalit.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StockQuote(
        String symbol,
        String exchange,
        BigDecimal price,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal previousClose,
        Long volume,
        Instant timestamp
) {
}