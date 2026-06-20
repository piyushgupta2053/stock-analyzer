package com.piyush.stockanalyzer.scanner.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class ScannerDatabaseConfig {

    @Bean
    public ApplicationRunner scannerIndexInitializer(
            JdbcTemplate jdbcTemplate
    ) {
        return args ->
                jdbcTemplate.execute(
                        """
                        CREATE INDEX IF NOT EXISTS idx_price_history_symbol_date
                        ON price_history(symbol, trade_date DESC)
                        """
                );
    }
}
