package com.utum.transfer.domain.dto;

import lombok.Data;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/15
 */
@Data
public class SaveResult {
    private int totalSuccess;
    private int totalFailure;
    private int zkDesignSuccess;
    private int zkDesignFailure;
    private int zkMeasureSuccess;
    private int zkMeasureFailure;
    private int zkOpenHoleSuccess;
    private int zkOpenHoleFailure;
    private int zkWaterLevelSuccess;
    private int zkWaterLevelFailure;
    private int zkStratumDescriptionSuccess;
    private int zkStratumDescriptionFailure;
    private int zkSamplingSuccess;
    private int zkSamplingFailure;
    private int zkRoundTripSuccess;
    private int zkRoundTripFailure;
    private int zkInsituTestSuccess;
    private int zkInsituTestFailure;
    private int zkEndingInfoSuccess;
    private int zkEndingInfoFailure;
    private int ukStandardStratumSuccess;
    private int ukStandardStratumFailure;

    public void accumulate(SaveResult other) {
        this.totalSuccess += other.totalSuccess;
        this.totalFailure += other.totalFailure;
        this.zkDesignSuccess += other.zkDesignSuccess;
        this.zkDesignFailure += other.zkDesignFailure;
        this.zkMeasureSuccess += other.zkMeasureSuccess;
        this.zkMeasureFailure += other.zkMeasureFailure;
        this.zkOpenHoleSuccess += other.zkOpenHoleSuccess;
        this.zkOpenHoleFailure += other.zkOpenHoleFailure;
        this.zkWaterLevelSuccess += other.zkWaterLevelSuccess;
        this.zkWaterLevelFailure += other.zkWaterLevelFailure;
        this.zkStratumDescriptionSuccess += other.zkStratumDescriptionSuccess;
        this.zkStratumDescriptionFailure += other.zkStratumDescriptionFailure;
        this.zkSamplingSuccess += other.zkSamplingSuccess;
        this.zkSamplingFailure += other.zkSamplingFailure;
        this.zkRoundTripSuccess += other.zkRoundTripSuccess;
        this.zkRoundTripFailure += other.zkRoundTripFailure;
        this.zkInsituTestSuccess += other.zkInsituTestSuccess;
        this.zkInsituTestFailure += other.zkInsituTestFailure;
        this.zkEndingInfoSuccess += other.zkEndingInfoSuccess;
        this.zkEndingInfoFailure += other.zkEndingInfoFailure;
        this.ukStandardStratumSuccess += other.ukStandardStratumSuccess;
        this.ukStandardStratumFailure += other.ukStandardStratumFailure;
    }

    @Override
    public String toString() {
        return String.format(
                "保存结果:\n" +
                        "总成功: %d, 总失败: %d\n" +
                        "钻孔设计数据 - 成功: %d, 失败: %d\n" +
                        "钻孔测量数据 - 成功: %d, 失败: %d\n" +
                        "开孔数据 - 成功: %d, 失败: %d\n" +
                        "地下水数据 - 成功: %d, 失败: %d\n" +
                        "地层描述数据 - 成功: %d, 失败: %d\n" +
                        "取样数据 - 成功: %d, 失败: %d\n" +
                        "回次数据 - 成功: %d, 失败: %d\n" +
                        "原位试验数据 - 成功: %d, 失败: %d\n" +
                        "终孔数据 - 成功: %d, 失败: %d\n" +
                        "标准地层数据 - 成功: %d, 失败: %d",
                totalSuccess, totalFailure,
                zkDesignSuccess, zkDesignFailure,
                zkMeasureSuccess, zkMeasureFailure,
                zkOpenHoleSuccess, zkOpenHoleFailure,
                zkWaterLevelSuccess, zkWaterLevelFailure,
                zkStratumDescriptionSuccess, zkStratumDescriptionFailure,
                zkSamplingSuccess, zkSamplingFailure,
                zkRoundTripSuccess, zkRoundTripFailure,
                zkInsituTestSuccess, zkInsituTestFailure,
                zkEndingInfoSuccess, zkEndingInfoFailure,
                ukStandardStratumSuccess, ukStandardStratumFailure
        );
    }
}
