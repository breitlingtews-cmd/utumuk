package com.utum.transfer.service.combineData;

import com.utum.transfer.domain.dto.uk2LiZhengTxt.BoreholeData;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.Uk2LiZhengTxtRowDTO;

import java.util.List;

/**
 * @author cq
 * @Description: 将钻孔数据组合成导出理正txt所需的格式化的数据
 * @date 2024/4/29
 */
public interface ILZV90CombineDataService {
    /**
     * @param boreholeDataList 某项目的钻孔数据集合
     * @return 理正行数据集合
     * @Description: 将钻孔数据组合成Uk2LiZhengTxtRowDTO理正行数据
     * @author cq
     * @date 2024/4/29
     */
    List<Uk2LiZhengTxtRowDTO> combineData(List<BoreholeData> boreholeDataList);

    /**
     * @param boreholeDataList 某项目的钻孔数据集合
     * @return 理正化学试验行数据集合
     */
    List<Uk2LiZhengTxtRowDTO> combineChemicalData(List<BoreholeData> boreholeDataList);
}
