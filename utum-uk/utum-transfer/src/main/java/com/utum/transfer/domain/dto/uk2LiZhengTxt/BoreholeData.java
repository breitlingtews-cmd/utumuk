package com.utum.transfer.domain.dto.uk2LiZhengTxt;

import com.utum.borehole.domain.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 导出所需钻孔数据
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BoreholeData {
    private ZkDesign zkDesign;
    private ZkMeasure zkMeasure;
    private ZkOpenHole zkOpenhole;
    private ZkEndingInfo zkEndingInfo;
    private List<ZkSampling> zkSamplingList;
    private List<ZkStratumDescription> zkStratumDescriptionList;
    private List<ZkWaterLevel> zkWaterLevelList;
    private List<ZkInsituTest> zkInsituTestList;
    private List<StrataRecoveryRateInfo> strataRecoveryRateInfoList;
}
