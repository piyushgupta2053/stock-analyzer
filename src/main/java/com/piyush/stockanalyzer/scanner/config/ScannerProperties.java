package com.piyush.stockanalyzer.scanner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "scanner")
public record ScannerProperties(

        BigDecimal dailyGainerThreshold,

        BigDecimal weeklyGainerThreshold,

        BigDecimal monthlyGainerThreshold,

        Long minVolume,

        Integer emaFastPeriod,

        Integer emaSlowPeriod,

        Boolean enableGainFilter,

        Boolean enableVolumeFilter,

        Boolean enableEmaFilter,

        BigDecimal maxDistanceFromEmaFast,

        BigDecimal maxDistanceFromEmaSlow
) {
}
