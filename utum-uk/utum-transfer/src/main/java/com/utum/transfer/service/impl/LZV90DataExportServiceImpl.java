package com.utum.transfer.service.impl;

import com.utum.common.exception.base.BaseException;
import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.BoreholeData;
import com.utum.transfer.domain.dto.uk2LiZhengTxt.Uk2LiZhengTxtRowDTO;
import com.utum.transfer.service.IDataExportService;
import com.utum.transfer.service.combineData.ILZV90CombineDataService;
import com.utum.transfer.service.fetchData.ILZFetchDataService;
import com.utum.transfer.utils.TxtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author cq
 * @description 理正V90实现类
 * @date 2024/4/28
 */
@Service
@Slf4j
public class LZV90DataExportServiceImpl implements IDataExportService {

    private static final String LIZHENG_EXPORT_TYPE_CHEMICAL = "chemical";

    @Autowired
    private ILZFetchDataService fetchDataService;

    @Autowired
    private ILZV90CombineDataService combineDataService;

    @Override
    public void run(DataExportBo dataExportBo, HttpServletResponse response) {
        log.info("run理正9.0导出");
        // 获取项目的钻孔数据
        List<BoreholeData> boreholeDataList = fetchData(dataExportBo);
//        log.info("获取到钻孔数据如下：");
//        boreholeDataList.forEach(System.out::println);
        // 将钻孔数据组合成导出理正txt所需的格式化的数据
        List<Uk2LiZhengTxtRowDTO> uk2LiZhengTxtRowDTOList = combineData(boreholeDataList, dataExportBo.getLizhengExportType());
//        log.info("组合数据如下：");
//        uk2LiZhengTxtRowDTOList.forEach(System.out::println);
        // 使用组合好的数据构建文件直接输出给前端
        exportTxt(uk2LiZhengTxtRowDTOList, dataExportBo.getType(), response);
    }


    /**
     * @param dataExportBo 包含项目id
     * @return 导出理正txt所需的数据
     * @Description: 调用理正获取数据的Service获取所需数据
     * @author cq
     * @date 2024/4/29
     */
    List<BoreholeData> fetchData(DataExportBo dataExportBo) {
        log.info("获取理正9.0导出所需数据");
        return fetchDataService.fetchData(dataExportBo);
    }

    /**
     * @param boreholeDataList 某项目的钻孔数据集合
     * @return 理正9.0行数据集合
     * @Description: 将钻孔数据组合成Uk2LiZhengTxtRowDTO理正行数据
     * @author cq
     * @date 2024/4/29
     */
    List<Uk2LiZhengTxtRowDTO> combineData(List<BoreholeData> boreholeDataList, String lizhengExportType) {
        log.info("组合理正9.0导出所需数据");
        if (LIZHENG_EXPORT_TYPE_CHEMICAL.equals(lizhengExportType)) {
            return combineDataService.combineChemicalData(boreholeDataList);
        }
        return combineDataService.combineData(boreholeDataList);
    }

    void exportTxt(List<Uk2LiZhengTxtRowDTO> uk2LiZhengTxtRowDTOList, String type, HttpServletResponse response) {
        try {
            TxtUtils.exportTxt4LiZheng(uk2LiZhengTxtRowDTOList, type, response);
        } catch (IOException e) {
            throw new BaseException("导出理正9.0异常:" + e);
        }
    }
}
