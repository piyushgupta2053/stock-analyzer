package com.piyush.stockanalyzer.ingestion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bhavcopy")
public record BhavcopyProperties(

        String urlTemplate
) {
}
