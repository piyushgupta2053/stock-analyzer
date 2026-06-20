package com.piyush.stockanalyzer.analysis.rule;

public record RuleResult(
        String ruleName,
        SignalType signal,
        double score,
        String explanation
) {
}