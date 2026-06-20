package com.piyush.stockanalyzer.ingestion.downloader;

import com.piyush.stockanalyzer.ingestion.exception.BhavcopyParseException;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Component
public class ZipExtractorImpl
        implements ZipExtractor {

    @Override
    public Path extract(
            Path zipFile
    ) {
        Path extractDir =
                zipFile.getParent().resolve(stripExtension(zipFile.getFileName().toString()));

        try {
            Files.createDirectories(extractDir);

            try (InputStream inputStream = Files.newInputStream(zipFile);
                 ZipInputStream zipInputStream = new ZipInputStream(inputStream)) {

                ZipEntry entry;
                while ((entry = zipInputStream.getNextEntry()) != null) {
                    if (entry.isDirectory()) {
                        continue;
                    }

                    Path target =
                            extractDir.resolve(entry.getName()).normalize();

                    if (!target.startsWith(extractDir)) {
                        throw new BhavcopyParseException(
                                "Unsafe ZIP entry: " + entry.getName()
                        );
                    }

                    Files.createDirectories(target.getParent());
                    Files.copy(zipInputStream, target);

                    if (target.getFileName().toString().toLowerCase().endsWith(".csv")) {
                        return target;
                    }
                }
            }

            throw new BhavcopyParseException(
                    "No CSV file found inside Bhavcopy ZIP"
            );
        } catch (BhavcopyParseException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BhavcopyParseException(
                    "Failed to extract Bhavcopy ZIP",
                    exception
            );
        }
    }

    private String stripExtension(
            String fileName
    ) {
        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex <= 0) {
            return fileName;
        }

        return fileName.substring(0, dotIndex);
    }
}
