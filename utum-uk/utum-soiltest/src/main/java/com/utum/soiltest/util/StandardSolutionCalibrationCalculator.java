package com.utum.soiltest.util;

import com.utum.soiltest.domain.GeoSolutionCalibrationItem;
import com.utum.soiltest.domain.GeoSolutionCalibrationTrial;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** 标准溶液三次平行样计算。 */
public final class StandardSolutionCalibrationCalculator {
    private static final MathContext FOUR_SIGNIFICANT = new MathContext(4, RoundingMode.HALF_UP);
    private static final BigDecimal TRIAL_COUNT = BigDecimal.valueOf(3);

    private StandardSolutionCalibrationCalculator() {
    }

    public static void calculate(GeoSolutionCalibrationItem item) {
        if (item == null) {
            return;
        }
        List<GeoSolutionCalibrationTrial> trials = item.getTrials();
        if (trials == null) {
            trials = new ArrayList<>();
            item.setTrials(trials);
        }
        trials.sort(Comparator.comparing(GeoSolutionCalibrationTrial::getTrialNo,
                Comparator.nullsLast(Integer::compareTo)));

        List<BigDecimal> rawResults = new ArrayList<>();
        for (GeoSolutionCalibrationTrial trial : trials) {
            trial.setReferenceConcentration(item.getReferenceConcentration());
            trial.setReferenceVolume(item.getReferenceVolume());
            BigDecimal raw = calculateRaw(item, trial);
            trial.setCalculatedResult(raw == null ? null : roundSignificant(raw));
            if (raw != null) {
                rawResults.add(raw);
            }
        }

        if (trials.size() == 3 && rawResults.size() == 3) {
            BigDecimal sum = rawResults.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            item.setAverageResult(roundSignificant(sum.divide(TRIAL_COUNT, 16, RoundingMode.HALF_UP)));
            item.setStatus("1");
        } else {
            item.setAverageResult(null);
            item.setStatus("0");
        }
    }

    private static BigDecimal calculateRaw(GeoSolutionCalibrationItem item, GeoSolutionCalibrationTrial trial) {
        if (trial == null || trial.getStandardVolume() == null
                || trial.getStandardVolume().compareTo(BigDecimal.ZERO) <= 0
                || item.getReferenceConcentration() == null
                || item.getReferenceVolume() == null
                || item.getFormulaFactor() == null) {
            return null;
        }
        return item.getFormulaFactor()
                .multiply(item.getReferenceConcentration())
                .multiply(item.getReferenceVolume())
                .divide(trial.getStandardVolume(), 16, RoundingMode.HALF_UP);
    }

    public static BigDecimal roundSignificant(BigDecimal value) {
        return value == null ? null : value.round(FOUR_SIGNIFICANT);
    }
}
