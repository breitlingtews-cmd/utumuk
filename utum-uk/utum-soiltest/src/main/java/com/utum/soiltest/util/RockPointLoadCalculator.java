package com.utum.soiltest.util;

import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 岩石点荷载试件计算。 */
public final class RockPointLoadCalculator {
    private static final int SCALE = 4;

    private RockPointLoadCalculator() {
    }

    public static void apply(UkProjectRockPointLoadOriginal point) {
        BigDecimal height = point.getFailureHeight();
        BigDecimal width = point.getFailureWidth();
        BigDecimal load = point.getFailureLoad();
        if (!positive(height) || !positive(width) || !positive(load)) {
            clear(point);
            return;
        }

        double deValue = Math.sqrt(4D * height.doubleValue() * width.doubleValue() / Math.PI);
        double uncorrectedValue = load.doubleValue() * 1000D / (deValue * deValue);
        double pointLoadValue = Math.pow(deValue / 50D, 0.4D) * uncorrectedValue;
        double uniaxialValue = 22.82D * Math.pow(pointLoadValue, 0.75D);

        point.setDe(decimal(deValue));
        point.setUncorrectedStrength(decimal(uncorrectedValue));
        point.setPointLoadIndex(decimal(pointLoadValue));
        point.setUniaxialStrength(decimal(uniaxialValue));
    }

    private static boolean positive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    private static BigDecimal decimal(double value) {
        return BigDecimal.valueOf(value).setScale(SCALE, RoundingMode.HALF_UP);
    }

    private static void clear(UkProjectRockPointLoadOriginal point) {
        point.setDe(null);
        point.setUncorrectedStrength(null);
        point.setPointLoadIndex(null);
        point.setUniaxialStrength(null);
    }
}
