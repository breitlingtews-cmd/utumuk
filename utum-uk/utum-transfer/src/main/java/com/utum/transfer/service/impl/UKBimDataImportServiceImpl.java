package com.utum.transfer.service.impl;

import com.healthmarketscience.jackcess.Database;
import com.healthmarketscience.jackcess.DatabaseBuilder;
import com.healthmarketscience.jackcess.Row;
import com.healthmarketscience.jackcess.Table;
import com.utum.borehole.domain.*;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.transfer.domain.dto.DataImportEntitysDTO;
import com.utum.transfer.service.IDataImportService;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.utum.transfer.utils.EntityCheckUtils.allAttributesNull;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@Service("UKBimDataImportServiceImpl")
public class UKBimDataImportServiceImpl extends AbstractDataImportService {

    /**
     * @Description 返回一个映射表，其中包含从数据库字段到 DTO 属性的映射关系。此映射表用于帮助将数据库表的列值转换成对应的 DTO 属性值。
     * @return Map<String, String> 映射表，键为 DTO 的属性路径（包含实体类名和属性名），值为数据库中对应的列名。
     * @Author gjh
     * @Date 2024/4/28
     */
    @Override
    protected Map<String, String> getFieldMapping() {
        Map<String, String> fieldMapping = new HashMap<>();
        // UkStandardStratum 实体映射
        fieldMapping.put("UkStandardStratum.layerCode", "layerCode");
        fieldMapping.put("UkStandardStratum.layerType", "layerType");
        fieldMapping.put("UkStandardStratum.layerName", "layerName");
        fieldMapping.put("UkStandardStratum.layerAge", "layerAge");
        fieldMapping.put("UkStandardStratum.layerOrigin", "layerOrigin");
        fieldMapping.put("UkStandardStratum.layerColor", "layerColor");
        fieldMapping.put("UkStandardStratum.layerState", "layerState");
        fieldMapping.put("UkStandardStratum.layerHumidity", "layerHumidity");
        fieldMapping.put("UkStandardStratum.weatheringDegree", "weatheringDegree");
        fieldMapping.put("UkStandardStratum.layerCompleteness", "layerCompleteness");
        fieldMapping.put("UkStandardStratum.layerHardness", "layerHardness");
        fieldMapping.put("UkStandardStratum.layerDescription", "layerDescription");
        fieldMapping.put("UkStandardStratum.histogramColor", "histogramColor");
        fieldMapping.put("UkStandardStratum.imageUrl", "imageUrl");

        fieldMapping.put("ZkDesign.boreholeCode", "boreId");
        fieldMapping.put("ZkDesign.boreType", "boreType");
        fieldMapping.put("ZkDesign.boreDepth", "boreDepth");
        fieldMapping.put("ZkDesign.coordinateN", "coordinateN");
        fieldMapping.put("ZkDesign.coordinateE", "coordinateE");
        fieldMapping.put("ZkDesign.boreRequireText", "boreRequireText");
        fieldMapping.put("ZkDesign.boreStatus", "boreStatus");
        fieldMapping.put("ZkDesign.isFrozen", "isFrozen");
        fieldMapping.put("ZkDesign.boreCreator", "boreCreator");
        fieldMapping.put("ZkDesign.createTime", "createdTime");

        fieldMapping.put("ZkStratumDescription.stratumCode", "stratumCode");
        fieldMapping.put("ZkStratumDescription.stratumType", "stratumType");
        fieldMapping.put("ZkStratumDescription.stratumName", "stratumName");
        fieldMapping.put("ZkStratumDescription.stratumTopDepth", "stratumTopDepth");
        fieldMapping.put("ZkStratumDescription.stratumBottomDepth", "stratumBottomDepth");
        fieldMapping.put("ZkStratumDescription.stratumColor", "stratumColor");
        fieldMapping.put("ZkStratumDescription.stratumStatus", "stratumStatus");
        fieldMapping.put("ZkStratumDescription.stratumHumidity", "stratumHumidity");
        fieldMapping.put("ZkStratumDescription.description", "description");
        fieldMapping.put("ZkStratumDescription.weatheringDegree", "weatheringDegree");
        fieldMapping.put("ZkStratumDescription.completeness", "completeness");
        fieldMapping.put("ZkStratumDescription.hardness", "hardness");
        fieldMapping.put("ZkStratumDescription.rockRqd", "rockRQD");
        fieldMapping.put("ZkStratumDescription.recoveryRatio", "recoveryRatio");
        fieldMapping.put("ZkStratumDescription.fillingStatus", "fillingStatus");
        fieldMapping.put("ZkStratumDescription.fillerName", "filler");
        fieldMapping.put("ZkStratumDescription.fillerDescription", "fillerDescription");

        fieldMapping.put("ZkSampling.samplingType", "samplingType");
        fieldMapping.put("ZkSampling.samplingCode", "samplingCode");
        fieldMapping.put("ZkSampling.createTime", "samplingTime");
        fieldMapping.put("ZkSampling.topDepth", "topDepth");
        fieldMapping.put("ZkSampling.bottomDepth", "bottomDepth");
        fieldMapping.put("ZkSampling.soilSampleType", "soilSampleType");
        fieldMapping.put("ZkSampling.stratumName", "layerName");
        fieldMapping.put("ZkSampling.description", "description");
        fieldMapping.put("ZkSampling.sampleRqCode", "sampleQRCode");
        fieldMapping.put("ZkSampling.samplingTool", "samplingTool");
        fieldMapping.put("ZkSampling.imageUrl", "imageUrl");
        fieldMapping.put("ZkSampling.waterSampleType", "waterSampleType");

        fieldMapping.put("ZkRoundTrip.roundtripType", "roundtripType");
        fieldMapping.put("ZkRoundTrip.startDepth", "startDepth");
        fieldMapping.put("ZkRoundTrip.dadoType", "dadoType");
        fieldMapping.put("ZkRoundTrip.drillingType", "drillingType");
        fieldMapping.put("ZkRoundTrip.endingDepth", "endingDepth");
        fieldMapping.put("ZkRoundTrip.drillingDescription", "drillingDescription");
        fieldMapping.put("ZkRoundTrip.drillPipeLength", "drillPipeLength");
        fieldMapping.put("ZkRoundTrip.drillPiperRemainLength", "drillPiperRemainLength");
        fieldMapping.put("ZkRoundTrip.drillingToolType", "drillingToolType");
        fieldMapping.put("ZkRoundTrip.drillingToolDiameter", "drillingToolDiameter");
        fieldMapping.put("ZkRoundTrip.drillingToolLength", "drillingToolLength");
        fieldMapping.put("ZkRoundTrip.createTime", "roundtripTime");

        fieldMapping.put("ZkWaterLevel.groundwaterType", "groundwaterType");
        fieldMapping.put("ZkWaterLevel.firstWaterLevel", "firstWaterLevel");
        fieldMapping.put("ZkWaterLevel.stableWaterLevel", "stableWaterLevel");
        fieldMapping.put("ZkWaterLevel.firstWaterTime", "firstWaterTime");
        fieldMapping.put("ZkWaterLevel.stableWaterTime", "stableWaterTime");

        fieldMapping.put("ZkInsituTest.testType", "testType");
        fieldMapping.put("ZkInsituTest.topDepth", "topDepth");
        fieldMapping.put("ZkInsituTest.blowCount", "blowCount");
        fieldMapping.put("ZkInsituTest.totalBlowCount", "totalBlowCount");
        fieldMapping.put("ZkInsituTest.bottomDepth", "bottomDepth");
        fieldMapping.put("ZkInsituTest.rodLength", "rodLength");
        fieldMapping.put("ZkInsituTest.imageUrl", "imageUrl");
        fieldMapping.put("ZkInsituTest.createTime", "insituTime");

        fieldMapping.put("ZkMeasure.altitude", "altitude");
        fieldMapping.put("ZkMeasure.coordinateN", "coordinateN");
        fieldMapping.put("ZkMeasure.coordinateE", "coordinateE");

        fieldMapping.put("ZkOpenHole.openHoleTime", "openHoleTime");
        fieldMapping.put("ZkOpenHole.rigCode", "rigCode");
        fieldMapping.put("ZkOpenHole.rigCaptain", "rigCaptain");
        fieldMapping.put("ZkOpenHole.isDeviation", "isDeviation");
        fieldMapping.put("ZkOpenHole.deviationAzimuth", "deviationAzimuth");
        fieldMapping.put("ZkOpenHole.deviationDistance", "deviationDistance");
        fieldMapping.put("ZkOpenHole.isHinder", "isHinder");
        fieldMapping.put("ZkOpenHole.barrierDescription", "barrierDescription");
        fieldMapping.put("ZkOpenHole.imageUrl", "imageUrls");
        fieldMapping.put("ZkOpenHole.openHoleUser", "openHoleUser");

        fieldMapping.put("ZkEndingInfo.processDescription", "processDescription");
        fieldMapping.put("ZkEndingInfo.imagesUrls", "imagesUrls");
        fieldMapping.put("ZkEndingInfo.endingTime", "endingTime");
        fieldMapping.put("ZkEndingInfo.holeSealingMaterial", "holeSealingMaterial");


        return fieldMapping;
    }




    /**
     * @Description 处理特定的业务逻辑，为 DTO 对象执行自定义计算和属性设置。
     * @param dto 数据传输对象
     * @param projectId 项目ID
     * @param epsg EPSG坐标系统代码
     * @Author gjh
     * @Date 2024/4/28
     */
    @Override
    protected String performCustomCalculations(DataImportEntitysDTO dto, String projectId, Integer epsg) {
        String zkId = IdUtils.fastSimpleUUID();

        if (dto.getZkDesign().getBoreholeCode()!=null) {
            ZkDesign zkDesign = dto.getZkDesign();
            zkDesign.setId(zkId);
            zkDesign.setBelongProjectId(projectId);
            dto.setZkDesign(zkDesign);
        }
        return zkId;
    }

    @Override
    protected void performPostProcessing(DataImportEntitysDTO dto, String zkId, String projectId, Integer epsg) {
        if (!allAttributesNull(dto.getUkStandardStratum())) {
            UkStandardStratum standardStratum = dto.getUkStandardStratum();
            standardStratum.setId(IdUtils.fastSimpleUUID());
            standardStratum.setBelongProjectId(projectId);
            dto.setUkStandardStratum(standardStratum);
        }
        if (!allAttributesNull(dto.getZkStratumDescription()) && zkId!=null) {
            ZkStratumDescription stratumDescription = dto.getZkStratumDescription();
            stratumDescription.setId(IdUtils.fastSimpleUUID());
            stratumDescription.setBoreholeId(zkId);
            dto.setZkStratumDescription(stratumDescription);
        }

        if (!allAttributesNull(dto.getZkSampling()) && zkId!=null) {
            ZkSampling sampling = dto.getZkSampling();
            sampling.setId(IdUtils.fastSimpleUUID());
            sampling.setBoreholeId(zkId);
            dto.setZkSampling(sampling);
        }

        if (!allAttributesNull(dto.getZkRoundTrip()) && zkId!=null) {
            ZkRoundTrip roundTrip = dto.getZkRoundTrip();
            roundTrip.setId(IdUtils.fastSimpleUUID());
            roundTrip.setBoreholeId(zkId);
            dto.setZkRoundTrip(roundTrip);
        }

        if (!allAttributesNull(dto.getZkMeasure())  && zkId!=null) {
            ZkMeasure measure = dto.getZkMeasure();
            measure.setId(IdUtils.fastSimpleUUID());
            measure.setBoreholeId(zkId);
            dto.setZkMeasure(measure);
        }

        if (!allAttributesNull(dto.getZkInsituTest())  && zkId!=null) {
            ZkInsituTest insituTest = dto.getZkInsituTest();
            insituTest.setId(IdUtils.fastSimpleUUID());
            insituTest.setBoreholeId(zkId);
            dto.setZkInsituTest(insituTest);
        }

        if (!allAttributesNull(dto.getZkOpenHole())  && zkId!=null) {
            ZkOpenHole openHole = dto.getZkOpenHole();
            openHole.setId(IdUtils.fastSimpleUUID());
            openHole.setBoreholeId(zkId);
            dto.setZkOpenHole(openHole);
        }

        if (!allAttributesNull(dto.getZkEndingInfo())  && zkId!=null) {
            ZkEndingInfo endingInfo = dto.getZkEndingInfo();
            endingInfo.setId(IdUtils.fastSimpleUUID());
            endingInfo.setBoreholeId(zkId);
            dto.setZkEndingInfo(endingInfo);
        }
    }


}
