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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

import static com.utum.transfer.utils.EntityCheckUtils.allAttributesNull;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@Service("LZV85DataImportServiceImpl")
public class LZV85DataImportServiceImpl extends AbstractDataImportService {

    /**
     * @Description 返回一个映射表，其中包含从数据库字段到 DTO 属性的映射关系。此映射表用于帮助将数据库表的列值转换成对应的 DTO 属性值。
     * @return Map<String, String> 映射表，键为 DTO 的属性路径（包含实体类名和属性名），值为数据库中对应的列名。
     * @Author gjh
     * @Date 2024/4/28
     */
    @Override
    protected Map<String, String> getFieldMapping() {
        Map<String, String> fieldMapping = new HashMap<>();

        // ZkDesign 实体映射
        fieldMapping.put("ZkDesign.boreholeCode", "ZKBH");
        fieldMapping.put("ZkDesign.coordinateE", "ZKX");
        fieldMapping.put("ZkDesign.coordinateN", "ZKY");

        // ZkMeasure 实体映射
        fieldMapping.put("ZkMeasure.boreholeCode", "ZKBH");
        fieldMapping.put("ZkMeasure.coordinateE", "ZKX");
        fieldMapping.put("ZkMeasure.coordinateN", "ZKY");
        fieldMapping.put("ZkMeasure.altitude", "ZKBG");

        // ZkOpenHole 实体映射

        // ZkWaterLevel 实体映射
        fieldMapping.put("ZkWaterLevel.groundwaterType", "SWXZ");
        fieldMapping.put("ZkWaterLevel.firstWaterLevel", "SWSD");
        fieldMapping.put("ZkWaterLevel.firstWaterTime", "SWCSRQ");

        // ZkStratumDescription 实体映射
        fieldMapping.put("ZkStratumDescription.stratumCode", "DCBH");
        fieldMapping.put("ZkStratumDescription.stratumBottomDepth", "TCCDSD");
        fieldMapping.put("ZkStratumDescription.stratumName", "TCMC");
        fieldMapping.put("ZkStratumDescription.stratumColor", "TCYS");
        fieldMapping.put("ZkStratumDescription.stratumHumidity", "TCSID");
        fieldMapping.put("ZkStratumDescription.description", "TCMS");
        fieldMapping.put("ZkStratumDescription.weatheringDegree", "TCFHCD");
        fieldMapping.put("ZkStratumDescription.completeness", "TCZTX");
        fieldMapping.put("ZkStratumDescription.hardness", "TCJYCD");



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
    protected String performCustomCalculations(DataImportEntitysDTO dto, String projectId,Integer epsg) {
        String zkId=IdUtils.fastSimpleUUID();
        // 对实体进行一些后处理计算
        if (dto.getZkDesign().getBoreholeCode()!=null&&dto.getZkDesign().getCoordinateE()!=null) {
            ZkDesign zkDesign = dto.getZkDesign();
            zkDesign.setId(zkId);
            zkDesign.setBoreStatus(3);
            zkDesign.setIsFrozen(0);
            zkDesign.setBelongProjectId(projectId);
            zkDesign.setBoreCreator("PBIM导入");
            zkDesign.setBoreType("PBIM导入理正V85钻孔");
            zkDesign.setEpsg(epsg);
            zkDesign.setCoordinateE(zkDesign.getCoordinateE() % 1000000);
            dto.setZkDesign(zkDesign);
            ZkMeasure zkMeasure = dto.getZkMeasure();
            zkMeasure.setId(IdUtils.fastSimpleUUID());
            zkMeasure.setCoordinateE(zkMeasure.getCoordinateE() % 1000000);
            zkMeasure.setBoreholeId(zkDesign.getId());
            zkMeasure.setEpsg(epsg);
            dto.setZkMeasure(zkMeasure);
        }

        return zkId;
    }

    @Override
    protected void performPostProcessing(DataImportEntitysDTO dto, String zkId, String projectId, Integer epsg) {
        if (zkId!=null){
            if (!allAttributesNull(dto.getZkOpenHole())){
                ZkOpenHole zkOpenhole = dto.getZkOpenHole();
                zkOpenhole.setCreateTime(LocalDateTime.now());
                zkOpenhole.setOpenHoleUser("PBIM导入");
                zkOpenhole.setBoreholeId(zkId);
                zkOpenhole.setIsHinder(0);
                zkOpenhole.setIsDeviation(0);
                zkOpenhole.setRigCaptain("PBIM导入");
                zkOpenhole.setRigCode("PBIM导入");
                dto.setZkOpenHole(zkOpenhole);
            }

            if (!allAttributesNull(dto.getZkStratumDescription())){
                ZkStratumDescription zkStratumDescription = dto.getZkStratumDescription();
                zkStratumDescription.setId(IdUtils.fastSimpleUUID());
                zkStratumDescription.setBoreholeId(zkId);
                if(zkStratumDescription.getWeatheringDegree()!=null&&!zkStratumDescription.getWeatheringDegree().trim().isEmpty()){
                    zkStratumDescription.setStratumType("岩层");
                } else {
                    zkStratumDescription.setStratumType("土层");
                }
                zkStratumDescription.setStratumTopDepth(0.0);
                zkStratumDescription.setStratumIsChange(0);
                dto.setZkStratumDescription(zkStratumDescription);
            }
            if (!allAttributesNull(dto.getZkWaterLevel())){
                ZkWaterLevel zkWaterLevel = dto.getZkWaterLevel();
                zkWaterLevel.setId(IdUtils.fastSimpleUUID());
                zkWaterLevel.setBoreholeId(zkId);
                dto.setZkWaterLevel(zkWaterLevel);
            }
        }

    }

}
