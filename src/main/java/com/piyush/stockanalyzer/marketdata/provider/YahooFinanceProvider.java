package com.piyush.stockanalyzer.marketdata.provider;

import com.piyush.stockanalyzer.analysis.model.StockContext;
import com.piyush.stockanalyzer.common.SymbolMapper;
import com.piyush.stockanalyzer.marketdata.exception.MarketDataException;
import com.piyush.stockanalyzer.marketdata.model.Candle;
import org.springframework.stereotype.Component;
import yahoofinance.Stock;
import yahoofinance.YahooFinance;
import yahoofinance.histquotes.HistoricalQuote;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@Component
public class YahooFinanceProvider implements MarketDataProvider {

    @Override
    public StockContext fetch(String symbol) {

        StockContext context = new StockContext();
        context.setSymbol(symbol);
        context.setDaily(getDailyCandles(symbol));

        return context;
    }

    @Override
    public List<Candle> getDailyCandles(String symbol) {

        try {

            String yahooSymbol =
                    SymbolMapper.toYahooSymbol(symbol);

            Calendar from = Calendar.getInstance();
            from.add(Calendar.YEAR, -1);

            Stock stock =
                    YahooFinance.get(yahooSymbol);

            List<HistoricalQuote> history =
                    stock.getHistory(from);

            List<Candle> candles =
                    new ArrayList<>();

            for (HistoricalQuote quote : history) {

                if (quote.getClose() == null) {
                    continue;
                }

                candles.add(
                        new Candle(
                                Instant.ofEpochMilli(
                                        quote.getDate().getTimeInMillis()
                                ),
                                quote.getOpen(),
                                quote.getHigh(),
                                quote.getLow(),
                                quote.getClose(),
                                quote.getVolume()
                        )
                );
            }

            return candles;

        } catch (Exception ex) {

            throw new MarketDataException(
                    "Failed to fetch market data for "
                            + symbol,
                    ex
            );
        }
    }
}