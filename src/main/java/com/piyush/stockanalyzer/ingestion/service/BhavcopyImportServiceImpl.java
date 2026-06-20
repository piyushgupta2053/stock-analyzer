package com.piyush.stockanalyzer.ingestion.service;

import com.piyush.stockanalyzer.ingestion.config.BhavcopyProperties;
import com.piyush.stockanalyzer.ingestion.downloader.BhavcopyDownloader;
import com.piyush.stockanalyzer.ingestion.downloader.ZipExtractor;
import com.piyush.stockanalyzer.ingestion.exception.BhavcopyImportException;
import com.piyush.stockanalyzer.ingestion.model.BhavcopyRow;
import com.piyush.stockanalyzer.ingestion.model.ImportResult;
import com.piyush.stockanalyzer.ingestion.parser.BhavcopyParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class BhavcopyImportServiceImpl
        implements BhavcopyImportService {

    private static final Logger log =
            LoggerFactory.getLogger(BhavcopyImportServiceImpl.class);

    private final BhavcopyProperties bhavcopyProperties;

    private final BhavcopyDownloader bhavcopyDownloader;

    private final ZipExtractor zipExtractor;

    private final BhavcopyParser bhavcopyParser;

    private final JdbcTemplate jdbcTemplate;

    public BhavcopyImportServiceImpl(
            BhavcopyProperties bhavcopyProperties,
            BhavcopyDownloader bhavcopyDownloader,
            ZipExtractor zipExtractor,
            BhavcopyParser bhavcopyParser,
            JdbcTemplate jdbcTemplate
    ) {
        this.bhavcopyProperties = bhavcopyProperties;
        this.bhavcopyDownloader = bhavcopyDownloader;
        this.zipExtractor = zipExtractor;
        this.bhavcopyParser = bhavcopyParser;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public ImportResult importBhavcopy(
            LocalDate tradeDate
    ) {
        try {
            log.info("Bhavcopy Import Started");
            log.info("Trade Date: {}", tradeDate);

            String downloadUrl =
                    buildBhavcopyUrl(tradeDate);

            log.info("Generated Bhavcopy URL: {}", downloadUrl);
            log.info("Download Started");

            Path zipFile =
                    bhavcopyDownloader.download(downloadUrl);

            log.info("Download Completed: {}", zipFile);

            Path csvFile =
                    zipExtractor.extract(zipFile);

            log.info("ZIP Extracted: {}", csvFile);

            List<BhavcopyRow> rows =
                    bhavcopyParser.parse(csvFile);

            log.info("Rows Parsed: {}", rows.size());

            saveStocks(rows);

            int rowsImported =
                    savePriceHistory(rows);

            int rowsSkipped =
                    rows.size() - rowsImported;

            log.info("Bhavcopy Import Completed");
            log.info("Rows Processed: {}", rows.size());
            log.info("Rows Inserted: {}", rowsImported);
            log.info("Rows Updated: {}", 0);
            log.info("Rows Skipped: {}", rowsSkipped);

            return new ImportResult(
                    "SUCCESS",
                    rowsImported,
                    rowsSkipped
            );
        } catch (BhavcopyImportException exception) {
            log.error("Import failed", exception);
            throw exception;
        } catch (Exception exception) {
            log.error("Import failed", exception);
            throw new BhavcopyImportException(
                    "Bhavcopy import failed",
                    exception
            );
        }
    }

    private void saveStocks(
            List<BhavcopyRow> rows
    ) {
        String sql =
                """
                INSERT INTO stocks(symbol)
                VALUES (?)
                ON CONFLICT (symbol) DO NOTHING
                """;

        List<Object[]> symbols =
                rows
                        .stream()
                        .map(BhavcopyRow::symbol)
                        .distinct()
                        .map(symbol -> new Object[]{symbol})
                        .toList();

        jdbcTemplate.batchUpdate(sql, symbols);
    }

    private int savePriceHistory(
            List<BhavcopyRow> rows
    ) {
        String sql =
                """
                INSERT INTO price_history(
                    symbol,
                    trade_date,
                    open_price,
                    high_price,
                    low_price,
                    close_price,
                    volume
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (symbol, trade_date) DO NOTHING
                """;

        int[][] updateCounts =
                jdbcTemplate.batchUpdate(
                        sql,
                        rows,
                        500,
                        (preparedStatement, row) -> {
                            preparedStatement.setString(1, row.symbol());
                            preparedStatement.setDate(2, Date.valueOf(row.tradeDate()));
                            preparedStatement.setBigDecimal(3, row.open());
                            preparedStatement.setBigDecimal(4, row.high());
                            preparedStatement.setBigDecimal(5, row.low());
                            preparedStatement.setBigDecimal(6, row.close());
                            if (row.volume() == null) {
                                preparedStatement.setObject(7, null);
                            } else {
                                preparedStatement.setLong(7, row.volume());
                            }
                        }
                );

        int imported =
                0;

        for (int[] batchCounts : updateCounts) {
            for (int updateCount : batchCounts) {
                if (updateCount > 0) {
                    imported += updateCount;
                }
            }
        }

        return imported;
    }

    private String buildBhavcopyUrl(
            LocalDate tradeDate
    ) {
        if (tradeDate == null) {
            throw new BhavcopyImportException(
                    "tradeDate is required"
            );
        }

        String urlTemplate =
                bhavcopyProperties.urlTemplate();

        if (urlTemplate == null || urlTemplate.isBlank()) {
            throw new BhavcopyImportException(
                    "bhavcopy.url-template is not configured"
            );
        }

        String formattedDate =
                tradeDate.format(DateTimeFormatter.BASIC_ISO_DATE);

        return String.format(
                urlTemplate,
                formattedDate
        );
    }
}
