package com.utum.transfer.utils;

/**
 * @author cq
 * @description 计算标贯修正后的击数
 * @date 2024/6/12
 */
public class SPTCorrectionUtils {

    /**
     * @param L      杆长
     * @param NPrime 实测总击数
     * @return 修正后击数
     * @Description: 计算修正后击数
     * @author cq
     * @date 2024/6/12
     */
    public static Double getCorrectionStroke(Double L, Integer NPrime) {
        if (L == null || NPrime == null) {
            return null;
        }

        // 计算修正系数 a3
        double a3 = calculateA3(L);

        // 计算修正后的锤击数 N
        double N = a3 * NPrime;

        // 输出结果
        System.out.println("修正系数 a3: " + a3);
        System.out.println("修正后的锤击数 N: " + N);

        return N;
    }


    public static double calculateA3(Double L) {
        // 定义修正系数表
        int[] lengths = {3, 6, 9, 12, 15, 18, 21, 25, 30, 40, 50, 75};
        double[] a3Values = {1.00, 0.92, 0.86, 0.81, 0.77, 0.73, 0.70, 0.68, 0.65, 0.60, 0.55, 0.50};

        // 检查是否与表中的某个值相等
        for (int i = 0; i < lengths.length; i++) {
            if (L == lengths[i]) {
                return a3Values[i];
            }
        }

        // 检查是否在表的范围内
        if (L <= lengths[0]) {
            return a3Values[0];
        }
        if (L >= lengths[lengths.length - 1]) {
            return a3Values[a3Values.length - 1];
        }

        // 线性插值计算 a3
        for (int i = 0; i < lengths.length - 1; i++) {
            if (L > lengths[i] && L < lengths[i + 1]) {
                double L1 = lengths[i];
                double L2 = lengths[i + 1];
                double a3_1 = a3Values[i];
                double a3_2 = a3Values[i + 1];
                return a3_1 + (L - L1) * (a3_2 - a3_1) / (L2 - L1);
            }
        }
        return 0; // 不应该到达这里
    }
}
