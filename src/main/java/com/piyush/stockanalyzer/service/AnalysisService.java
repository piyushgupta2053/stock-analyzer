package com.piyush.stockanalyzer.service;

import java.util.List;

import com.piyush.stockanalyzer.dto.AnalysisResponse;
import com.piyush.stockanalyzer.dto.CandleResponse;

public interface AnalysisService {

    AnalysisResponse analyze(String symbol);

    List<CandleResponse> getCandles(
        String symbol
);

}