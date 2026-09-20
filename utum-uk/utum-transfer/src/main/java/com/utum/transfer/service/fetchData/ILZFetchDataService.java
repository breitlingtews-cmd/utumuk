package com.utum.transfer.service.fetchData;

import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.BoreholeData;

import java.util.List;

/**
 * @author cq
 * @Description: 获取导出理正txt所需的数据
 * @date 2024/4/29
 */
public interface ILZFetchDataService {
    List<BoreholeData> fetchData(DataExportBo dataExportBo);
}
