package com.utum.soiltest.util;

import com.utum.soiltest.domain.GeoWaterCorrosionProcess;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 水腐蚀性过程数据结果计算，包含 HCO3-/OH-/CO3-- 碱度联动。
 */
public final class WaterCorrosionAlkalinityCalculator {

    private static final BigDecimal SAMPLE_FACTOR = BigDecimal.valueOf(20);
    private static final BigDecimal HCO3_EQUIVALENT = BigDecimal.valueOf(61.02);
    private static final BigDecimal CO2_FREE_EQUIVALENT = BigDecimal.valueOf(44);
    private static final BigDecimal CL_EQUIVALENT = BigDecimal.valueOf(35.46);
    private static final BigDecimal CA_EQUIVALENT = BigDecimal.valueOf(20.04);
    private static final BigDecimal MG_EQUIVALENT = BigDecimal.valueOf(12.155);
    private static final BigDecimal SO4_EQUIVALENT = BigDecimal.valueOf(48.03);
    private static final BigDecimal OH_EQUIVALENT = BigDecimal.valueOf(17);
    private static final BigDecimal CO3_EQUIVALENT = BigDecimal.valueOf(30);
    private static final BigDecimal CO2_CORR_EQUIVALENT = BigDecimal.valueOf(22);
    private static final BigDecimal HARDNESS_EQUIVALENT = BigDecimal.valueOf(50.05);
    private static final BigDecimal NH4_MOLAR_MASS = BigDecimal.valueOf(18.04);

    private WaterCorrosionAlkalinityCalculator() {
    }

    public static void fillCalculatedFields(GeoWaterCorrosionProcess data) {
        if (data == null) {
            return;
        }
        fillStandardCalculatedFields(data);
        fillAlkalinityCalculatedFields(data);
    }

    private static void fillStandardCalculatedFields(GeoWaterCorrosionProcess data) {
        BigDecimal co2FreeVAvg = averageDiff(data.getCo2FreeInitA(), data.getCo2FreeFinalA(),
                data.getCo2FreeInitB(), data.getCo2FreeFinalB());
        applyIonCalculatedFields(data, "co2Free", co2FreeVAvg, data.getCo2FreeMolar(), CO2_FREE_EQUIVALENT);

        BigDecimal clVAvg = subtract(averageDiff(data.getClInitA(), data.getClFinalA(),
                data.getClInitB(), data.getClFinalB()), difference(data.getClBlankInit(), data.getClBlankFinal()));
        applyIonCalculatedFields(data, "cl", clVAvg, data.getClMolar(), CL_EQUIVALENT);

        BigDecimal totalAlkaliVAvg = averageDiff(data.getTotalAlkaliInitA(), data.getTotalAlkaliFinalA(),
                data.getTotalAlkaliInitB(), data.getTotalAlkaliFinalB());
        applyIonCalculatedFields(data, "totalAlkali", totalAlkaliVAvg,
                data.getTotalAlkaliMolar(), HARDNESS_EQUIVALENT);

        BigDecimal caVAvg = averageDiff(data.getCaInitA(), data.getCaFinalA(),
                data.getCaInitB(), data.getCaFinalB());
        applyIonCalculatedFields(data, "ca", caVAvg, data.getCaMolar(), CA_EQUIVALENT);

        BigDecimal totalAlkaliBaseMolar = baseMolar(totalAlkaliVAvg, data.getTotalAlkaliMolar());
        BigDecimal caBaseMolar = baseMolar(caVAvg, data.getCaMolar());
        applyBaseMolarCalculatedFields(data, "mg", null, subtract(totalAlkaliBaseMolar, caBaseMolar), MG_EQUIVALENT);

        BigDecimal so4RawVAvg = averageDiff(data.getSo4InitA(), data.getSo4FinalA(),
                data.getSo4InitB(), data.getSo4FinalB());
        BigDecimal so4Blank = difference(data.getSo4BlankInit(), data.getSo4BlankFinal());
        BigDecimal so4VAvg = totalAlkaliVAvg == null || so4Blank == null || so4RawVAvg == null
                ? null
                : totalAlkaliVAvg.add(so4Blank).subtract(so4RawVAvg);
        applyIonCalculatedFields(data, "so4", so4VAvg, data.getSo4Molar(), SO4_EQUIVALENT);

        applyNh4CalculatedFields(data);
    }

    private static void fillAlkalinityCalculatedFields(GeoWaterCorrosionProcess data) {
        BigDecimal hco3PhenolVAvg = averageDiff(data.getHco3PhenolInitA(), data.getHco3PhenolFinalA(),
                data.getHco3PhenolInitB(), data.getHco3PhenolFinalB());
        BigDecimal hco3MethylVAvg = averageDiff(data.getHco3MethylInitA(), data.getHco3MethylFinalA(),
                data.getHco3MethylInitB(), data.getHco3MethylFinalB());
        fillCo2CorrCalculatedFields(data, hco3MethylVAvg);
        if (hco3MethylVAvg == null) {
            clearLinkedFields(data);
            return;
        }

        BigDecimal hco3PhenolV = null;
        BigDecimal hco3MethylV;
        BigDecimal ohV;
        BigDecimal co3V;

        if (isZero(hco3PhenolVAvg)) {
            hco3MethylV = hco3MethylVAvg;
            ohV = null;
            co3V = null;
        } else {
            hco3PhenolV = hco3PhenolVAvg.add(hco3MethylVAvg);
            hco3MethylV = hco3PhenolVAvg.compareTo(hco3MethylVAvg) < 0 ? hco3MethylVAvg.subtract(hco3PhenolVAvg) : BigDecimal.ZERO;
            ohV = hco3PhenolVAvg.compareTo(hco3MethylVAvg) > 0 ? hco3PhenolVAvg.subtract(hco3MethylVAvg) : BigDecimal.ZERO;
            co3V = hco3PhenolVAvg.compareTo(hco3MethylVAvg) > 0 ? hco3MethylVAvg.multiply(BigDecimal.valueOf(2)) : hco3PhenolVAvg.multiply(BigDecimal.valueOf(2));
        }

        applyIonCalculatedFields(data, "hco3Phenol", hco3PhenolV, data.getHco3PhenolMolar(), HCO3_EQUIVALENT);
        applyIonCalculatedFields(data, "hco3Methyl", hco3MethylV, data.getHco3MethylMolar(), HCO3_EQUIVALENT);
        applyIonCalculatedFields(data, "oh", ohV, data.getOhMolar(), OH_EQUIVALENT);
        applyIonCalculatedFields(data, "co3", co3V, data.getCo3Molar(), CO3_EQUIVALENT);
    }

    public static void fillCo2CorrCalculatedFields(GeoWaterCorrosionProcess data) {
        if (data == null) {
            return;
        }
        BigDecimal hco3MethylVAvg = averageDiff(data.getHco3MethylInitA(), data.getHco3MethylFinalA(),
                data.getHco3MethylInitB(), data.getHco3MethylFinalB());
        fillCo2CorrCalculatedFields(data, hco3MethylVAvg);
    }

    public static BigDecimal getTemporaryHardness(GeoWaterCorrosionProcess data) {
        if (data == null) {
            return null;
        }
        BigDecimal hco3PhenolVAvg = averageDiff(data.getHco3PhenolInitA(), data.getHco3PhenolFinalA(),
                data.getHco3PhenolInitB(), data.getHco3PhenolFinalB());
        if (hco3PhenolVAvg != null && hco3PhenolVAvg.compareTo(BigDecimal.ZERO) != 0) {
            return data.getHco3PhenolHardnessCalculate();
        }
        return data.getHco3MethylHardnessCalculate();
    }

    public static BigDecimal averageDiff(BigDecimal initA, BigDecimal finalA, BigDecimal initB, BigDecimal finalB) {
        if (initA == null || finalA == null || initB == null || finalB == null) {
            return null;
        }
        return finalA.subtract(initA).add(finalB.subtract(initB))
                .divide(BigDecimal.valueOf(2), 10, RoundingMode.HALF_UP);
    }

    private static void clearLinkedFields(GeoWaterCorrosionProcess data) {
        applyIonCalculatedFields(data, "hco3Phenol", null, data.getHco3PhenolMolar(), HCO3_EQUIVALENT);
        applyIonCalculatedFields(data, "hco3Methyl", null, data.getHco3MethylMolar(), HCO3_EQUIVALENT);
        applyIonCalculatedFields(data, "oh", null, data.getOhMolar(), OH_EQUIVALENT);
        applyIonCalculatedFields(data, "co3", null, data.getCo3Molar(), CO3_EQUIVALENT);
    }

    private static void applyIonCalculatedFields(GeoWaterCorrosionProcess data, String key, BigDecimal diffVAvg,
                                                 BigDecimal molar, BigDecimal equivalent) {
        BigDecimal molarCalculate = null;
        BigDecimal equivCalculate = null;
        BigDecimal hardnessCalculate = null;
        if (diffVAvg != null && molar != null) {
            BigDecimal baseMolarCalculate = baseMolar(diffVAvg, molar);
            BigDecimal dilutionFactor = dilutionFactor(data, key);
            BigDecimal dilutedMolarCalculate = baseMolarCalculate.multiply(dilutionFactor);
            molarCalculate = scale(dilutedMolarCalculate);
            equivCalculate = scale(dilutedMolarCalculate.multiply(equivalent));
            hardnessCalculate = scale(dilutedMolarCalculate.multiply(HARDNESS_EQUIVALENT));
        }

        switch (key) {
            case "hco3Phenol":
                data.setHco3PhenolDiffVAvg(diffVAvg);
                data.setHco3PhenolMolarCalculate(molarCalculate);
                data.setHco3PhenolEquivCalculate(equivCalculate);
                data.setHco3PhenolHardnessCalculate(hardnessCalculate);
                break;
            case "hco3Methyl":
                data.setHco3MethylDiffVAvg(diffVAvg);
                data.setHco3MethylMolarCalculate(molarCalculate);
                data.setHco3MethylEquivCalculate(equivCalculate);
                data.setHco3MethylHardnessCalculate(hardnessCalculate);
                break;
            case "co2Free":
                data.setCo2FreeDiffVAvg(diffVAvg);
                data.setCo2FreeMolarCalculate(molarCalculate);
                data.setCo2FreeEquivCalculate(equivCalculate);
                data.setCo2FreeHardnessCalculate(hardnessCalculate);
                break;
            case "cl":
                data.setClDiffVAvg(diffVAvg);
                data.setClMolarCalculate(molarCalculate);
                data.setClEquivCalculate(equivCalculate);
                data.setClHardnessCalculate(hardnessCalculate);
                break;
            case "totalAlkali":
                data.setTotalAlkaliDiffVAvg(diffVAvg);
                data.setTotalAlkaliMolarCalculate(molarCalculate);
                data.setTotalAlkaliEquivCalculate(equivCalculate);
                data.setTotalAlkaliHardnessCalculate(hardnessCalculate);
                break;
            case "ca":
                data.setCaDiffVAvg(diffVAvg);
                data.setCaMolarCalculate(molarCalculate);
                data.setCaEquivCalculate(equivCalculate);
                data.setCaHardnessCalculate(hardnessCalculate);
                break;
            case "mg":
                data.setMgDiffVAvg(diffVAvg);
                data.setMgMolarCalculate(molarCalculate);
                data.setMgEquivCalculate(equivCalculate);
                data.setMgHardnessCalculate(hardnessCalculate);
                break;
            case "so4":
                data.setSo4DiffVAvg(diffVAvg);
                data.setSo4MolarCalculate(molarCalculate);
                data.setSo4EquivCalculate(equivCalculate);
                data.setSo4HardnessCalculate(hardnessCalculate);
                break;
            case "oh":
                data.setOhDiffVAvg(diffVAvg);
                data.setOhMolarCalculate(molarCalculate);
                data.setOhEquivCalculate(equivCalculate);
                data.setOhHardnessCalculate(hardnessCalculate);
                break;
            case "co3":
                data.setCo3DiffVAvg(diffVAvg);
                data.setCo3MolarCalculate(molarCalculate);
                data.setCo3EquivCalculate(equivCalculate);
                data.setCo3HardnessCalculate(hardnessCalculate);
                break;
            case "co2Corr":
                data.setCo2CorrDiffVAvg(diffVAvg);
                data.setCo2CorrMolarCalculate(molarCalculate);
                data.setCo2CorrEquivCalculate(equivCalculate);
                data.setCo2CorrHardnessCalculate(hardnessCalculate);
                break;
            default:
                break;
        }
    }

    private static void applyBaseMolarCalculatedFields(GeoWaterCorrosionProcess data, String key,
                                                       BigDecimal diffVAvg, BigDecimal baseMolarCalculate,
                                                       BigDecimal equivalent) {
        BigDecimal molarCalculate = null;
        BigDecimal equivCalculate = null;
        BigDecimal hardnessCalculate = null;
        if (baseMolarCalculate != null) {
            BigDecimal dilutedMolarCalculate = baseMolarCalculate.multiply(dilutionFactor(data, key));
            molarCalculate = scale(dilutedMolarCalculate);
            equivCalculate = scale(dilutedMolarCalculate.multiply(equivalent));
            hardnessCalculate = scale(dilutedMolarCalculate.multiply(HARDNESS_EQUIVALENT));
        }
        switch (key) {
            case "mg":
                data.setMgDiffVAvg(diffVAvg);
                data.setMgMolarCalculate(molarCalculate);
                data.setMgEquivCalculate(equivCalculate);
                data.setMgHardnessCalculate(hardnessCalculate);
                break;
            default:
                break;
        }
    }

    private static void applyNh4CalculatedFields(GeoWaterCorrosionProcess data) {
        BigDecimal molarCalculate = null;
        BigDecimal equivCalculate = null;
        BigDecimal hardnessCalculate = null;
        if (data.getNh4Content() != null) {
            BigDecimal dilutionFactor = WaterSoilDilutionFactorHelper.value(data.getNh4DilutionFactor());
            BigDecimal baseMolarCalculate = data.getNh4Content()
                    .divide(NH4_MOLAR_MASS, 10, RoundingMode.HALF_UP);
            BigDecimal dilutedMolarCalculate = baseMolarCalculate.multiply(dilutionFactor);
            molarCalculate = scale(dilutedMolarCalculate);
            equivCalculate = scale(data.getNh4Content().multiply(dilutionFactor));
            hardnessCalculate = scale(dilutedMolarCalculate.multiply(HARDNESS_EQUIVALENT));
        }
        data.setNh4MolarCalculate(molarCalculate);
        data.setNh4EquivCalculate(equivCalculate);
        data.setNh4HardnessCalculate(hardnessCalculate);
    }

    private static void fillCo2CorrCalculatedFields(GeoWaterCorrosionProcess data, BigDecimal hco3MethylRawVAvg) {
        BigDecimal co2CorrRawVAvg = averageDiff(data.getCo2CorrInitA(), data.getCo2CorrFinalA(),
                data.getCo2CorrInitB(), data.getCo2CorrFinalB());
        BigDecimal diffVAvg = co2CorrRawVAvg == null || hco3MethylRawVAvg == null
                ? null
                : co2CorrRawVAvg.subtract(hco3MethylRawVAvg);
        applyIonCalculatedFields(data, "co2Corr", diffVAvg, data.getCo2CorrMolar(), CO2_CORR_EQUIVALENT);
    }

    private static boolean isZero(BigDecimal value) {
        return value == null || value.compareTo(BigDecimal.ZERO) == 0;
    }

    private static BigDecimal baseMolar(BigDecimal diffVAvg, BigDecimal molar) {
        return diffVAvg == null || molar == null ? null : SAMPLE_FACTOR.multiply(diffVAvg).multiply(molar);
    }

    private static BigDecimal difference(BigDecimal init, BigDecimal finalValue) {
        return init == null || finalValue == null ? null : finalValue.subtract(init);
    }

    private static BigDecimal subtract(BigDecimal left, BigDecimal right) {
        return left == null || right == null ? null : left.subtract(right);
    }

    private static BigDecimal dilutionFactor(GeoWaterCorrosionProcess data, String key) {
        switch (key) {
            case "hco3Phenol": return WaterSoilDilutionFactorHelper.value(data.getHco3PhenolDilutionFactor());
            case "hco3Methyl": return WaterSoilDilutionFactorHelper.value(data.getHco3MethylDilutionFactor());
            case "co2Free": return WaterSoilDilutionFactorHelper.value(data.getCo2FreeDilutionFactor());
            case "cl": return WaterSoilDilutionFactorHelper.value(data.getClDilutionFactor());
            case "totalAlkali": return WaterSoilDilutionFactorHelper.value(data.getTotalAlkaliDilutionFactor());
            case "ca": return WaterSoilDilutionFactorHelper.value(data.getCaDilutionFactor());
            case "mg": return WaterSoilDilutionFactorHelper.value(data.getMgDilutionFactor());
            case "so4": return WaterSoilDilutionFactorHelper.value(data.getSo4DilutionFactor());
            case "oh": return WaterSoilDilutionFactorHelper.value(data.getOhDilutionFactor());
            case "co3": return WaterSoilDilutionFactorHelper.value(data.getCo3DilutionFactor());
            case "co2Corr": return WaterSoilDilutionFactorHelper.value(data.getCo2CorrDilutionFactor());
            default: return BigDecimal.ONE;
        }
    }

    private static BigDecimal scale(BigDecimal value) {
        return value == null ? null : value.setScale(6, RoundingMode.HALF_UP);
    }
}
