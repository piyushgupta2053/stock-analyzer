package com.piyush.stockanalyzer.ingestion.service;

import com.piyush.stockanalyzer.ingestion.model.ImportResult;

import java.time.LocalDate;

public interface BhavcopyImportService {

    ImportResult importBhavcopy(
            LocalDate tradeDate
    );
}
