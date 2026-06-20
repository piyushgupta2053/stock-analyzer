package com.piyush.stockanalyzer.common;

public final class SymbolMapper {

    private SymbolMapper() {
    }

    public static String toYahooSymbol(
            String symbol
    ) {

        symbol = symbol.toUpperCase();

        return switch (symbol) {

            case "OLA" -> "OLAELEC.NS";

            default -> symbol + ".NS";
        };
    }
}