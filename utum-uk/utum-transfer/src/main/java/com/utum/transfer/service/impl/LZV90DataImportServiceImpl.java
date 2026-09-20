package com.utum.transfer.service.impl;

import com.utum.borehole.domain.*;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.transfer.domain.dto.DataImportEntitysDTO;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import static com.utum.transfer.utils.EntityCheckUtils.allAttributesNull;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@Service("LZV90DataImportServiceImpl")
public class LZV90DataImportServiceImpl extends AbstractDataImportService {


    /**
     * @Description 返回一个映射表，其中包含从数据库字段到 DTO 属性的映射关系。此映射表用于帮助将数据库表的列值转换成对应的 DTO 属性值。
     * @return Map<String, String> 映射表，键为 DTO 的属性路径（包含实体类名和属性名），值为数据库中对应的列名。
     * @Author gjh
     * @Date 2024/4/28
     */
    @Override
    protected Map<String, String> getFieldMapping() {
        Map<String, String> fieldMapping = new HashMap<>();
        // 各实体类字段的映射配置
        // ZkDesign 实体映射
        fieldMapping.put("ZkDesign.id", "ZKID");
        fieldMapping.put("ZkDesign.boreholeCode", "ZKBH");
        fieldMapping.put("ZkDesign.coordinateE", "ZKZBX");
        fieldMapping.put("ZkDesign.coordinateN", "ZKZBY");


        // ZkMeasure 实体映射
        fieldMapping.put("ZkMeasure.boreholeCode", "ZKBH");
        fieldMapping.put("ZkMeasure.coordinateE", "ZKZBX");
        fieldMapping.put("ZkMeasure.coordinateN", "ZKZBY");
        fieldMapping.put("ZkMeasure.altitude", "KKGC");

        // ZkOpenHole 实体映射


        // ZkWaterLevel 实体映射
        fieldMapping.put("ZkWaterLevel.groundwaterType", "DXSLX");
        fieldMapping.put("ZkWaterLevel.firstWaterLevel", "SWMS");
        fieldMapping.put("ZkWaterLevel.firstWaterTime", "KCSJ");


        // ZkStratumDescription 实体映射
        fieldMapping.put("ZkStratumDescription.boreholeId", "ZKID");
        fieldMapping.put("ZkStratumDescription.stratumCode", "DCBH");
        fieldMapping.put("ZkStratumDescription.stratumBottomDepth", "CDSD");
        fieldMapping.put("ZkStratumDescription.stratumName", "YXMC");
        fieldMapping.put("ZkStratumDescription.stratumColor", "YS");
        fieldMapping.put("ZkStratumDescription.stratumHumidity", "CSCD");
        fieldMapping.put("ZkStratumDescription.description", "DCMS");
        fieldMapping.put("ZkStratumDescription.weatheringDegree", "FHCD");
        fieldMapping.put("ZkStratumDescription.completeness", "WZCD");
        fieldMapping.put("ZkStratumDescription.stratumStatus", "CDZK");

//        // UkStandardStratum 实体映射
//        fieldMapping.put("UkStandardStratum.layerCode", "DCBH");
//        fieldMapping.put("UkStandardStratum.layerName", "YXMC");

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
        if (dto.getZkDesign().getBoreholeCode()!=null) {
            ZkDesign zkDesign = dto.getZkDesign();
            zkDesign.setId(zkId);
            zkDesign.setBoreStatus(3);
            zkDesign.setIsFrozen(0);
            zkDesign.setBelongProjectId(projectId);
            zkDesign.setBoreCreator("PBIM导入");
            zkDesign.setBoreType("PBIM导入理正V90钻孔");
            zkDesign.setEpsg(epsg);
            zkDesign.setCoordinateE(zkDesign.getCoordinateE() % 1000000);
            dto.setZkDesign(zkDesign);
            ZkMeasure zkMeasure = dto.getZkMeasure();
            zkMeasure.setId(IdUtils.fastSimpleUUID());
            zkMeasure.setCoordinateE(zkMeasure.getCoordinateE() % 1000000);
            zkMeasure.setBoreholeId(zkId);
            zkMeasure.setEpsg(epsg);
            dto.setZkMeasure(zkMeasure);

        }
        return zkId;
    }

    @Override
    protected void performPostProcessing(DataImportEntitysDTO dto, String zkId, String projectId, Integer epsg) {


        if (zkId!=null && !allAttributesNull(dto.getZkOpenHole())){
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
        if (dto.getUkStandardStratum().getLayerCode()!=null){
            System.out.println(dto.getUkStandardStratum().getLayerCode());
        }

        if (!allAttributesNull(dto.getUkStandardStratum())){
            UkStandardStratum ukStandardStratum = dto.getUkStandardStratum();
            ukStandardStratum.setBelongProjectId(projectId);
            String layerName = ukStandardStratum.getLayerName();
            if (ukStandardStratum.getLayerCode()==null){
                ukStandardStratum.setLayerCode(String.valueOf(UUID.randomUUID()));
            }
            if (layerName != null) {
                int indexOfYAN = layerName.indexOf("岩");
                if (indexOfYAN >= 0) {
                    ukStandardStratum.setLayerType("岩层");
                } else {
                    ukStandardStratum.setLayerType("土层");
                }
            } else {
                // 处理或记录 layerName 为 null 的情况
                System.err.println("Layer name is null for UkStandardStratum.");
                ukStandardStratum.setLayerType("未知层类型"); // 设置默认类型或其他处理
                ukStandardStratum.setLayerName("未知层名称");
            }
            dto.setUkStandardStratum(ukStandardStratum);
        }
        if (zkId==null){
            System.out.println(dto);
        }

        if (zkId!=null && !allAttributesNull(dto.getZkStratumDescription()) && dto.getZkStratumDescription().getStratumBottomDepth()!=null){
            ZkStratumDescription zkStratumDescription = dto.getZkStratumDescription();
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


        if (zkId!=null && !allAttributesNull(dto.getZkWaterLevel())){
            ZkWaterLevel zkWaterLevel = dto.getZkWaterLevel();
            zkWaterLevel.setId(IdUtils.fastSimpleUUID());
            zkWaterLevel.setBoreholeId(zkId);
            dto.setZkWaterLevel(zkWaterLevel);
        }

    }


}
