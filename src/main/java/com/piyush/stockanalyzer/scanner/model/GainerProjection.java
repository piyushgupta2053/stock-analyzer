package com.piyush.stockanalyzer.scanner.model;

import java.math.BigDecimal;

public interface GainerProjection {

    String getSymbol();

    BigDecimal getCurrentClose();

    BigDecimal getReferenceClose();

    BigDecimal getGainPercent();

    Long getVolume();
}
