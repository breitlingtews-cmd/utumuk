package com.utum.soiltest.util;

import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 土中易溶盐过程数据结果计算。
 */
public final class SoilSolubleSaltProcessCalculator {

    private static final BigDecimal SAMPLE_FACTOR = BigDecimal.valueOf(20);
    private static final BigDecimal SOIL_WATER_RATIO = BigDecimal.valueOf(5);
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal WATER_CONTENT_FACTOR = BigDecimal.valueOf(0.01);
    private static final BigDecimal PERCENT_DIVISOR = BigDecimal.valueOf(10000);

    private static final BigDecimal HCO3_EQUIVALENT = BigDecimal.valueOf(61.02);
    private static final BigDecimal CL_EQUIVALENT = BigDecimal.valueOf(35.46);
    private static final BigDecimal CA_EQUIVALENT = BigDecimal.valueOf(40.08);
    private static final BigDecimal MG_EQUIVALENT = BigDecimal.valueOf(24.31);
    private static final BigDecimal SO4_EQUIVALENT = BigDecimal.valueOf(96.06);
    private static final BigDecimal CO3_EQUIVALENT = BigDecimal.valueOf(60);

    private SoilSolubleSaltProcessCalculator() {
    }

    public static void fillCalculatedFields(GeoSoilSolubleSaltProcess data) {
        if (data == null) {
            return;
        }
        applyResult(data, "co3", baseMolar(data, "co3"), CO3_EQUIVALENT);
        applyResult(data, "hco3Methyl", baseMolar(data, "hco3Methyl"), HCO3_EQUIVALENT);
        applyResult(data, "cl", baseMolar(data, "cl"), CL_EQUIVALENT);
        applyResult(data, "so4", baseMolar(data, "so4"), SO4_EQUIVALENT);
        applyResult(data, "ca", baseMolar(data, "ca"), CA_EQUIVALENT);
        applyResult(data, "mg", baseMolar(data, "mg"), MG_EQUIVALENT);
    }

    private static void applyResult(GeoSoilSolubleSaltProcess data, String key,
                                    BigDecimal baseMolar, BigDecimal equivalent) {
        BigDecimal massMolar = null;
        BigDecimal percent = null;
        BigDecimal mgKg = null;
        if (baseMolar != null && data.getWaterContent() != null) {
            BigDecimal dilutedMolar = baseMolar.multiply(dilutionFactor(data, key));
            BigDecimal rawMassMolar = SOIL_WATER_RATIO
                    .multiply(ONE.add(WATER_CONTENT_FACTOR.multiply(data.getWaterContent())))
                    .multiply(dilutedMolar);
            massMolar = scaleMass(rawMassMolar);
            percent = scalePercent(rawMassMolar.multiply(equivalent).divide(PERCENT_DIVISOR, 12, RoundingMode.HALF_UP));
            mgKg = scaleMass(rawMassMolar.multiply(equivalent));
        }

        switch (key) {
            case "co3":
                data.setCo3MmolKg(massMolar);
                data.setCo3Percent(percent);
                data.setCo3MgKg(mgKg);
                break;
            case "hco3Methyl":
                data.setHco3MmolKg(massMolar);
                data.setHco3Percent(percent);
                data.setHco3MgKg(mgKg);
                break;
            case "cl":
                data.setClMmolKg(massMolar);
                data.setClPercent(percent);
                data.setClMgKg(mgKg);
                break;
            case "so4":
                data.setSo4MmolKg(massMolar);
                data.setSo4Percent(percent);
                data.setSo4MgKg(mgKg);
                break;
            case "ca":
                data.setCaMmolKg(massMolar);
                data.setCaPercent(percent);
                data.setCaMgKg(mgKg);
                break;
            case "mg":
                data.setMgMmolKg(massMolar);
                data.setMgPercent(percent);
                data.setMgMgKg(mgKg);
                break;
            default:
                break;
        }
    }

    private static BigDecimal baseMolar(GeoSoilSolubleSaltProcess data, String key) {
        if ("mg".equals(key)) {
            return subtract(baseMolar(data, "totalAlkali"), baseMolar(data, "ca"));
        }
        BigDecimal vAvg = averageVolume(data, key);
        BigDecimal molar = concentration(data, key);
        return vAvg == null || molar == null ? null : SAMPLE_FACTOR.multiply(vAvg).multiply(molar);
    }

    private static BigDecimal averageVolume(GeoSoilSolubleSaltProcess data, String key) {
        if ("hco3Methyl".equals(key) || "co3".equals(key)) {
            BigDecimal v2 = rawAverage(data.getHco3MethylInitA(), data.getHco3MethylFinalA(),
                    data.getHco3MethylInitB(), data.getHco3MethylFinalB());
            if (v2 == null) {
                return null;
            }
            BigDecimal v1 = rawAverage(data.getHco3PhenolInitA(), data.getHco3PhenolFinalA(),
                    data.getHco3PhenolInitB(), data.getHco3PhenolFinalB());
            if (v1 == null || v1.compareTo(BigDecimal.ZERO) == 0) {
                return "hco3Methyl".equals(key) ? v2 : BigDecimal.ZERO;
            }
            if ("hco3Methyl".equals(key)) {
                return v1.compareTo(v2) < 0 ? v2.subtract(v1) : BigDecimal.ZERO;
            }
            return v1.compareTo(v2) > 0 ? v2.multiply(BigDecimal.valueOf(2)) : v1.multiply(BigDecimal.valueOf(2));
        }

        BigDecimal raw = rawAverageByKey(data, key);
        if (raw == null) {
            return null;
        }
        if ("cl".equals(key)) {
            return subtract(raw, difference(data.getClBlankInit(), data.getClBlankFinal()));
        }
        if ("so4".equals(key)) {
            BigDecimal total = averageVolume(data, "totalAlkali");
            BigDecimal blank = difference(data.getSo4BlankInit(), data.getSo4BlankFinal());
            return total == null || blank == null ? null : total.add(blank).subtract(raw);
        }
        return raw;
    }

    private static BigDecimal rawAverageByKey(GeoSoilSolubleSaltProcess data, String key) {
        switch (key) {
            case "totalAlkali":
                return rawAverage(data.getTotalAlkaliInitA(), data.getTotalAlkaliFinalA(),
                        data.getTotalAlkaliInitB(), data.getTotalAlkaliFinalB());
            case "ca":
                return rawAverage(data.getCaInitA(), data.getCaFinalA(),
                        data.getCaInitB(), data.getCaFinalB());
            case "cl":
                return rawAverage(data.getClInitA(), data.getClFinalA(),
                        data.getClInitB(), data.getClFinalB());
            case "so4":
                return rawAverage(data.getSo4InitA(), data.getSo4FinalA(),
                        data.getSo4InitB(), data.getSo4FinalB());
            default:
                return null;
        }
    }

    private static BigDecimal concentration(GeoSoilSolubleSaltProcess data, String key) {
        switch (key) {
            case "hco3Methyl":
                return data.getHco3MethylMolar();
            case "cl":
                return data.getClMolar();
            case "totalAlkali":
                return data.getTotalAlkaliMolar();
            case "ca":
                return data.getCaMolar();
            case "so4":
                return data.getSo4Molar();
            case "co3":
                return data.getCo3Molar();
            default:
                return null;
        }
    }

    private static BigDecimal dilutionFactor(GeoSoilSolubleSaltProcess data, String key) {
        switch (key) {
            case "hco3Methyl":
                return WaterSoilDilutionFactorHelper.value(data.getHco3MethylDilutionFactor());
            case "cl":
                return WaterSoilDilutionFactorHelper.value(data.getClDilutionFactor());
            case "totalAlkali":
                return WaterSoilDilutionFactorHelper.value(data.getTotalAlkaliDilutionFactor());
            case "ca":
                return WaterSoilDilutionFactorHelper.value(data.getCaDilutionFactor());
            case "mg":
                return WaterSoilDilutionFactorHelper.value(data.getMgDilutionFactor());
            case "so4":
                return WaterSoilDilutionFactorHelper.value(data.getSo4DilutionFactor());
            case "co3":
                return WaterSoilDilutionFactorHelper.value(data.getCo3DilutionFactor());
            default:
                return BigDecimal.ONE;
        }
    }

    private static BigDecimal rawAverage(BigDecimal initA, BigDecimal finalA, BigDecimal initB, BigDecimal finalB) {
        if (initA == null || finalA == null || initB == null || finalB == null) {
            return null;
        }
        return finalA.subtract(initA).add(finalB.subtract(initB))
                .divide(BigDecimal.valueOf(2), 10, RoundingMode.HALF_UP);
    }

    private static BigDecimal difference(BigDecimal init, BigDecimal finalValue) {
        return init == null || finalValue == null ? null : finalValue.subtract(init);
    }

    private static BigDecimal subtract(BigDecimal left, BigDecimal right) {
        return left == null || right == null ? null : left.subtract(right);
    }

    private static BigDecimal scaleMass(BigDecimal value) {
        return value == null ? null : value.setScale(6, RoundingMode.HALF_UP);
    }

    private static BigDecimal scalePercent(BigDecimal value) {
        return value == null ? null : value.setScale(8, RoundingMode.HALF_UP);
    }
}
