package com.piyush.stockanalyzer.datasource.screenshot;

import com.piyush.stockanalyzer.analysis.model.StockContext;

public interface ScreenshotProvider {

    StockContext analyze(
            String imagePath
    );

}