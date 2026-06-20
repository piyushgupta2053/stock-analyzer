package com.piyush.stockanalyzer.ingestion.parser;

import com.piyush.stockanalyzer.ingestion.model.BhavcopyRow;

import java.nio.file.Path;
import java.util.List;

public interface BhavcopyParser {

    List<BhavcopyRow> parse(
            Path csvFile
    );
}
