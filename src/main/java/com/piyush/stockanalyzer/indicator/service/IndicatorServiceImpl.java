package com.piyush.stockanalyzer.indicator.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

@Service
public class IndicatorServiceImpl
        implements IndicatorService {

    private static final MathContext MATH_CONTEXT =
            MathContext.DECIMAL64;

    @Override
    public BigDecimal calculateLatestEma(
            List<BigDecimal> closes,
            int period
    ) {
        if (period <= 0) {
            throw new IllegalArgumentException("period must be greater than 0");
        }

        if (closes == null || closes.size() < period) {
            return null;
        }

        BigDecimal ema =
                calculateSma(closes.subList(0, period));

        BigDecimal multiplier =
                BigDecimal.valueOf(2)
                        .divide(
                                BigDecimal.valueOf(period + 1L),
                                MATH_CONTEXT
                        );

        BigDecimal oneMinusMultiplier =
                BigDecimal.ONE.subtract(multiplier, MATH_CONTEXT);

        for (int index = period; index < closes.size(); index++) {
            BigDecimal close =
                    closes.get(index);

            ema =
                    close.multiply(multiplier, MATH_CONTEXT)
                            .add(
                                    ema.multiply(oneMinusMultiplier, MATH_CONTEXT),
                                    MATH_CONTEXT
                            );
        }

        return ema.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSma(
            List<BigDecimal> closes
    ) {
        BigDecimal total =
                closes
                        .stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(closes.size()),
                MATH_CONTEXT
        );
    }
}
