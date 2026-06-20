package com.piyush.stockanalyzer.ingestion.exception;

public class BhavcopyDownloadException
        extends RuntimeException {

    public BhavcopyDownloadException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
