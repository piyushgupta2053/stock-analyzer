package com.piyush.stockanalyzer.ingestion.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BhavcopyRow(

        String symbol,

        LocalDate tradeDate,

        BigDecimal open,

        BigDecimal high,

        BigDecimal low,

        BigDecimal close,

        Long volume
) {
}
