package com.utum.transfer.domain.dto.uk2LiZhengTxt;

import com.utum.borehole.domain.*;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author cq
 * @description 导出所需钻孔数据
 * @date 2024/4/28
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

    private  List<StrataRecoveryRateInfo> strataRecoveryRateInfoList;

    /**
     * 土工试验原始数据（按规则 sample_no -> sampling_code 关联到本钻孔）
     */
    private List<UkProjectSoilTestGeoOriginal> soilTestGeoOriginalList;

    /**
     * 岩石单轴原始数据（按规则 field_no -> sampling_code 关联到本钻孔）
     */
    private List<UkProjectRockUniaxialOriginal> rockUniaxialOriginalList;

    /**
     * 岩石点载荷原始数据（按规则 drill_hole_no -> sampling_code 关联到本钻孔）
     */
    private List<UkProjectRockPointLoadOriginal> rockPointLoadOriginalList;

    /**
     * 水腐蚀过程数据（按 sample_id -> zk_sampling.id 关联到本钻孔）
     */
    private List<GeoWaterCorrosionProcess> waterCorrosionProcessList;

    /**
     * 土易溶盐过程数据（按 sample_id -> zk_sampling.id 关联到本钻孔）
     */
    private List<GeoSoilSolubleSaltProcess> soilSolubleSaltProcessList;

}
