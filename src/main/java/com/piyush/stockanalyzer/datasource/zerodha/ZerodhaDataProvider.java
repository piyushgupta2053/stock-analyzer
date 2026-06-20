package com.piyush.stockanalyzer.datasource.zerodha;

import com.piyush.stockanalyzer.analysis.model.StockContext;
import com.piyush.stockanalyzer.datasource.provider.DataProvider;
import com.piyush.stockanalyzer.datasource.provider.ProviderType;
import org.springframework.stereotype.Component;

@Component
public class ZerodhaDataProvider
        implements DataProvider {

    @Override
    public boolean supports(
            ProviderType providerType
    ) {
        return providerType == ProviderType.ZERODHA;
    }

    @Override
    public StockContext fetch(
            String symbol
    ) {

        throw new UnsupportedOperationException(
                "Zerodha provider not implemented"
        );
    }
}