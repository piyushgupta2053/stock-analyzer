package com.piyush.stockanalyzer.datasource.csv;

import com.piyush.stockanalyzer.analysis.model.StockContext;

public interface CsvProvider {

    StockContext analyze(
            String csvPath
    );

}