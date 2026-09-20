package com.utum.transfer.domain.dto.boreholeLog;

import com.utum.borehole.domain.*;
import com.utum.project.domain.UkProject;
import com.utum.project.domain.vo.UkProjectVo;
import com.utum.stratum.domain.UkStandardStratum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author cq
 * @description 导出所需钻孔柱状图数据
 * @date 2024/4/28
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BoreholeLogData {
    private UkProjectVo ukProject;

    private ZkDesign zkDesign;

    private ZkMeasure zkMeasure;

    private ZkOpenHole zkOpenhole;

    private ZkEndingInfo zkEndingInfo;

    private List<ZkSampling> zkSamplingList;

    private List<ZkStratumDescription> zkStratumDescriptionList;

    private ZkWaterLevel zkWaterLevel;

    private List<ZkInsituTest> zkInsituTestList;

    private List<UkStandardStratum> ukStandardStratumList;
}
