package com.piyush.stockanalyzer.ingestion.exception;

public class BhavcopyNotAvailableException
        extends RuntimeException {

    public BhavcopyNotAvailableException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
