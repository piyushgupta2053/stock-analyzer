package com.piyush.stockanalyzer.ingestion.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.util.Map;

@RestControllerAdvice
public class IngestionExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(IngestionExceptionHandler.class);

    @ExceptionHandler({
            BhavcopyDownloadException.class,
            BhavcopyParseException.class,
            BhavcopyImportException.class
    })
    public ResponseEntity<Map<String, String>> handleIngestionFailure(
            RuntimeException exception
    ) {
        log.error("Bhavcopy ingestion failed", exception);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(BhavcopyNotAvailableException.class)
    public ResponseEntity<Map<String, String>> handleNotAvailable(
            BhavcopyNotAvailableException exception
    ) {
        log.warn("Bhavcopy not available", exception);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> handleMissingParameter(
            MissingServletRequestParameterException exception
    ) {
        if ("tradeDate".equals(exception.getParameterName())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "tradeDate is required"));
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleInvalidParameter(
            MethodArgumentTypeMismatchException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", exception.getName() + " is invalid"));
    }
}
