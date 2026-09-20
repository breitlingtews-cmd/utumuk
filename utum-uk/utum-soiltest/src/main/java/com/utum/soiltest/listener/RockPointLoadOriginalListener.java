package com.utum.soiltest.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.vo.RockPointLoadOriginalExcelData;
import com.utum.soiltest.mapper.UkProjectRockPointLoadOriginalMapper;
import com.utum.soiltest.util.RockPointLoadCalculator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 岩石点载荷试验原始数据 Excel 读取监听器
 * 
 * 原始记录表结构说明：
 * - 每个样品有9行数据（9个测试点）
 * - 前5列（试样编号、钻孔编号、取样深度、野外定名、颜色）只在第一行显示
 * - 后续8行的前5列是空的，需要继承第一行的值
 * - 9个样品录完后，如果下一行第一列为空，说明数据结束
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Slf4j
public class RockPointLoadOriginalListener implements ReadListener<RockPointLoadOriginalExcelData> {

    private static final int BATCH_COUNT = 100;
    
    private List<UkProjectRockPointLoadOriginal> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
    
    private final UkProjectRockPointLoadOriginalMapper mapper;
    private final String projectId;
    private final String userId;
    private final String entrustId;
    
    private int successCount = 0;
    private int failCount = 0;
    private int sortIndex = 0;
    
    // 保存前一行的基本信息，用于继承
    private String lastSampleNo;
    private String lastDrillHoleNo;
    private String lastSampleDepth;
    private String lastFieldName;
    private String lastRockColor;
    
    // 是否已遇到数据结束标志
    private boolean dataEnded = false;

    public RockPointLoadOriginalListener(UkProjectRockPointLoadOriginalMapper mapper, String projectId, String userId, String entrustId) {
        this.mapper = mapper;
        this.projectId = projectId;
        this.userId = userId;
        this.entrustId = entrustId;
    }

    @Override
    public void invoke(RockPointLoadOriginalExcelData data, AnalysisContext context) {
        // 如果已经检测到数据结束，跳过所有后续行
        if (dataEnded) {
            return;
        }
        
        if (data == null) {
            return;
        }
        
        // 检查是否为数据结束标志
        if (isDataEndMarker(data)) {
            dataEnded = true;
            log.info("检测到数据结束标志，停止导入。已导入样品行数: {}", successCount + cachedDataList.size());
            return;
        }
        
        try {
            // 继承前5列的基本信息（如果当前行为空）
            inheritBasicInfo(data);
            
            sortIndex++;
            UkProjectRockPointLoadOriginal entity = convertToEntity(data);
            entity.setSortOrder(sortIndex);
            cachedDataList.add(entity);
            
            if (cachedDataList.size() >= BATCH_COUNT) {
                saveData();
                cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
            }
        } catch (Exception e) {
            failCount++;
            log.error("解析数据异常，行号：{}", context.readRowHolder().getRowIndex(), e);
        }
    }

    /**
     * 继承前5列的基本信息
     * 如果当前行的前5列为空，则使用上一行保存的值
     */
    private void inheritBasicInfo(RockPointLoadOriginalExcelData data) {
        // 如果当前行有试样编号，说明是新样品的第一行，更新保存的基本信息
        if (StringUtils.hasText(data.getSampleNo())) {
            lastSampleNo = normalizeBasicInfoValue(data.getSampleNo());
            lastDrillHoleNo = normalizeBasicInfoValue(data.getDrillHoleNo());
            lastSampleDepth = normalizeBasicInfoValue(data.getSampleDepth());
            lastFieldName = normalizeBasicInfoValue(data.getFieldName());
            lastRockColor = normalizeBasicInfoValue(data.getRockColor());
        } else {
            // 当前行试样编号为空，继承上一行的基本信息
            data.setSampleNo(lastSampleNo);
            data.setDrillHoleNo(coalesceBasicInfoValue(data.getDrillHoleNo(), lastDrillHoleNo));
            data.setSampleDepth(coalesceBasicInfoValue(data.getSampleDepth(), lastSampleDepth));
            data.setFieldName(coalesceBasicInfoValue(data.getFieldName(), lastFieldName));
            data.setRockColor(coalesceBasicInfoValue(data.getRockColor(), lastRockColor));
        }
    }

    /**
     * 判断是否为数据结束标志
     * 规则：当9个样品录完后，如果下一行第一列为空且没有测试数据，说明数据结束
     */
    private boolean isDataEndMarker(RockPointLoadOriginalExcelData data) {
        // 如果当前行第一列（试样编号）有值，说明是新样品开始，不是结束标志
        if (StringUtils.hasText(data.getSampleNo())) {
            return false;
        }
        
        // 如果还没有录入过任何数据，第一列为空也不是结束标志（可能是表头后的空行）
        if (lastSampleNo == null) {
            // 检查是否有测试数据
            return !hasTestData(data);
        }
        
        // 当前行第一列为空，检查是否有测试数据
        // 如果有测试数据，说明是同一样品的后续测试点
        // 如果没有测试数据，说明数据结束
        return !hasTestData(data);
    }
    
    /**
     * 检查是否有测试数据
     * 注意：Excel空单元格可能被读取为"0"或"0.0"，需要过滤
     */
    private boolean hasTestData(RockPointLoadOriginalExcelData data) {
        return isValidValue(data.getFailureHeight()) 
            || isValidValue(data.getFailureWidth())
            || isValidValue(data.getDe())
            || isValidValue(data.getFailureLoad())
            || isValidValue(data.getPointLoadIndex())
            || isValidValue(data.getUncorrectedStrength());
    }
    
    /**
     * 检查值是否有效（非空、非0、非空字符串）
     */
    private boolean isValidValue(String value) {
        if (!StringUtils.hasText(value)) {
            return false;
        }
        value = value.trim();
        // 过滤空值标记、0值
        if ("".equals(value) || "0".equals(value) || "0.0".equals(value) 
            || "--".equals(value) || "-".equals(value) || "/".equals(value)) {
            return false;
        }
        // 尝试解析为数字，如果是0也返回false
        try {
            BigDecimal num = new BigDecimal(value.startsWith("*") ? value.substring(1) : value);
            if (num.compareTo(BigDecimal.ZERO) == 0) {
                return false;
            }
        } catch (NumberFormatException e) {
            // 非数字，可能是有效的文本值
        }
        return true;
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!cachedDataList.isEmpty()) {
            saveData();
        }
        log.info("所有数据解析完成！成功导入：{}条，失败：{}条", successCount, failCount);
    }

    private void saveData() {
        try {
            mapper.batchInsert(cachedDataList);
            successCount += cachedDataList.size();
        } catch (Exception e) {
            failCount += cachedDataList.size();
            log.error("批量保存失败", e);
        }
    }

    private UkProjectRockPointLoadOriginal convertToEntity(RockPointLoadOriginalExcelData data) {
        UkProjectRockPointLoadOriginal entity = new UkProjectRockPointLoadOriginal();
        
        entity.setId(IdUtils.fastSimpleUUID());
        entity.setProjectId(projectId);
        entity.setEntrustId(entrustId);
        entity.setCreator(userId);
        entity.setCreateTime(new Date());
        
        entity.setSampleNo(parseString(data.getSampleNo()));
        entity.setDrillHoleNo(parseString(data.getDrillHoleNo()));
        entity.setSampleDepth(parseString(data.getSampleDepth()));
        entity.setFieldName(parseString(data.getFieldName()));
        entity.setRockColor(parseString(data.getRockColor()));
        entity.setTestType(parseString(data.getTestType()));
        entity.setTestState(parseString(data.getTestState()));
        entity.setFailureHeight(parseBigDecimal(data.getFailureHeight()));
        entity.setFailureWidth(parseBigDecimal(data.getFailureWidth()));
        entity.setMass(parseBigDecimal(data.getMass()));
        entity.setDe(parseBigDecimal(data.getDe()));
        entity.setFailureLoad(parseBigDecimal(data.getFailureLoad()));
        entity.setUncorrectedStrength(parseBigDecimal(data.getUncorrectedStrength()));
        entity.setPointLoadIndex(parseBigDecimal(data.getPointLoadIndex()));
        entity.setAnisotropyIndex(parseBigDecimal(data.getAnisotropyIndex()));
        entity.setUniaxialStrength(parseBigDecimal(data.getUniaxialStrength()));
        RockPointLoadCalculator.apply(entity);
        
        return entity;
    }

    private String parseString(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        value = value.trim();
        // 过滤空值标记
        if ("--".equals(value) || "-".equals(value) || "/".equals(value) || "".equals(value)) {
            return null;
        }
        return value;
    }

    private String coalesceBasicInfoValue(String value, String fallback) {
        String normalized = normalizeBasicInfoValue(value);
        return normalized != null ? normalized : fallback;
    }

    private String normalizeBasicInfoValue(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String normalized = value.trim();
        if ("".equals(normalized)
            || "0".equals(normalized)
            || "0.0".equals(normalized)
            || "null".equalsIgnoreCase(normalized)
            || "--".equals(normalized)
            || "-".equals(normalized)
            || "/".equals(normalized)) {
            return null;
        }
        return normalized;
    }

    private BigDecimal parseBigDecimal(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            value = value.trim();
            // 处理带星号的值（如 *0.409 表示异常值）
            if (value.startsWith("*")) {
                value = value.substring(1);
            }
            // 过滤空值标记
            if ("--".equals(value) || "-".equals(value) || "/".equals(value) || "".equals(value)) {
                return null;
            }
            BigDecimal result = new BigDecimal(value);
            return result;
        } catch (NumberFormatException e) {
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
