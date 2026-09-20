package com.utum.transfer.service.impl;

import com.utum.common.exception.base.BaseException;
import com.utum.common.utils.file.FileUploadUtils;
import com.utum.transfer.domain.bo.DataExportBo;
import com.utum.transfer.domain.dto.boreholeLog.BoreholeLogData;
import com.utum.transfer.domain.dto.boreholeLog.DrillLogDataDTO;
import com.utum.transfer.domain.dto.pdf.resolver.DrillLogPdfResolver;
import com.utum.transfer.domain.dto.pdf.resolver.PdfBaseResolver;
import com.utum.transfer.domain.dto.pdf.resolver.PdfTypeRoadResolver;
import com.utum.transfer.domain.dto.pdf.resolver.PdfTypeSubwayResolver;
import com.utum.transfer.service.IDataExportService;
import com.utum.transfer.service.combineData.IBoreholeLogCombineDataService;
import com.utum.transfer.service.fetchData.IBoreholeLogFetchDataService;
import com.utum.common.config.UtumConfig;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.utils.file.FileUtils;
import com.utum.transfer.utils.FileExportUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

/**
 * @author cq
 * @description 钻孔柱状图数据导出实现类
 * @date 2024/5/6
 */
@Service("BoreholeLogSubwayDataExportServiceImpl")
@Slf4j
public class BoreholeLogSubwayDataExportServiceImpl implements IDataExportService {
    @Autowired
    private IBoreholeLogFetchDataService fetchDataService;

    @Autowired
    private IBoreholeLogCombineDataService combineDataService;

    @Override
    public void run(DataExportBo dataExportBo, HttpServletResponse response) {
        log.info("run钻孔柱状图导出");
        // 获取钻孔数据
        List<BoreholeLogData> boreholeLogDataList = fetchData(dataExportBo);
//        log.info("获取到钻孔数据如下：");
//        boreholeLogDataList.forEach(System.out::println);
        // 将钻孔数据组合成导出钻孔柱状图所需的格式化的数据
        List<DrillLogDataDTO> drillLogDataDTOList = combineData(boreholeLogDataList);
        log.info("组合数据如下：");
        drillLogDataDTOList.forEach(System.out::println);
        // 使用组合好的数据构建PDF文件直接输出给前端
        exportPdf(drillLogDataDTOList, response, dataExportBo.getIsCoordinateReversed(), dataExportBo.getReturnDownloadLink());
    }


    /**
     * @param dataExportBo 包含项目id和钻孔id
     * @return 导出钻孔柱状图所需的数据集合
     * @Description: 调用钻孔柱状图获取数据的Service获取所需数据
     * @author cq
     * @date 2024/5/6
     */
    List<BoreholeLogData> fetchData(DataExportBo dataExportBo) {
        log.info("获取钻孔柱状图导出所需数据");
        return fetchDataService.fetchData(dataExportBo);
    }

    /**
     * @param boreholeLogDataList 钻孔数据集合
     * @return 组合成画钻孔柱状图的数据格式
     * @Description: 将钻孔数据组合成DrillLogDataDTO钻孔柱状图的数据格式
     * @author cq
     * @date 2024/5/6
     */
    List<DrillLogDataDTO> combineData(List<BoreholeLogData> boreholeLogDataList) {
        log.info("组合钻孔柱状图导出所需数据");
        return combineDataService.combineData(boreholeLogDataList);
    }

    public void exportPdf(List<DrillLogDataDTO> drillLogDataDTOList, HttpServletResponse response, Boolean isCoordinateReversed, Boolean returnDownloadLink) {
//        PdfBaseResolver resolver = new PdfType1Resolver(drillLogDataDTOList, isCoordinateReversed);
        PdfBaseResolver resolver = new PdfTypeSubwayResolver(drillLogDataDTOList, isCoordinateReversed);
        String pdfPathId = resolver.toPdf();
        File file = DrillLogPdfResolver.getPdfTempFile(pdfPathId);
        if (file == null) {
            throw new BaseException("导出柱状图异常:");
        }
        try {
            if (returnDownloadLink != null && returnDownloadLink) {
                // 返回下载链接
                String filePath = UtumConfig.getUploadPath();
                // 上传并返回新文件名称
                String fileName = FileUploadUtils.upload(filePath, file);
                
                // 将下载链接作为JSON返回
                response.setContentType("application/json;charset=UTF-8");
                AjaxResult result = AjaxResult.success("导出成功", fileName);
                ObjectMapper mapper = new ObjectMapper();
                response.getWriter().write(mapper.writeValueAsString(result));
            } else {
                // 原有逻辑：直接输出PDF文件
                FileExportUtils.exportPdf(file, response);
            }
        } catch (IOException e) {
            throw new BaseException("导出柱状图异常:" + e);
        }
    }
}
