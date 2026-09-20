package com.utum.soiltest.util;

import com.utum.common.exception.ServiceException;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;

import java.math.BigDecimal;

/** Normalizes and validates per-item sample dilution factors. */
public final class WaterSoilDilutionFactorHelper {
    private static final BigDecimal ONE = BigDecimal.ONE;

    private WaterSoilDilutionFactorHelper() {
    }

    public static BigDecimal value(BigDecimal factor) {
        return factor == null ? ONE : factor;
    }

    public static void normalize(GeoWaterCorrosionProcess data) {
        data.setHco3PhenolDilutionFactor(valid(data.getHco3PhenolDilutionFactor()));
        data.setHco3MethylDilutionFactor(valid(data.getHco3MethylDilutionFactor()));
        data.setCo2FreeDilutionFactor(valid(data.getCo2FreeDilutionFactor()));
        data.setClDilutionFactor(valid(data.getClDilutionFactor()));
        data.setTotalAlkaliDilutionFactor(valid(data.getTotalAlkaliDilutionFactor()));
        data.setCaDilutionFactor(valid(data.getCaDilutionFactor()));
        data.setMgDilutionFactor(valid(data.getMgDilutionFactor()));
        data.setSo4DilutionFactor(valid(data.getSo4DilutionFactor()));
        data.setCo2CorrDilutionFactor(valid(data.getCo2CorrDilutionFactor()));
        data.setNh4DilutionFactor(valid(data.getNh4DilutionFactor()));
        data.setOhDilutionFactor(valid(data.getOhDilutionFactor()));
        data.setCo3DilutionFactor(valid(data.getCo3DilutionFactor()));
    }

    public static void normalize(GeoSoilSolubleSaltProcess data) {
        data.setHco3PhenolDilutionFactor(valid(data.getHco3PhenolDilutionFactor()));
        data.setHco3MethylDilutionFactor(valid(data.getHco3MethylDilutionFactor()));
        data.setClDilutionFactor(valid(data.getClDilutionFactor()));
        data.setTotalAlkaliDilutionFactor(valid(data.getTotalAlkaliDilutionFactor()));
        data.setCaDilutionFactor(valid(data.getCaDilutionFactor()));
        data.setMgDilutionFactor(valid(data.getMgDilutionFactor()));
        data.setSo4DilutionFactor(valid(data.getSo4DilutionFactor()));
        data.setCo3DilutionFactor(valid(data.getCo3DilutionFactor()));
    }

    private static BigDecimal valid(BigDecimal factor) {
        BigDecimal result = value(factor);
        if (result.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("样品稀释倍数必须大于0");
        }
        return result;
    }
}
