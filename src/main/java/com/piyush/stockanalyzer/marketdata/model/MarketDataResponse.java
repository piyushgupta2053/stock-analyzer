package com.piyush.stockanalyzer.marketdata.model;

import java.util.List;

public record MarketDataResponse(
        String symbol,
        List<Candle> dailyCandles
) {
}