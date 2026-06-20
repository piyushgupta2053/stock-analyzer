package com.piyush.stockanalyzer.analysis.trend;

import com.piyush.stockanalyzer.analysis.indicator.EmaCalculator;
import com.piyush.stockanalyzer.analysis.model.StockContext;
import com.piyush.stockanalyzer.analysis.rule.AnalysisRule;
import com.piyush.stockanalyzer.analysis.rule.RuleResult;
import com.piyush.stockanalyzer.analysis.rule.SignalType;
import org.springframework.stereotype.Component;

@Component
public class TrendRule
        implements AnalysisRule {

    private final EmaCalculator emaCalculator;

    public TrendRule(
            EmaCalculator emaCalculator
    ) {
        this.emaCalculator = emaCalculator;
    }

    @Override
    public RuleResult analyze(
            StockContext context
    ) {

        double ema20 =
                emaCalculator.calculate(
                        context.getDaily(),
                        20
                );

        double ema50 =
                emaCalculator.calculate(
                        context.getDaily(),
                        50
                );

        SignalType signal;

        int score;

        if (ema20 > ema50) {

            signal =
                    SignalType.BULLISH;

            score = 75;

        } else if (ema20 < ema50) {

            signal =
                    SignalType.BEARISH;

            score = 25;

        } else {

            signal =
                    SignalType.NEUTRAL;

            score = 50;
        }

        return new RuleResult(
                "TrendRule",
                signal,
                score,
                "EMA20="
                        + ema20
                        + " EMA50="
                        + ema50
        );
    }
}