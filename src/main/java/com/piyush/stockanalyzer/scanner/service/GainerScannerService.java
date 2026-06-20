package com.piyush.stockanalyzer.scanner.service;

import com.piyush.stockanalyzer.scanner.model.GainerDto;

import java.util.List;

public interface GainerScannerService {

    List<GainerDto> getDailyGainers(
            Boolean gainFilter,
            Boolean volumeFilter,
            Boolean emaFilter
    );

    List<GainerDto> getWeeklyGainers(
            Boolean gainFilter,
            Boolean volumeFilter,
            Boolean emaFilter
    );

    List<GainerDto> getMonthlyGainers(
            Boolean gainFilter,
            Boolean volumeFilter,
            Boolean emaFilter
    );
}
