package com.piyush.stockanalyzer.scanner.model;

import java.math.BigDecimal;

public record GainerDto(

        String symbol,

        BigDecimal currentClose,

        BigDecimal referenceClose,

        BigDecimal gainPercent,

        Long volume,

        BigDecimal emaFast,

        BigDecimal emaSlow
) {
}
