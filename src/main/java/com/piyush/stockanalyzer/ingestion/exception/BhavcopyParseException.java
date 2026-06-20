package com.piyush.stockanalyzer.ingestion.exception;

public class BhavcopyParseException
        extends RuntimeException {

    public BhavcopyParseException(
            String message
    ) {
        super(message);
    }

    public BhavcopyParseException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
