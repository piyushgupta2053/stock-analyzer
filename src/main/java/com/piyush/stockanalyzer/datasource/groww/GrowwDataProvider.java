package com.piyush.stockanalyzer.datasource.groww;

import com.piyush.stockanalyzer.analysis.model.StockContext;
import com.piyush.stockanalyzer.datasource.provider.DataProvider;
import com.piyush.stockanalyzer.datasource.provider.ProviderType;
import org.springframework.stereotype.Component;

@Component
public class GrowwDataProvider
        implements DataProvider {

    @Override
    public boolean supports(
            ProviderType providerType
    ) {
        return providerType == ProviderType.GROWW;
    }

    @Override
    public StockContext fetch(
            String symbol
    ) {

        throw new UnsupportedOperationException(
                "Groww provider not implemented"
        );
    }
}