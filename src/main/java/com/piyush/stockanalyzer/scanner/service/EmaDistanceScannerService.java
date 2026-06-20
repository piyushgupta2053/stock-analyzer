package com.piyush.stockanalyzer.scanner.service;

import com.piyush.stockanalyzer.scanner.model.EmaDistanceDto;
import com.piyush.stockanalyzer.scanner.model.ScannerSource;

import java.util.List;

public interface EmaDistanceScannerService {

    List<EmaDistanceDto> getEmaDistanceCandidates(
            ScannerSource source
    );
}
