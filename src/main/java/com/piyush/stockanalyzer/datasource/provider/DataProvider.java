package com.piyush.stockanalyzer.datasource.provider;

import com.piyush.stockanalyzer.analysis.model.StockContext;

public interface DataProvider {

    boolean supports(
            ProviderType providerType
    );

    StockContext fetch(
            String symbol
    );

}