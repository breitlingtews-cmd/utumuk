package com.utum.transfer.service;

import com.utum.borehole.domain.*;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.transfer.domain.dto.DataImportEntitysDTO;
import com.utum.transfer.domain.dto.SaveResult;

import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/29
 */
public interface IProjectDataService {
    // 保存单个实体
    ZkDesign saveZkDesign(ZkDesign zkDesign);
    ZkMeasure saveZkMeasure(ZkMeasure measure);
    ZkOpenHole saveZkOpenHole(ZkOpenHole openHole);
    ZkWaterLevel saveZkWaterLevel(ZkWaterLevel waterLevel);
    ZkStratumDescription saveZkStratumDescription(ZkStratumDescription stratumDescription);
    ZkSampling saveZkSampling(ZkSampling sampling);
    ZkRoundTrip saveZkRoundTrip(ZkRoundTrip roundTrip);
    ZkInsituTest saveZkInsituTest(ZkInsituTest insituTest);
    ZkEndingInfo saveZkEndingInfo(ZkEndingInfo endingInfo);
    UkStandardStratum saveUkStandardStratum(UkStandardStratum standardStratum);

    SaveResult saveAll(DataImportEntitysDTO dataImportEntitysDTO);
}
