package com.piyush.stockanalyzer.dto;

public record AnalysisResponse(
        String symbol,
        String trend,
        Integer score,
        String explanation
) {
}