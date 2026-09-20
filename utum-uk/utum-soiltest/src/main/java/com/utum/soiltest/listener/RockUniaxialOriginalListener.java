package com.utum.soiltest.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import com.utum.soiltest.domain.vo.RockUniaxialOriginalExcelData;
import com.utum.soiltest.mapper.UkProjectRockUniaxialOriginalMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 岩石单轴抗压试验原始数据 Excel 读取监听器
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Slf4j
public class RockUniaxialOriginalListener implements ReadListener<RockUniaxialOriginalExcelData> {

    private static final int BATCH_COUNT = 100;
    
    private List<UkProjectRockUniaxialOriginal> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
    
    private final UkProjectRockUniaxialOriginalMapper mapper;
    private final String projectId;
    private final String userId;
    private final String entrustId;
    
    private int successCount = 0;
    private int failCount = 0;
    private int sortIndex = 0;

    public RockUniaxialOriginalListener(UkProjectRockUniaxialOriginalMapper mapper, String projectId, String userId, String entrustId) {
        this.mapper = mapper;
        this.projectId = projectId;
        this.userId = userId;
        this.entrustId = entrustId;
    }

    @Override
    public void invoke(RockUniaxialOriginalExcelData data, AnalysisContext context) {
        // 跳过空行
        if (data == null || isEmptyRow(data)) {
            log.debug("跳过空行，行号：{}", context.readRowHolder().getRowIndex());
            return;
        }
        
        try {
            sortIndex++;
            UkProjectRockUniaxialOriginal entity = convertToEntity(data);
            entity.setSortOrder(sortIndex);
            cachedDataList.add(entity);
            
            if (cachedDataList.size() >= BATCH_COUNT) {
                saveData();
                cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
            }
        } catch (Exception e) {
            failCount++;
            log.error("解析数据异常，行号：{}，数据：{}", context.readRowHolder().getRowIndex(), data, e);
        }
    }

    private boolean isEmptyRow(RockUniaxialOriginalExcelData data) {
        return !StringUtils.hasText(data.getSampleNo()) && !StringUtils.hasText(data.getFieldNo());
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!cachedDataList.isEmpty()) {
            saveData();
        }
        log.info("所有数据解析完成！成功导入：{}条，失败：{}条", successCount, failCount);
    }

    private void saveData() {
        log.info("开始批量保存数据，共{}条", cachedDataList.size());
        try {
            mapper.batchInsert(cachedDataList);
            successCount += cachedDataList.size();
            log.info("批量保存成功");
        } catch (Exception e) {
            failCount += cachedDataList.size();
            log.error("批量保存失败", e);
        }
    }

    private UkProjectRockUniaxialOriginal convertToEntity(RockUniaxialOriginalExcelData data) {
        UkProjectRockUniaxialOriginal entity = new UkProjectRockUniaxialOriginal();
        
        entity.setId(IdUtils.fastSimpleUUID());
        entity.setProjectId(projectId);
        entity.setEntrustId(entrustId); // 设置委托ID
        entity.setCreator(userId); // 设置创建者
        entity.setCreateTime(new Date());
        
        // 基本信息
        entity.setSampleNo(parseString(data.getSampleNo()));
        entity.setFieldNo(parseString(data.getFieldNo()));
        entity.setSampleDepth(parseString(data.getSampleDepth()));
        entity.setFieldName(parseString(data.getFieldName()));
        entity.setRockColor(parseString(data.getRockColor()));
        
        // 质量测量
        entity.setMass1(parseBigDecimal(data.getMass1()));
        entity.setMass2(parseBigDecimal(data.getMass2()));
        entity.setMass3(parseBigDecimal(data.getMass3()));
        
        // 高度测量
        entity.setHeight1(parseBigDecimal(data.getHeight1()));
        entity.setHeight2(parseBigDecimal(data.getHeight2()));
        entity.setHeight3(parseBigDecimal(data.getHeight3()));
        
        // 直径测量
        entity.setDiameter1(parseBigDecimal(data.getDiameter1()));
        entity.setDiameter2(parseBigDecimal(data.getDiameter2()));
        entity.setDiameter3(parseBigDecimal(data.getDiameter3()));
        
        // 密度
        entity.setNaturalDensity(parseBigDecimal(data.getNaturalDensity()));
        entity.setDriedDensity(parseBigDecimal(data.getDriedDensity()));
        entity.setSaturatedDensity(parseBigDecimal(data.getSaturatedDensity()));
        
        // 高径比
        entity.setHeightDiameterRatio1(parseBigDecimal(data.getHeightDiameterRatio1()));
        entity.setHeightDiameterRatio2(parseBigDecimal(data.getHeightDiameterRatio2()));
        entity.setHeightDiameterRatio3(parseBigDecimal(data.getHeightDiameterRatio3()));
        
        // 极限荷载
        entity.setFailureLoad1(parseBigDecimal(data.getFailureLoad1()));
        entity.setFailureLoad2(parseBigDecimal(data.getFailureLoad2()));
        entity.setFailureLoad3(parseBigDecimal(data.getFailureLoad3()));
        
        // 天然抗压强度
        entity.setNaturalStrength1(parseBigDecimal(data.getNaturalStrength1()));
        entity.setNaturalStrength2(parseBigDecimal(data.getNaturalStrength2()));
        entity.setNaturalStrength3(parseBigDecimal(data.getNaturalStrength3()));
        entity.setNaturalConvertedStrength1(parseBigDecimal(data.getNaturalConvertedStrength1()));
        entity.setNaturalConvertedStrength2(parseBigDecimal(data.getNaturalConvertedStrength2()));
        entity.setNaturalConvertedStrength3(parseBigDecimal(data.getNaturalConvertedStrength3()));
        entity.setNaturalAvgStrength(parseBigDecimal(data.getNaturalAvgStrength()));
        
        // 风干抗压强度
        entity.setDriedStrength1(parseBigDecimal(data.getDriedStrength1()));
        entity.setDriedStrength2(parseBigDecimal(data.getDriedStrength2()));
        entity.setDriedStrength3(parseBigDecimal(data.getDriedStrength3()));
        entity.setDriedConvertedStrength1(parseBigDecimal(data.getDriedConvertedStrength1()));
        entity.setDriedConvertedStrength2(parseBigDecimal(data.getDriedConvertedStrength2()));
        entity.setDriedConvertedStrength3(parseBigDecimal(data.getDriedConvertedStrength3()));
        entity.setDriedAvgStrength(parseBigDecimal(data.getDriedAvgStrength()));
        
        // 饱和抗压强度
        entity.setSaturatedStrength1(parseBigDecimal(data.getSaturatedStrength1()));
        entity.setSaturatedStrength2(parseBigDecimal(data.getSaturatedStrength2()));
        entity.setSaturatedStrength3(parseBigDecimal(data.getSaturatedStrength3()));
        entity.setSaturatedConvertedStrength1(parseBigDecimal(data.getSaturatedConvertedStrength1()));
        entity.setSaturatedConvertedStrength2(parseBigDecimal(data.getSaturatedConvertedStrength2()));
        entity.setSaturatedConvertedStrength3(parseBigDecimal(data.getSaturatedConvertedStrength3()));
        entity.setSaturatedAvgStrength(parseBigDecimal(data.getSaturatedAvgStrength()));
        
        // 备注
        entity.setRemark(parseString(data.getRemark()));
        
        return entity;
    }

    private String parseString(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        value = value.trim();
        if ("--".equals(value) || "-".equals(value) || "".equals(value) || "/".equals(value)) {
            return null;
        }
        return value;
    }

    private BigDecimal parseBigDecimal(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            value = value.trim();
            if ("--".equals(value) || "-".equals(value) || "".equals(value) || "/".equals(value)) {
                return null;
            }
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            log.warn("数值解析失败: {}", value);
            return null;
        }
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailCount() {
        return failCount;
    }
}
