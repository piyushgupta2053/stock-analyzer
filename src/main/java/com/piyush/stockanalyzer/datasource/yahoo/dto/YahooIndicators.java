package com.piyush.stockanalyzer.datasource.yahoo.dto;

import java.util.List;

public record YahooIndicators(
        List<YahooQuote> quote
) {
}