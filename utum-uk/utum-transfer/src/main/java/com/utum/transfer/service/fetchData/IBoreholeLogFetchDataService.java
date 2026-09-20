package com.utum.transfer.service.fetchData;

import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.domain.dto.boreholeLog.BoreholeLogData;

import java.util.List;


public interface IBoreholeLogFetchDataService {
    /**
     * @param dataExportBo 包含项目id和钻孔id
     * @return 导出钻孔柱状图所需的数据集合
     * @Description: 调用钻孔柱状图获取数据的Service获取所需数据
     * @author cq
     * @date 2024/5/6
     */
    List<BoreholeLogData> fetchData(DataExportBo dataExportBo);
}
