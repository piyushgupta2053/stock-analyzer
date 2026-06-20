package com.piyush.stockanalyzer.scanner.service;

import com.piyush.stockanalyzer.scanner.config.ScannerProperties;
import com.piyush.stockanalyzer.scanner.model.EmaDistanceDto;
import com.piyush.stockanalyzer.scanner.model.GainerDto;
import com.piyush.stockanalyzer.scanner.model.ScannerSource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

@Service
public class EmaDistanceScannerServiceImpl
        implements EmaDistanceScannerService {

    private static final MathContext MATH_CONTEXT =
            MathContext.DECIMAL64;

    private static final BigDecimal ONE_HUNDRED =
            BigDecimal.valueOf(100);

    private final GainerScannerService gainerScannerService;

    private final ScannerProperties scannerProperties;

    public EmaDistanceScannerServiceImpl(
            GainerScannerService gainerScannerService,
            ScannerProperties scannerProperties
    ) {
        this.gainerScannerService = gainerScannerService;
        this.scannerProperties = scannerProperties;
    }

    @Override
    public List<EmaDistanceDto> getEmaDistanceCandidates(
            ScannerSource source
    ) {
        List<GainerDto> candidates =
                getSourceCandidates(source);

        BigDecimal maxDistanceFromEmaFast =
                resolveMaxDistance(scannerProperties.maxDistanceFromEmaFast());

        BigDecimal maxDistanceFromEmaSlow =
                resolveMaxDistance(scannerProperties.maxDistanceFromEmaSlow());

        return candidates
                .stream()
                .map(this::toEmaDistanceDto)
                .filter(dto -> dto != null)
                .filter(
                        dto ->
                                dto.distanceFromEmaFast()
                                        .compareTo(maxDistanceFromEmaFast) <= 0
                                        && dto.distanceFromEmaSlow()
                                        .compareTo(maxDistanceFromEmaSlow) <= 0
                )
                .toList();
    }

    private List<GainerDto> getSourceCandidates(
            ScannerSource source
    ) {
        if (source == ScannerSource.DAILY) {
            return gainerScannerService.getDailyGainers(
                    true,
                    false,
                    true
            );
        }

        if (source == ScannerSource.MONTHLY) {
            return gainerScannerService.getMonthlyGainers(
                    true,
                    false,
                    true
            );
        }

        return gainerScannerService.getWeeklyGainers(
                true,
                false,
                true
        );
    }

    private EmaDistanceDto toEmaDistanceDto(
            GainerDto gainer
    ) {
        if (gainer.emaFast() == null || gainer.emaSlow() == null) {
            return null;
        }

        BigDecimal distanceFromEmaFast =
                calculateDistance(
                        gainer.currentClose(),
                        gainer.emaFast()
                );

        BigDecimal distanceFromEmaSlow =
                calculateDistance(
                        gainer.currentClose(),
                        gainer.emaSlow()
                );

        if (distanceFromEmaFast == null || distanceFromEmaSlow == null) {
            return null;
        }

        return new EmaDistanceDto(
                gainer.symbol(),
                gainer.currentClose(),
                gainer.referenceClose(),
                gainer.gainPercent(),
                gainer.emaFast(),
                gainer.emaSlow(),
                distanceFromEmaFast,
                distanceFromEmaSlow
        );
    }

    private BigDecimal calculateDistance(
            BigDecimal currentClose,
            BigDecimal ema
    ) {
        if (currentClose == null
                || ema == null
                || ema.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        return currentClose
                .subtract(ema, MATH_CONTEXT)
                .abs()
                .divide(ema, MATH_CONTEXT)
                .multiply(ONE_HUNDRED, MATH_CONTEXT)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveMaxDistance(
            BigDecimal configuredDistance
    ) {
        if (configuredDistance != null) {
            return configuredDistance;
        }

        return BigDecimal.ZERO;
    }
}
