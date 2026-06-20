package com.piyush.stockanalyzer.scanner.model;

import java.math.BigDecimal;

public record EmaDistanceDto(

        String symbol,

        BigDecimal currentClose,

        BigDecimal referenceClose,

        BigDecimal gainPercent,

        BigDecimal emaFast,

        BigDecimal emaSlow,

        BigDecimal distanceFromEmaFast,

        BigDecimal distanceFromEmaSlow
) {
}
