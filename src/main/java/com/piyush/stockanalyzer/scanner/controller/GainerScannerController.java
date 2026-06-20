package com.piyush.stockanalyzer.scanner.controller;

import com.piyush.stockanalyzer.scanner.model.EmaDistanceDto;
import com.piyush.stockanalyzer.scanner.model.GainerDto;
import com.piyush.stockanalyzer.scanner.model.ScannerSource;
import com.piyush.stockanalyzer.scanner.service.EmaDistanceScannerService;
import com.piyush.stockanalyzer.scanner.service.GainerScannerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/scanner")
public class GainerScannerController {

    private final GainerScannerService gainerScannerService;

    private final EmaDistanceScannerService emaDistanceScannerService;

    public GainerScannerController(
            GainerScannerService gainerScannerService,
            EmaDistanceScannerService emaDistanceScannerService
    ) {
        this.gainerScannerService = gainerScannerService;
        this.emaDistanceScannerService = emaDistanceScannerService;
    }

    @GetMapping("/daily-gainers")
    public List<GainerDto> getDailyGainers(
            @RequestParam(required = false) Boolean gainFilter,
            @RequestParam(required = false) Boolean volumeFilter,
            @RequestParam(required = false) Boolean emaFilter
    ) {
        return gainerScannerService.getDailyGainers(
                gainFilter,
                volumeFilter,
                emaFilter
        );
    }

    @GetMapping("/weekly-gainers")
    public List<GainerDto> getWeeklyGainers(
            @RequestParam(required = false) Boolean gainFilter,
            @RequestParam(required = false) Boolean volumeFilter,
            @RequestParam(required = false) Boolean emaFilter
    ) {
        return gainerScannerService.getWeeklyGainers(
                gainFilter,
                volumeFilter,
                emaFilter
        );
    }

    @GetMapping("/monthly-gainers")
    public List<GainerDto> getMonthlyGainers(
            @RequestParam(required = false) Boolean gainFilter,
            @RequestParam(required = false) Boolean volumeFilter,
            @RequestParam(required = false) Boolean emaFilter
    ) {
        return gainerScannerService.getMonthlyGainers(
                gainFilter,
                volumeFilter,
                emaFilter
        );
    }

    @GetMapping("/ema-distance")
    public List<EmaDistanceDto> getEmaDistanceCandidates(
            @RequestParam(required = false) ScannerSource source
    ) {
        ScannerSource sourceToUse =
                source == null
                        ? ScannerSource.WEEKLY
                        : source;

        return emaDistanceScannerService.getEmaDistanceCandidates(sourceToUse);
    }
}
