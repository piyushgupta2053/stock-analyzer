package com.piyush.stockanalyzer.dto;

import java.math.BigDecimal;

public record CandleResponse(
        String date,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal close,
        Long volume
) {
}