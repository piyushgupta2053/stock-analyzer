package com.piyush.stockanalyzer.scanner.repository;

import com.piyush.stockanalyzer.entity.PriceHistoryEntity;
import com.piyush.stockanalyzer.scanner.model.GainerProjection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface GainerScannerRepository
        extends Repository<PriceHistoryEntity, Long> {

    @Query(
            value = """
                    WITH ranked AS (
                        SELECT
                            symbol,
                            close_price,
                            volume,
                            ROW_NUMBER() OVER (
                                PARTITION BY symbol
                                ORDER BY trade_date DESC
                            ) AS rn
                        FROM price_history
                        WHERE close_price IS NOT NULL
                    )
                    SELECT
                        current_candle.symbol AS "symbol",
                        current_candle.close_price AS "currentClose",
                        reference_candle.close_price AS "referenceClose",
                        current_candle.volume AS "volume",
                        ROUND(
                            (
                                (
                                    current_candle.close_price
                                    - reference_candle.close_price
                                )
                                / reference_candle.close_price
                                * 100
                            ),
                            2
                        ) AS "gainPercent"
                    FROM ranked current_candle
                    JOIN ranked reference_candle
                        ON current_candle.symbol = reference_candle.symbol
                    WHERE current_candle.rn = 1
                        AND reference_candle.rn = 2
                        AND reference_candle.close_price > 0
                        AND (
                            :enableVolumeFilter = false
                            OR current_candle.volume >= :minVolume
                        )
                        AND (
                            :enableGainFilter = false
                            OR (
                                (
                                    current_candle.close_price
                                    - reference_candle.close_price
                                )
                                / reference_candle.close_price
                                * 100
                            ) >= :threshold
                        )
                    ORDER BY (
                            (
                                current_candle.close_price
                                - reference_candle.close_price
                            )
                            / reference_candle.close_price
                            * 100
                        ) DESC
                    """,
            nativeQuery = true
    )
    List<GainerProjection> findDailyGainers(
            @Param("threshold") BigDecimal threshold,
            @Param("minVolume") Long minVolume,
            @Param("enableGainFilter") Boolean enableGainFilter,
            @Param("enableVolumeFilter") Boolean enableVolumeFilter
    );

    @Query(
            value = """
                    WITH ranked AS (
                        SELECT
                            symbol,
                            close_price,
                            volume,
                            ROW_NUMBER() OVER (
                                PARTITION BY symbol
                                ORDER BY trade_date DESC
                            ) AS rn
                        FROM price_history
                        WHERE close_price IS NOT NULL
                    )
                    SELECT
                        current_candle.symbol AS "symbol",
                        current_candle.close_price AS "currentClose",
                        reference_candle.close_price AS "referenceClose",
                        current_candle.volume AS "volume",
                        ROUND(
                            (
                                (
                                    current_candle.close_price
                                    - reference_candle.close_price
                                )
                                / reference_candle.close_price
                                * 100
                            ),
                            2
                        ) AS "gainPercent"
                    FROM ranked current_candle
                    JOIN ranked reference_candle
                        ON current_candle.symbol = reference_candle.symbol
                    WHERE current_candle.rn = 1
                        AND reference_candle.rn = 6
                        AND reference_candle.close_price > 0
                        AND (
                            :enableVolumeFilter = false
                            OR current_candle.volume >= :minVolume
                        )
                        AND (
                            :enableGainFilter = false
                            OR (
                                (
                                    current_candle.close_price
                                    - reference_candle.close_price
                                )
                                / reference_candle.close_price
                                * 100
                            ) >= :threshold
                        )
                    ORDER BY (
                            (
                                current_candle.close_price
                                - reference_candle.close_price
                            )
                            / reference_candle.close_price
                            * 100
                        ) DESC
                    """,
            nativeQuery = true
    )
    List<GainerProjection> findWeeklyGainers(
            @Param("threshold") BigDecimal threshold,
            @Param("minVolume") Long minVolume,
            @Param("enableGainFilter") Boolean enableGainFilter,
            @Param("enableVolumeFilter") Boolean enableVolumeFilter
    );

    @Query(
            value = """
                    WITH ranked AS (
                        SELECT
                            symbol,
                            close_price,
                            volume,
                            ROW_NUMBER() OVER (
                                PARTITION BY symbol
                                ORDER BY trade_date DESC
                            ) AS rn
                        FROM price_history
                        WHERE close_price IS NOT NULL
                    )
                    SELECT
                        current_candle.symbol AS "symbol",
                        current_candle.close_price AS "currentClose",
                        reference_candle.close_price AS "referenceClose",
                        current_candle.volume AS "volume",
                        ROUND(
                            (
                                (
                                    current_candle.close_price
                                    - reference_candle.close_price
                                )
                                / reference_candle.close_price
                                * 100
                            ),
                            2
                        ) AS "gainPercent"
                    FROM ranked current_candle
                    JOIN ranked reference_candle
                        ON current_candle.symbol = reference_candle.symbol
                    WHERE current_candle.rn = 1
                        AND reference_candle.rn = 21
                        AND reference_candle.close_price > 0
                        AND (
                            :enableVolumeFilter = false
                            OR current_candle.volume >= :minVolume
                        )
                        AND (
                            :enableGainFilter = false
                            OR (
                                (
                                    current_candle.close_price
                                    - reference_candle.close_price
                                )
                                / reference_candle.close_price
                                * 100
                            ) >= :threshold
                        )
                    ORDER BY (
                            (
                                current_candle.close_price
                                - reference_candle.close_price
                            )
                            / reference_candle.close_price
                            * 100
                        ) DESC
                    """,
            nativeQuery = true
    )
    List<GainerProjection> findMonthlyGainers(
            @Param("threshold") BigDecimal threshold,
            @Param("minVolume") Long minVolume,
            @Param("enableGainFilter") Boolean enableGainFilter,
            @Param("enableVolumeFilter") Boolean enableVolumeFilter
    );
}
