package com.piyush.stockanalyzer.dto;

import com.piyush.stockanalyzer.datasource.DataSourceType;

public record AnalyzeRequest(

        DataSourceType sourceType,

        String symbol,

        String csvFilePath,

        String screenshotPath

) {
}