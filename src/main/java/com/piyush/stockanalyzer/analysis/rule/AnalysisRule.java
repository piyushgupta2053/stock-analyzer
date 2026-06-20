package com.piyush.stockanalyzer.analysis.rule;

import com.piyush.stockanalyzer.analysis.model.StockContext;

public interface AnalysisRule {

    RuleResult analyze(StockContext context);

}