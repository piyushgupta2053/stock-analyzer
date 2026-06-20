package com.piyush.stockanalyzer.scanner.service;

import com.piyush.stockanalyzer.entity.PriceHistoryEntity;
import com.piyush.stockanalyzer.indicator.service.IndicatorService;
import com.piyush.stockanalyzer.repository.PriceHistoryRepository;
import com.piyush.stockanalyzer.scanner.config.ScannerProperties;
import com.piyush.stockanalyzer.scanner.model.GainerDto;
import com.piyush.stockanalyzer.scanner.model.GainerProjection;
import com.piyush.stockanalyzer.scanner.repository.GainerScannerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class GainerScannerServiceImpl
        implements GainerScannerService {

    private static final Logger log =
            LoggerFactory.getLogger(GainerScannerServiceImpl.class);

    private final GainerScannerRepository gainerScannerRepository;

    private final PriceHistoryRepository priceHistoryRepository;

    private final IndicatorService indicatorService;

    private final ScannerProperties scannerProperties;

    public GainerScannerServiceImpl(
            GainerScannerRepository gainerScannerRepository,
            PriceHistoryRepository priceHistoryRepository,
            IndicatorService indicatorService,
            ScannerProperties scannerProperties
    ) {
        this.gainerScannerRepository = gainerScannerRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.indicatorService = indicatorService;
        this.scannerProperties = scannerProperties;
    }

    @Override
    public List<GainerDto> getDailyGainers(
            Boolean gainFilter,
            Boolean volumeFilter,
            Boolean emaFilter
    ) {
        log.info("Daily Gainers Scan Started");

        BigDecimal thresholdToUse =
                resolveThreshold(
                        scannerProperties.dailyGainerThreshold()
                );

        boolean gainFilterEnabled =
                resolveFilter(
                        gainFilter,
                        scannerProperties.enableGainFilter()
                );

        boolean volumeFilterEnabled =
                resolveFilter(
                        volumeFilter,
                        scannerProperties.enableVolumeFilter()
                );

        boolean emaFilterEnabled =
                resolveFilter(
                        emaFilter,
                        scannerProperties.enableEmaFilter()
                );

        log.info("Threshold Used: {}", thresholdToUse);
        log.info("Gain Filter Enabled: {}", gainFilterEnabled);
        log.info("Volume Filter Enabled: {}", volumeFilterEnabled);
        log.info("EMA Filter Enabled: {}", emaFilterEnabled);

        List<GainerDto> gainers =
                toDtos(
                        gainerScannerRepository.findDailyGainers(
                                thresholdToUse,
                                resolveMinVolume(),
                                gainFilterEnabled,
                                volumeFilterEnabled
                        ),
                        emaFilterEnabled
                );

        log.info("Rows Returned: {}", gainers.size());
        log.info("Daily Gainers Scan Completed");

        return gainers;
    }

    @Override
    public List<GainerDto> getWeeklyGainers(
            Boolean gainFilter,
            Boolean volumeFilter,
            Boolean emaFilter
    ) {
        log.info("Weekly Gainers Scan Started");

        BigDecimal thresholdToUse =
                resolveThreshold(
                        scannerProperties.weeklyGainerThreshold()
                );

        boolean gainFilterEnabled =
                resolveFilter(
                        gainFilter,
                        scannerProperties.enableGainFilter()
                );

        boolean volumeFilterEnabled =
                resolveFilter(
                        volumeFilter,
                        scannerProperties.enableVolumeFilter()
                );

        boolean emaFilterEnabled =
                resolveFilter(
                        emaFilter,
                        scannerProperties.enableEmaFilter()
                );

        log.info("Threshold Used: {}", thresholdToUse);
        log.info("Gain Filter Enabled: {}", gainFilterEnabled);
        log.info("Volume Filter Enabled: {}", volumeFilterEnabled);
        log.info("EMA Filter Enabled: {}", emaFilterEnabled);

        List<GainerDto> gainers =
                toDtos(
                        gainerScannerRepository.findWeeklyGainers(
                                thresholdToUse,
                                resolveMinVolume(),
                                gainFilterEnabled,
                                volumeFilterEnabled
                        ),
                        emaFilterEnabled
                );

        log.info("Rows Returned: {}", gainers.size());
        log.info("Weekly Gainers Scan Completed");

        return gainers;
    }

    @Override
    public List<GainerDto> getMonthlyGainers(
            Boolean gainFilter,
            Boolean volumeFilter,
            Boolean emaFilter
    ) {
        log.info("Monthly Gainers Scan Started");

        BigDecimal thresholdToUse =
                resolveThreshold(
                        scannerProperties.monthlyGainerThreshold()
                );

        boolean gainFilterEnabled =
                resolveFilter(
                        gainFilter,
                        scannerProperties.enableGainFilter()
                );

        boolean volumeFilterEnabled =
                resolveFilter(
                        volumeFilter,
                        scannerProperties.enableVolumeFilter()
                );

        boolean emaFilterEnabled =
                resolveFilter(
                        emaFilter,
                        scannerProperties.enableEmaFilter()
                );

        log.info("Threshold Used: {}", thresholdToUse);
        log.info("Gain Filter Enabled: {}", gainFilterEnabled);
        log.info("Volume Filter Enabled: {}", volumeFilterEnabled);
        log.info("EMA Filter Enabled: {}", emaFilterEnabled);

        List<GainerDto> gainers =
                toDtos(
                        gainerScannerRepository.findMonthlyGainers(
                                thresholdToUse,
                                resolveMinVolume(),
                                gainFilterEnabled,
                                volumeFilterEnabled
                        ),
                        emaFilterEnabled
                );

        log.info("Rows Returned: {}", gainers.size());
        log.info("Monthly Gainers Scan Completed");

        return gainers;
    }

    private BigDecimal resolveThreshold(
            BigDecimal configuredThreshold
    ) {
        if (configuredThreshold != null) {
            return configuredThreshold;
        }

        return BigDecimal.ZERO;
    }

    private boolean resolveFilter(
            Boolean requestedFilter,
            Boolean configuredFilter
    ) {
        if (requestedFilter != null) {
            return requestedFilter;
        }

        return enabled(configuredFilter);
    }

    private boolean enabled(
            Boolean value
    ) {
        return Boolean.TRUE.equals(value);
    }

    private Long resolveMinVolume() {
        if (scannerProperties.minVolume() != null) {
            return scannerProperties.minVolume();
        }

        return 0L;
    }

    private List<GainerDto> toDtos(
            List<GainerProjection> projections,
            boolean emaFilterEnabled
    ) {
        return projections
                .stream()
                .map(projection -> toDto(projection, emaFilterEnabled))
                .filter(dto -> dto != null)
                .sorted(
                        Comparator.comparing(
                                GainerDto::gainPercent,
                                Comparator.reverseOrder()
                        )
                )
                .toList();
    }

    private GainerDto toDto(
            GainerProjection projection,
            boolean emaFilterEnabled
    ) {
        BigDecimal emaFast =
                null;

        BigDecimal emaSlow =
                null;

        if (emaFilterEnabled) {
            List<BigDecimal> closes =
                    getLatestClosesOldestFirst(projection.getSymbol());

            int slowPeriod =
                    scannerProperties.emaSlowPeriod();

            if (closes.size() < slowPeriod * 2) {
                return null;
            }

            emaFast =
                    indicatorService.calculateLatestEma(
                            closes,
                            scannerProperties.emaFastPeriod()
                    );

            emaSlow =
                    indicatorService.calculateLatestEma(
                            closes,
                            slowPeriod
                    );

            if (emaFast == null
                    || emaSlow == null
                    || emaFast.compareTo(emaSlow) <= 0) {
                return null;
            }
        }

        return new GainerDto(
                projection.getSymbol(),
                projection.getCurrentClose(),
                projection.getReferenceClose(),
                projection.getGainPercent(),
                projection.getVolume(),
                emaFast,
                emaSlow
        );
    }

    private List<BigDecimal> getLatestClosesOldestFirst(
            String symbol
    ) {
        return priceHistoryRepository
                .findTop50BySymbolOrderByTradeDateDesc(symbol)
                .stream()
                .sorted(Comparator.comparing(PriceHistoryEntity::getTradeDate))
                .map(PriceHistoryEntity::getClosePrice)
                .filter(closePrice -> closePrice != null)
                .toList();
    }
}
