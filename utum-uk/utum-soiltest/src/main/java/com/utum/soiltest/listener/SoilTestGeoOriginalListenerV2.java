package com.utum.soiltest.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import com.utum.soiltest.domain.vo.SoilTestGeoOriginalExcelDataV2;
import com.utum.soiltest.mapper.UkProjectSoilTestGeoOriginalMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 土工试验原始数据 Excel 读取监听器 - 模版2专用
 * 使用 EasyExcel 读取 Excel 数据
 * 模版2共51列，比模版1多14列
 * 
 * @author viewer
 * @date 2026-01-30
 */
@Slf4j
public class SoilTestGeoOriginalListenerV2 implements ReadListener<SoilTestGeoOriginalExcelDataV2> {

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

    /**
     * 三轴试验方法：UU/CU/CD
     */
    private String triaxialTestMethod;

    public SoilTestGeoOriginalListenerV2(UkProjectSoilTestGeoOriginalMapper mapper, String projectId, String userId, String entrustId) {
        this.mapper = mapper;
        this.projectId = projectId;
        this.userId = userId;
        this.entrustId = entrustId;
    }

    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        if (StringUtils.hasText(triaxialTestMethod)) {
            return;
        }
        triaxialTestMethod = resolveTriaxialTestMethod(headMap);
        if (StringUtils.hasText(triaxialTestMethod)) {
            log.info("识别到三轴试验方法：{}", triaxialTestMethod);
        }
    }

    /**
     * 每一条数据解析都会调用
     */
    @Override
    public void invoke(SoilTestGeoOriginalExcelDataV2 data, AnalysisContext context) {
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
    private boolean isEmptyRow(SoilTestGeoOriginalExcelDataV2 data) {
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
    private UkProjectSoilTestGeoOriginal convertToEntity(SoilTestGeoOriginalExcelDataV2 data) {
        UkProjectSoilTestGeoOriginal entity = new UkProjectSoilTestGeoOriginal();
        
        entity.setId(IdUtils.fastSimpleUUID());
        entity.setProjectId(projectId);
        entity.setEntrustId(entrustId);
        entity.setCreator(userId);
        entity.setTemplateType(2); // 模版2
        entity.setCreateTime(new Date());
        
        // 基本信息 (列0-4)
        entity.setLabNo(parseString(data.getLabNo()));
        entity.setSampleNo(parseString(data.getSampleNo()));
        entity.setLayerNo(parseString(data.getLayerNo()));
        entity.setDrillHoleNo(parseString(data.getDrillHoleNo()));
        entity.setDepth(parseString(data.getDepth()));
        
        // 土的物理性质 (列5-10)
        entity.setWaterContent(parseBigDecimal(data.getWaterContent()));
        entity.setSpecificGravity(parseBigDecimal(data.getSpecificGravity()));
        entity.setNaturalDensity(parseBigDecimal(data.getNaturalDensity()));
        entity.setDryDensity(parseBigDecimal(data.getDryDensity()));
        entity.setSaturation(parseBigDecimal(data.getSaturation()));
        entity.setVoidRatio(parseBigDecimal(data.getVoidRatio()));
        
        // 界限含水率 (列11-14)
        entity.setLiquidLimit(parseBigDecimal(data.getLiquidLimit()));
        entity.setPlasticLimit(parseBigDecimal(data.getPlasticLimit()));
        entity.setPlasticityIndex(parseBigDecimal(data.getPlasticityIndex()));
        entity.setLiquidityIndex(parseBigDecimal(data.getLiquidityIndex()));
        
        // 剪切试验 (列15-17)
        entity.setShearMethod(parseString(data.getShearMethod()));
        entity.setCohesionC(parseBigDecimal(data.getCohesionC()));
        entity.setInternalFrictionAngle(parseBigDecimal(data.getInternalFrictionAngle()));
        
        // ==================== 模版2新增字段 (列18-22) ====================
        entity.setTriaxialTestMethod(StringUtils.hasText(triaxialTestMethod) ? triaxialTestMethod : "UU");
        entity.setTriaxialUuCohesionCu(parseBigDecimal(data.getTriaxialUuCohesionCu()));
        entity.setTriaxialUuFrictionAngle(parseBigDecimal(data.getTriaxialUuFrictionAngle()));
        entity.setUnconfinedStrengthUndisturbed(parseBigDecimal(data.getUnconfinedStrengthUndisturbed()));
        entity.setUnconfinedStrengthRemolded(parseBigDecimal(data.getUnconfinedStrengthRemolded()));
        entity.setSensitivitySt(parseBigDecimal(data.getSensitivitySt()));
        
        // 固结系数 (列23-24)
        entity.setCv100(parseBigDecimal(data.getCv100()));
        entity.setCv200(parseBigDecimal(data.getCv200()));
        
        // 压缩性 (列25-29)
        entity.setCompressibilityCoeffA12(parseBigDecimal(data.getCompressibilityCoeffA12()));
        entity.setCompressionModulusEs12(parseBigDecimal(data.getCompressionModulusEs12()));
        entity.setPreConsolidationPressure(parseBigDecimal(data.getPreConsolidationPressure()));
        entity.setCompressionIndexCc(parseBigDecimal(data.getCompressionIndexCc()));
        entity.setSwellingIndexCs(parseBigDecimal(data.getSwellingIndexCs()));
        
        // 颗粒组成 (列30-35)
        entity.setParticleGravel(parseBigDecimal(data.getParticleGravel()));
        entity.setParticleSandCoarse(parseBigDecimal(data.getParticleSandCoarse()));
        entity.setParticleSandMedium(parseBigDecimal(data.getParticleSandMedium()));
        entity.setParticleSandFine(parseBigDecimal(data.getParticleSandFine()));
        entity.setParticleSilt(parseBigDecimal(data.getParticleSilt()));
        entity.setParticleClay(parseBigDecimal(data.getParticleClay()));
        
        // ==================== 模版2新增字段 (列36-44) ====================
        entity.setEffectiveDiameterD10(parseBigDecimal(data.getEffectiveDiameterD10()));
        entity.setAverageDiameterD50(parseBigDecimal(data.getAverageDiameterD50()));
        entity.setLimitingDiameterD60(parseBigDecimal(data.getLimitingDiameterD60()));
        entity.setUniformityCoeffCu(parseBigDecimal(data.getUniformityCoeffCu()));
        entity.setCurvatureCoeffCc(parseBigDecimal(data.getCurvatureCoeffCc()));
        entity.setAngleOfReposeDry(parseBigDecimal(data.getAngleOfReposeDry()));
        entity.setAngleOfReposeWet(parseBigDecimal(data.getAngleOfReposeWet()));
        entity.setFreeSwellingRatio(parseBigDecimal(data.getFreeSwellingRatio()));
        entity.setPermeabilityCoeff50kpa(parseBigDecimal(data.getPermeabilityCoeff50kpa()));
        
        // 土的化学分析 (列45-46)
        entity.setOrganicContent(parseBigDecimal(data.getOrganicContent()));
        entity.setPhValue(parseBigDecimal(data.getPhValue()));
        
        // 工程分类 (列47-48)
        entity.setSoilState(parseString(data.getSoilState()));
        entity.setSoilClassification(parseString(data.getSoilClassification()));
        
        // 土的描述说明 (列49-50)
        entity.setSoilColor(parseString(data.getSoilColor()));
        entity.setSoilDescription(parseString(data.getSoilDescription()));
        
        return entity;
    }

    /**
     * 解析字符串，处理空值和特殊字符
     */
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

    /**
     * 安全解析 BigDecimal
     */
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

    private String resolveTriaxialTestMethod(Map<Integer, ReadCellData<?>> headMap) {
        if (headMap == null || headMap.isEmpty()) {
            return null;
        }
        for (ReadCellData<?> cellData : headMap.values()) {
            if (cellData == null) {
                continue;
            }
            String method = resolveTriaxialTestMethod(cellData.getStringValue());
            if (StringUtils.hasText(method)) {
                return method;
            }
        }
        return null;
    }

    private String resolveTriaxialTestMethod(String cellValue) {
        if (!StringUtils.hasText(cellValue)) {
            return null;
        }
        String normalized = cellValue
            .replace('（', '(')
            .replace('）', ')')
            .replaceAll("\\s+", "")
            .toUpperCase(Locale.ROOT);

        if (normalized.contains("不固结不排水")) {
            return "UU";
        }
        if (normalized.contains("固结不排水")) {
            return "CU";
        }
        if (normalized.contains("固结排水")) {
            return "CD";
        }
        if (!normalized.contains("三轴")) {
            return null;
        }
        if (normalized.contains("(UU)") || normalized.endsWith("UU") || normalized.contains("三轴UU")) {
            return "UU";
        }
        if (normalized.contains("(CU)") || normalized.endsWith("CU") || normalized.contains("三轴CU")) {
            return "CU";
        }
        if (normalized.contains("(CD)") || normalized.endsWith("CD") || normalized.contains("三轴CD")) {
            return "CD";
        }
        return null;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailCount() {
        return failCount;
    }
}
