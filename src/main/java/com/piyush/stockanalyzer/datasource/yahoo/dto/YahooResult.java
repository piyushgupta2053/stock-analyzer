package com.piyush.stockanalyzer.datasource.yahoo.dto;

import java.util.List;

public record YahooResult(
        List<Long> timestamp,
        YahooIndicators indicators
) {
}