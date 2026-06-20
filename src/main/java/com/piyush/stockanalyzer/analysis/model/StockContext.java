package com.piyush.stockanalyzer.analysis.model;

import com.piyush.stockanalyzer.marketdata.model.Candle;

import java.util.List;

public class StockContext {

    private String symbol;

    private List<Candle> weekly;

    private List<Candle> daily;

    private List<Candle> fourHour;

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public List<Candle> getWeekly() {
        return weekly;
    }

    public void setWeekly(List<Candle> weekly) {
        this.weekly = weekly;
    }

    public List<Candle> getDaily() {
        return daily;
    }

    public void setDaily(List<Candle> daily) {
        this.daily = daily;
    }

    public List<Candle> getFourHour() {
        return fourHour;
    }

    public void setFourHour(List<Candle> fourHour) {
        this.fourHour = fourHour;
    }
}