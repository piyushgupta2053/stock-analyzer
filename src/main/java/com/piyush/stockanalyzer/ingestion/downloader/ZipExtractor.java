package com.piyush.stockanalyzer.ingestion.downloader;

import java.nio.file.Path;

public interface ZipExtractor {

    Path extract(
            Path zipFile
    );
}
