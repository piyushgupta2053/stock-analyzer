package com.piyush.stockanalyzer.datasource.yahoo.dto;

import java.util.List;

public record YahooQuote(
        List<Double> open,
        List<Double> high,
        List<Double> low,
        List<Double> close,
        List<Long> volume
) {
}