package com.utum.transfer.service.combineData;

import com.utum.transfer.domain.dto.boreholeLog.BoreholeLogData;
import com.utum.transfer.domain.dto.boreholeLog.DrillLogDataDTO;

import java.util.List;

/**
 * @author cq
 * @Description: 将钻孔数据组合成导出钻孔柱状图所需的格式化的数据
 * @date 2024/5/6
 */
public interface IBoreholeLogCombineDataService {
    /**
     * @param boreholeLogDataList 某项目的钻孔数据集合
     * @return 钻孔柱状图数据集合
     * @Description: 将钻孔数据组合成DrillLogData1DTO钻孔柱状图数据
     * @author cq
     * @date 2024/5/6
     */
    List<DrillLogDataDTO> combineData(List<BoreholeLogData> boreholeLogDataList);
}
