package com.piyush.stockanalyzer.datasource.orchestrator;

import com.piyush.stockanalyzer.analysis.model.StockContext;
import com.piyush.stockanalyzer.datasource.provider.ProviderRegistry;
import com.piyush.stockanalyzer.datasource.provider.ProviderType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MarketDataOrchestrator {

    private final ProviderRegistry providerRegistry;

    public MarketDataOrchestrator(
            ProviderRegistry providerRegistry
    ) {
        this.providerRegistry = providerRegistry;
    }

    public StockContext fetch(
            String symbol
    ) {

        List<ProviderType> priority =
                List.of(
                        ProviderType.YAHOO,
                        ProviderType.ZERODHA,
                        ProviderType.GROWW
                );

        Exception lastException = null;

        for (ProviderType providerType : priority) {

            try {

                return providerRegistry
                        .getProvider(
                                providerType
                        )
                        .fetch(symbol);

            } catch (Exception ex) {

                System.out.println(
                        "Provider failed: "
                        + providerType
                );

                ex.printStackTrace();

                lastException = ex;
            }
        }

        throw new RuntimeException(
                "No market data provider available",
                lastException
        );
    }
}