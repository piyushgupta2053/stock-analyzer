package com.piyush.stockanalyzer.datasource.provider;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProviderRegistry {

    private final List<DataProvider> providers;

    public ProviderRegistry(
            List<DataProvider> providers
    ) {
        this.providers = providers;
    }

    public DataProvider getProvider(
            ProviderType providerType
    ) {

        return providers.stream()
                .filter(
                        provider ->
                                provider.supports(
                                        providerType
                                )
                )
                .findFirst()
                .orElseThrow(
                        () -> new RuntimeException(
                                "Provider not found: "
                                        + providerType
                        )
                );
    }
}