package com.piyush.stockanalyzer.ingestion.model;

public record ImportResult(

        String status,

        Integer rowsImported,

        Integer rowsSkipped
) {
}
