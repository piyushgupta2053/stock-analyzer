package com.piyush.stockanalyzer.indicator.service;

import java.math.BigDecimal;
import java.util.List;

public interface IndicatorService {

    BigDecimal calculateLatestEma(
            List<BigDecimal> closes,
            int period
    );
}
