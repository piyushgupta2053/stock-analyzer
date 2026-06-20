package com.piyush.stockanalyzer.ingestion.downloader;

import com.piyush.stockanalyzer.ingestion.exception.BhavcopyDownloadException;
import com.piyush.stockanalyzer.ingestion.exception.BhavcopyNotAvailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class BhavcopyDownloaderImpl
        implements BhavcopyDownloader {

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36";

    private static final DateTimeFormatter FILE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final RestClient restClient;

    private final Path tempDir;

    public BhavcopyDownloaderImpl(
            RestClient restClient,
            @Value("${ingestion.temp-dir:temp}") String tempDir
    ) {
        this.restClient = restClient;
        this.tempDir = Path.of(tempDir);
    }

    @Override
    public Path download(
            String downloadUrl
    ) {
        try {
            Files.createDirectories(tempDir);

            byte[] bytes =
                    restClient
                            .get()
                            .uri(URI.create(downloadUrl))
                            .header(HttpHeaders.USER_AGENT, USER_AGENT)
                            .header(HttpHeaders.ACCEPT, "application/zip,*/*")
                            .retrieve()
                            .body(byte[].class);

            if (bytes == null || bytes.length == 0) {
                throw new BhavcopyDownloadException(
                        "Downloaded Bhavcopy ZIP is empty",
                        null
                );
            }

            Path zipFile =
                    tempDir.resolve(
                            "bhavcopy-"
                                    + FILE_TIME_FORMAT.format(LocalDateTime.now())
                                    + ".zip"
                    );

            Files.write(zipFile, bytes);

            return zipFile;
        } catch (BhavcopyDownloadException exception) {
            throw exception;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new BhavcopyNotAvailableException(
                    "Bhavcopy not available for trade date",
                    exception
            );
        } catch (Exception exception) {
            throw new BhavcopyDownloadException(
                    "Failed to download Bhavcopy ZIP",
                    exception
            );
        }
    }
}
