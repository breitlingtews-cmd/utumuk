package com.utum.soiltest.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import com.utum.common.exception.ServiceException;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;

/** Calculates derived values from explicitly entered raw process data. */
public final class WaterSoilProcessInputCalculator {
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final int SCALE = 8;
    private static final int WEIGHT_SCALE = 2;
    private static final int WATER_CONTENT_SCALE = 1;

    private WaterSoilProcessInputCalculator() {
    }

    public static void fillWaterContent(GeoSoilSolubleSaltProcess data) {
        BigDecimal wetWithBox = scale(data.getWetSoilBoxWeight(), WEIGHT_SCALE);
        BigDecimal dryWithBox = scale(data.getDrySoilBoxWeight(), WEIGHT_SCALE);
        BigDecimal boxWeight = scale(data.getBoxWeight(), WEIGHT_SCALE);
        data.setWetSoilBoxWeight(wetWithBox);
        data.setDrySoilBoxWeight(dryWithBox);
        data.setBoxWeight(boxWeight);

        if (data.getWaterContent() != null) {
            data.setWaterContent(scale(data.getWaterContent(), WATER_CONTENT_SCALE));
            return;
        }
        if (wetWithBox == null && dryWithBox == null && boxWeight == null) {
            return;
        }
        if (wetWithBox == null || dryWithBox == null || boxWeight == null) {
            data.setWaterContent(null);
            return;
        }

        BigDecimal wetSoil = wetWithBox.subtract(boxWeight);
        BigDecimal drySoil = dryWithBox.subtract(boxWeight);
        if (drySoil.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("干土重（含盒）必须大于盒重");
        }
        if (wetSoil.compareTo(drySoil) < 0) {
            throw new ServiceException("湿土质量不能小于干土质量");
        }

        BigDecimal waterContent = wetSoil.subtract(drySoil)
                .multiply(ONE_HUNDRED)
                .divide(drySoil, SCALE, RoundingMode.HALF_UP)
                .setScale(WATER_CONTENT_SCALE, RoundingMode.HALF_UP);
        data.setWaterContent(waterContent);
    }

    private static BigDecimal scale(BigDecimal value, int scale) {
        return value == null ? null : value.setScale(scale, RoundingMode.HALF_UP);
    }
}
