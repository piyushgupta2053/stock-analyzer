package com.piyush.stockanalyzer.ingestion.downloader;

import java.nio.file.Path;

public interface BhavcopyDownloader {

    Path download(
            String downloadUrl
    );
}
