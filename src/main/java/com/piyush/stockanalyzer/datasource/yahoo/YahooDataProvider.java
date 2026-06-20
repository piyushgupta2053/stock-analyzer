package com.piyush.stockanalyzer.datasource.yahoo;

import com.piyush.stockanalyzer.analysis.model.StockContext;
import com.piyush.stockanalyzer.common.SymbolMapper;
import com.piyush.stockanalyzer.datasource.provider.DataProvider;
import com.piyush.stockanalyzer.datasource.provider.ProviderType;
import com.piyush.stockanalyzer.datasource.yahoo.dto.*;
import com.piyush.stockanalyzer.marketdata.model.Candle;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class YahooDataProvider
        implements DataProvider {

    private final RestClient restClient;

    public YahooDataProvider(
            RestClient restClient
    ) {
        this.restClient = restClient;
    }

    @Override
    public boolean supports(
            ProviderType providerType
    ) {
        return providerType == ProviderType.YAHOO;
    }

    @Override
    public StockContext fetch(
            String symbol
    ) {

        String yahooSymbol =
                SymbolMapper.toYahooSymbol(symbol);

        String url =
                "https://query1.finance.yahoo.com/v8/finance/chart/"
                        + yahooSymbol
                        + "?range=1y&interval=1d";

        YahooChartResponse response =
            restClient.get()
                    .uri(url)
                    .header("User-Agent",
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .header("Accept",
                            "application/json")
                    .header("Referer",
                            "https://finance.yahoo.com/")
                    .retrieve()
                    .body(YahooChartResponse.class);

        List<Candle> candles =
                extractCandles(response);

        StockContext context =
                new StockContext();

        context.setSymbol(symbol);

        context.setDaily(candles);

        return context;
    }

    private List<Candle> extractCandles(
            YahooChartResponse response
    ) {

        YahooResult result =
                response.chart()
                        .result()
                        .get(0);

        YahooQuote quote =
                result.indicators()
                        .quote()
                        .get(0);

        List<Candle> candles =
                new ArrayList<>();

        for (int i = 0;
             i < result.timestamp().size();
             i++) {

            if (quote.close().get(i) == null) {
                continue;
            }

            candles.add(
                    new Candle(
                            Instant.ofEpochSecond(
                                    result.timestamp().get(i)
                            ),
                            BigDecimal.valueOf(
                                    quote.open().get(i)
                            ),
                            BigDecimal.valueOf(
                                    quote.high().get(i)
                            ),
                            BigDecimal.valueOf(
                                    quote.low().get(i)
                            ),
                            BigDecimal.valueOf(
                                    quote.close().get(i)
                            ),
                            quote.volume().get(i)
                    )
            );
        }

        return candles;
    }
}