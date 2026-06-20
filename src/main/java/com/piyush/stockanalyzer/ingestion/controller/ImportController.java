package com.piyush.stockanalyzer.ingestion.controller;

import com.piyush.stockanalyzer.ingestion.model.ImportResult;
import com.piyush.stockanalyzer.ingestion.service.BhavcopyImportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/import")
public class ImportController {

    private final BhavcopyImportService bhavcopyImportService;

    public ImportController(
            BhavcopyImportService bhavcopyImportService
    ) {
        this.bhavcopyImportService = bhavcopyImportService;
    }

    @PostMapping("/bhavcopy")
    public ImportResult importBhavcopy(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate tradeDate
    ) {
        return bhavcopyImportService.importBhavcopy(tradeDate);
    }
}
