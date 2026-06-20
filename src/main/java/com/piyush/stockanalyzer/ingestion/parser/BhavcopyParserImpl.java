package com.piyush.stockanalyzer.ingestion.parser;

import com.piyush.stockanalyzer.ingestion.exception.BhavcopyParseException;
import com.piyush.stockanalyzer.ingestion.model.BhavcopyRow;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class BhavcopyParserImpl
        implements BhavcopyParser {

    private static final DateTimeFormatter NSE_DATE_FORMAT =
            new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("dd-MMM-yyyy")
                    .toFormatter(Locale.ENGLISH);

    @Override
    public List<BhavcopyRow> parse(
            Path csvFile
    ) {
        try {
            List<String> lines =
                    Files.readAllLines(csvFile);

            if (lines.isEmpty()) {
                throw new BhavcopyParseException(
                        "Bhavcopy CSV is empty"
                );
            }

            Map<String, Integer> headers =
                    headerIndexes(parseCsvLine(lines.get(0)));

            validateRequiredHeaders(headers);

            List<BhavcopyRow> rows =
                    new ArrayList<>();

            for (int index = 1; index < lines.size(); index++) {
                if (lines.get(index).isBlank()) {
                    continue;
                }

                List<String> columns =
                        parseCsvLine(lines.get(index));

                rows.add(
                        new BhavcopyRow(
                                get(columns, headers, "TckrSymb"),
                                parseDate(get(columns, headers, "TradDt")),
                                parseBigDecimal(get(columns, headers, "OpnPric")),
                                parseBigDecimal(get(columns, headers, "HghPric")),
                                parseBigDecimal(get(columns, headers, "LwPric")),
                                parseBigDecimal(get(columns, headers, "ClsPric")),
                                parseLong(get(columns, headers, "TtlTradgVol"))
                        )
                );
            }

            return rows;
        } catch (BhavcopyParseException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BhavcopyParseException(
                    "Failed to parse Bhavcopy CSV",
                    exception
            );
        }
    }

    private Map<String, Integer> headerIndexes(
            List<String> headers
    ) {
        Map<String, Integer> headerIndexes =
                new HashMap<>();

        for (int index = 0; index < headers.size(); index++) {
            headerIndexes.put(headers.get(index).trim(), index);
        }

        return headerIndexes;
    }

    private void validateRequiredHeaders(
            Map<String, Integer> headers
    ) {
        List<String> requiredHeaders =
                List.of(
                        "TckrSymb",
                        "TradDt",
                        "OpnPric",
                        "HghPric",
                        "LwPric",
                        "ClsPric",
                        "TtlTradgVol"
                );

        List<String> missingHeaders =
                requiredHeaders
                        .stream()
                        .filter(header -> !headers.containsKey(header))
                        .toList();

        if (!missingHeaders.isEmpty()) {
            throw new BhavcopyParseException(
                    "Missing required Bhavcopy CSV columns: " + missingHeaders
            );
        }
    }

    private String get(
            List<String> columns,
            Map<String, Integer> headers,
            String header
    ) {
        int index =
                headers.get(header);

        if (index >= columns.size()) {
            return "";
        }

        return columns.get(index).trim();
    }

    private BigDecimal parseBigDecimal(
            String value
    ) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return new BigDecimal(value.replace(",", ""));
    }

    private Long parseLong(
            String value
    ) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return Long.parseLong(value.replace(",", ""));
    }

    private LocalDate parseDate(
            String value
    ) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {
            return LocalDate.parse(value, NSE_DATE_FORMAT);
        }
    }

    private List<String> parseCsvLine(
            String line
    ) {
        List<String> values =
                new ArrayList<>();

        StringBuilder current =
                new StringBuilder();

        boolean quoted =
                false;

        for (int index = 0; index < line.length(); index++) {
            char character =
                    line.charAt(index);

            if (character == '"') {
                if (quoted
                        && index + 1 < line.length()
                        && line.charAt(index + 1) == '"') {
                    current.append('"');
                    index++;
                } else {
                    quoted = !quoted;
                }
            } else if (character == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }

        values.add(current.toString());

        return values;
    }
}
