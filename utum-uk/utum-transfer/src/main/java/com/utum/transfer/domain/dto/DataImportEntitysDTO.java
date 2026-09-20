package com.utum.transfer.domain.dto;

import com.utum.borehole.domain.*;
import com.utum.borehole.domain.dto.ZkWaterLevelV85;
import com.utum.stratum.domain.UkStandardStratum;
import lombok.Data;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@Data
public class DataImportEntitysDTO {
    private ZkDesign zkDesign = new ZkDesign();
    private ZkMeasure zkMeasure = new ZkMeasure();
    private ZkOpenHole zkOpenHole = new ZkOpenHole();
    private ZkWaterLevel zkWaterLevel = new ZkWaterLevel();
    private ZkStratumDescription zkStratumDescription = new ZkStratumDescription();
    private UkStandardStratum ukStandardStratum = new UkStandardStratum();
    private ZkWaterLevelV85 zkWaterLevelV85 = new ZkWaterLevelV85();
    private ZkSampling zkSampling = new ZkSampling();
    private ZkRoundTrip zkRoundTrip = new ZkRoundTrip();
    private ZkInsituTest zkInsituTest = new ZkInsituTest();
    private ZkEndingInfo zkEndingInfo = new ZkEndingInfo();
}

