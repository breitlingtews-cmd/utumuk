package com.utum.soiltest.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import com.utum.soiltest.domain.vo.SoilTestGeoOriginalExcelData;
import com.utum.soiltest.mapper.UkProjectSoilTestGeoOriginalMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 土工试验原始数据 Excel 读取监听器
 * 使用 EasyExcel 读取 Excel 数据
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Slf4j
public class SoilTestGeoOriginalListener implements ReadListener<SoilTestGeoOriginalExcelData> {

    /**
     * 每隔100条存储数据库，然后清理list，方便内存回收
     */
    private static final int BATCH_COUNT = 100;
    
    /**
     * 缓存的数据
     */
    private List<UkProjectSoilTestGeoOriginal> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
    
    /**
     * Mapper
     */
    private final UkProjectSoilTestGeoOriginalMapper mapper;
    
    /**
     * 项目ID
     */
    private final String projectId;
    
    /**
     * 创建者ID
     */
    private final String userId;
    
    /**
     * 委托ID
     */
    private final String entrustId;
    
    /**
     * 成功导入的条数
     */
    private int successCount = 0;
    
    /**
     * 失败的条数
     */
    private int failCount = 0;
    
    /**
     * 行号计数器（用于保持原表顺序）
     */
    private int sortIndex = 0;

    public SoilTestGeoOriginalListener(UkProjectSoilTestGeoOriginalMapper mapper, String projectId, String userId, String entrustId) {
        this.mapper = mapper;
        this.projectId = projectId;
        this.userId = userId;
        this.entrustId = entrustId;
    }

    /**
     * 每一条数据解析都会调用
     */
    @Override
    public void invoke(SoilTestGeoOriginalExcelData data, AnalysisContext context) {
        // 跳过空行：检查多个关键字段是否都为空
        if (data == null || isEmptyRow(data)) {
            log.debug("跳过空行，行号：{}", context.readRowHolder().getRowIndex());
            return;
        }
        
        try {
            sortIndex++;
            UkProjectSoilTestGeoOriginal entity = convertToEntity(data);
            entity.setSortOrder(sortIndex);
            cachedDataList.add(entity);
            
            // 达到BATCH_COUNT了，需要去存储一次数据库，防止数据几万条数据在内存，容易OOM
            if (cachedDataList.size() >= BATCH_COUNT) {
                saveData();
                // 存储完成清理list
                cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
            }
        } catch (Exception e) {
            failCount++;
            log.error("解析数据异常，行号：{}，数据：{}", context.readRowHolder().getRowIndex(), data, e);
        }
    }

    /**
     * 检查是否为空行
     * 室内编号和土样编号都为空时认为是空行
     */
    private boolean isEmptyRow(SoilTestGeoOriginalExcelData data) {
        return !StringUtils.hasText(data.getLabNo()) && !StringUtils.hasText(data.getSampleNo());
    }

    /**
     * 所有数据解析完成后调用
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 保存剩余的数据
        if (!cachedDataList.isEmpty()) {
            saveData();
        }
        log.info("所有数据解析完成！成功导入：{}条，失败：{}条", successCount, failCount);
    }

    /**
     * 保存数据到数据库
     */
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

    /**
     * 将 Excel 数据转换为实体对象
     */
    private UkProjectSoilTestGeoOriginal convertToEntity(SoilTestGeoOriginalExcelData data) {
        UkProjectSoilTestGeoOriginal entity = new UkProjectSoilTestGeoOriginal();
        
        entity.setId(IdUtils.fastSimpleUUID());
        entity.setProjectId(projectId);
        entity.setEntrustId(entrustId); // 设置委托ID
        entity.setCreator(userId); // 设置创建者
        entity.setTemplateType(1); // 模版1
        entity.setCreateTime(new Date());
        
        // 基本信息 - 使用 parseString 处理空值
        entity.setLabNo(parseString(data.getLabNo()));
        entity.setSampleNo(parseString(data.getSampleNo()));
        entity.setLayerNo(parseString(data.getLayerNo()));
        entity.setDrillHoleNo(parseString(data.getDrillHoleNo()));
        entity.setDepth(parseString(data.getDepth()));
        
        // 土的物理性质
        entity.setWaterContent(parseBigDecimal(data.getWaterContent()));
        entity.setSpecificGravity(parseBigDecimal(data.getSpecificGravity()));
        entity.setNaturalDensity(parseBigDecimal(data.getNaturalDensity()));
        entity.setDryDensity(parseBigDecimal(data.getDryDensity()));
        entity.setSaturation(parseBigDecimal(data.getSaturation()));
        entity.setVoidRatio(parseBigDecimal(data.getVoidRatio()));
        
        // 界限含水率
        entity.setLiquidLimit(parseBigDecimal(data.getLiquidLimit()));
        entity.setPlasticLimit(parseBigDecimal(data.getPlasticLimit()));
        entity.setPlasticityIndex(parseBigDecimal(data.getPlasticityIndex()));
        entity.setLiquidityIndex(parseBigDecimal(data.getLiquidityIndex()));
        
        // 剪切试验
        entity.setShearMethod(parseString(data.getShearMethod()));
        entity.setCohesionC(parseBigDecimal(data.getCohesionC()));
        entity.setInternalFrictionAngle(parseBigDecimal(data.getInternalFrictionAngle()));
        
        // 固结系数
        entity.setCv100(parseBigDecimal(data.getCv100()));
        entity.setCv200(parseBigDecimal(data.getCv200()));
        
        // 压缩性
        entity.setCompressibilityCoeffA12(parseBigDecimal(data.getCompressibilityCoeffA12()));
        entity.setCompressionModulusEs12(parseBigDecimal(data.getCompressionModulusEs12()));
        
        // 先期固结压力
        entity.setPreConsolidationPressure(parseBigDecimal(data.getPreConsolidationPressure()));
        entity.setCompressionIndexCc(parseBigDecimal(data.getCompressionIndexCc()));
        entity.setSwellingIndexCs(parseBigDecimal(data.getSwellingIndexCs()));
        
        // 颗粒组成
        entity.setParticleGravel(parseBigDecimal(data.getParticleGravel()));
        entity.setParticleSandCoarse(parseBigDecimal(data.getParticleSandCoarse()));
        entity.setParticleSandMedium(parseBigDecimal(data.getParticleSandMedium()));
        entity.setParticleSandFine(parseBigDecimal(data.getParticleSandFine()));
        entity.setParticleSilt(parseBigDecimal(data.getParticleSilt()));
        entity.setParticleClay(parseBigDecimal(data.getParticleClay()));
        
        // 土的化学分析
        entity.setOrganicContent(parseBigDecimal(data.getOrganicContent()));
        entity.setPhValue(parseBigDecimal(data.getPhValue()));
        
        // 工程分类
        entity.setSoilState(parseString(data.getSoilState()));
        entity.setSoilClassification(parseString(data.getSoilClassification()));
        
        // 土的描述说明
        entity.setSoilColor(parseString(data.getSoilColor()));
        entity.setSoilDescription(parseString(data.getSoilDescription()));
        
        return entity;
    }

    /**
     * 解析字符串，处理空值和特殊字符
     * 空字符串、"--"、"-" 等都返回 null
     */
    private String parseString(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        value = value.trim();
        // 跳过特殊占位符
        if ("--".equals(value) || "-".equals(value) || "".equals(value) || "/".equals(value)) {
            return null;
        }
        return value;
    }

    /**
     * 安全解析 BigDecimal
     * 空字符串、"--"、"-" 等都返回 null
     */
    private BigDecimal parseBigDecimal(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            // 去掉可能存在的空格
            value = value.trim();
            // 跳过非数字值（如 "--"、"-"、"/"、空字符串等）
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
