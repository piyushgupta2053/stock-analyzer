package com.piyush.stockanalyzer.analysis.indicator;

import com.piyush.stockanalyzer.marketdata.model.Candle;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmaCalculator {

    public double calculate(
            List<Candle> candles,
            int period
    ) {

        if (candles.size() < period) {
            return 0;
        }

        double multiplier =
                2.0 / (period + 1);

        double ema = candles
                .subList(0, period)
                .stream()
                .mapToDouble(
                        candle ->
                                candle.close()
                                        .doubleValue()
                )
                .average()
                .orElse(0);

        for (int i = period;
             i < candles.size();
             i++) {

            double close =
                    candles.get(i)
                            .close()
                            .doubleValue();

            ema =
                    ((close - ema)
                            * multiplier)
                            + ema;
        }

        return ema;
    }
}