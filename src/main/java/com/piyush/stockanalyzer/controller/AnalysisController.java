package com.piyush.stockanalyzer.controller;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.piyush.stockanalyzer.dto.AnalysisResponse;
import com.piyush.stockanalyzer.dto.CandleResponse;
import com.piyush.stockanalyzer.service.AnalysisService;

@RestController
@RequestMapping("/api/v1/analyze")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(
            AnalysisService analysisService
    ) {
        this.analysisService = analysisService;
    }

    @GetMapping("/{symbol}")
    public AnalysisResponse analyze(
            @PathVariable String symbol
    ) {
        return analysisService.analyze(symbol);
    }

    @GetMapping("/candles/{symbol}")
    public List<CandleResponse> getCandles(
            @PathVariable String symbol
    ) {
        return analysisService.getCandles(symbol);
    }
}