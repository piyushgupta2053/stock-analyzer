package com.piyush.stockanalyzer.service;

import com.piyush.stockanalyzer.analysis.rule.RuleResult;
import com.piyush.stockanalyzer.analysis.trend.TrendRule;
import com.piyush.stockanalyzer.datasource.orchestrator.MarketDataOrchestrator;
import com.piyush.stockanalyzer.dto.AnalysisResponse;
import com.piyush.stockanalyzer.dto.CandleResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalysisServiceImpl
        implements AnalysisService {

    private final MarketDataOrchestrator orchestrator;

    private final TrendRule trendRule;

    public AnalysisServiceImpl(
            MarketDataOrchestrator orchestrator,
            TrendRule trendRule
    ) {

        this.orchestrator = orchestrator;
        this.trendRule = trendRule;
    }

    @Override
    public AnalysisResponse analyze(
            String symbol
    ) {

        var context =
                orchestrator.fetch(symbol);

        RuleResult result =
                trendRule.analyze(context);

        return new AnalysisResponse(
                symbol,
                result.signal().name(),
                (int) result.score(),
                result.explanation()
);
    }

    @Override
    public List<CandleResponse> getCandles(
            String symbol
    ) {

        var context =
                orchestrator.fetch(symbol);

        return context.getDaily()
                .stream()
                .map(
                        candle ->
                                new CandleResponse(
                                        candle.timestamp().toString(),
                                        candle.open(),
                                        candle.high(),
                                        candle.low(),
                                        candle.close(),
                                        candle.volume()
                                )
                )
                .toList();
    }
}