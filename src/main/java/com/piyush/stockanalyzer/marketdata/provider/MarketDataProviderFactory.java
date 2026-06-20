package com.piyush.stockanalyzer.marketdata.provider;

import org.springframework.stereotype.Component;

@Component
public class MarketDataProviderFactory {

    private final YahooFinanceProvider yahooProvider;

    public MarketDataProviderFactory(
            YahooFinanceProvider yahooProvider
    ) {
        this.yahooProvider = yahooProvider;
    }

    public MarketDataProvider getProvider(
            ProviderType providerType
    ) {

        return switch (providerType) {

            case YAHOO -> yahooProvider;

            default -> throw new RuntimeException(
                    "Provider not implemented"
            );
        };
    }
}