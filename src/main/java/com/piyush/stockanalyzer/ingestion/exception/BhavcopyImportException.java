package com.piyush.stockanalyzer.ingestion.exception;

public class BhavcopyImportException
        extends RuntimeException {

    public BhavcopyImportException(
            String message
    ) {
        super(message);
    }

    public BhavcopyImportException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
