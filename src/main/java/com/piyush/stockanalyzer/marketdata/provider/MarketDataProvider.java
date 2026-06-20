package com.piyush.stockanalyzer.marketdata.provider;

import com.piyush.stockanalyzer.analysis.model.StockContext;
import com.piyush.stockanalyzer.marketdata.model.Candle;

import java.util.List;

public interface MarketDataProvider {

    StockContext fetch(String symbol);

    List<Candle> getDailyCandles(String symbol);
}