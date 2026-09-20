package com.utum.soiltest.service.impl;

import com.utum.common.utils.StringUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import com.utum.soiltest.domain.UkTestEntrust;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.ReportHeaderInfo;
import com.utum.soiltest.domain.vo.UkEntrustBatchVo;
import com.utum.soiltest.mapper.GeoSoilSolubleSaltProcessMapper;
import com.utum.soiltest.mapper.GeoReportHeaderConfigMapper;
import com.utum.soiltest.mapper.GeoWaterCorrosionProcessMapper;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.mapper.UkTestEntrustMapper;
import com.utum.soiltest.mapper.ZkEntrustSampingMapper;
import com.utum.soiltest.service.IGeoReportHeaderConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 成果表表头配置Service业务层处理
 *
 * @author codex
 * @date 2026-06-12
 */
@Service
public class GeoReportHeaderConfigServiceImpl implements IGeoReportHeaderConfigService {

    public static final String GEO_BUSINESS_TYPE = "1";
    public static final String ROCK_UNIAXIAL_BUSINESS_TYPE = "2";
    public static final String ROCK_POINT_LOAD_BUSINESS_TYPE = "3";
    public static final String WATER_CORROSION_BUSINESS_TYPE = "4";
    public static final String SOIL_SOLUBLE_SALT_BUSINESS_TYPE = "5";
    public static final String WATER_STANDARD_NB_T_35052_2015 = "NB_T_35052_2015";
    public static final String WATER_STANDARD_TB_10104_2003 = "TB_10104_2003";
    public static final String SOIL_STANDARD_GB_T_50123_2019 = "GB_T_50123_2019";
    public static final String SOIL_STANDARD_JTG_3430_2020 = "JTG_3430_2020";
    public static final String SOIL_STANDARD_TB_10102_2010 = "TB_10102_2010";
    public static final String ROCK_POINT_LOAD_STANDARD_GB_T_50266_2013 = "GB_T_50266_2013";
    public static final String ROCK_POINT_LOAD_STANDARD_JTG_E41_2005 = "JTG_E41_2005";
    public static final String ROCK_POINT_LOAD_STANDARD_TB_10115_2014 = "TB_10115_2014";
    public static final String ROCK_POINT_LOAD_STANDARD_SL_T_264_2020 = "SL_T_264_2020";
    public static final String ROCK_POINT_LOAD_STANDARD_OTHER = "OTHER";

    @Autowired
    private GeoReportHeaderConfigMapper headerConfigMapper;

    @Autowired
    private UkEntrustBatchMapper batchMapper;

    @Autowired
    private ZkEntrustSampingMapper sampingMapper;

    @Autowired
    private UkTestEntrustMapper entrustMapper;

    @Autowired
    private GeoWaterCorrosionProcessMapper waterCorrosionMapper;

    @Autowired
    private GeoSoilSolubleSaltProcessMapper solubleSaltMapper;

    @Override
    public GeoReportHeaderConfig selectByProjectAndBusinessType(String projectId, String businessType) {
        return headerConfigMapper.selectByProjectAndBusinessType(projectId, normalizeBusinessType(businessType));
    }

    @Override
    public GeoReportHeaderConfig selectEffectiveConfig(String projectId, String businessType) {
        String normalizedBusinessType = normalizeBusinessType(businessType);
        GeoReportHeaderConfig saved = selectByProjectAndBusinessType(projectId, normalizedBusinessType);
        if (saved != null) {
            normalizeBlankFields(saved);
            return saved;
        }
        return buildDefaultConfig(projectId, normalizedBusinessType);
    }

    @Override
    public GeoReportHeaderConfig selectEffectiveSampleConfig(String sampleId, String businessType) {
        String normalizedBusinessType = normalizeBusinessType(businessType);
        GeoReportHeaderConfig saved = headerConfigMapper.selectBySampleAndBusinessType(sampleId, normalizedBusinessType);
        if (saved != null) {
            normalizeBlankFields(saved);
            return saved;
        }
        return buildDefaultSampleConfig(sampleId, normalizedBusinessType);
    }

    @Override
    public GeoReportHeaderConfig saveGeoReportHeaderConfig(GeoReportHeaderConfig config) {
        if (config == null || StringUtils.isEmpty(config.getProjectId())) {
            throw new IllegalArgumentException("项目ID不能为空");
        }

        String businessType = normalizeBusinessType(config.getBusinessType());
        config.setBusinessType(businessType);
        normalizeBlankFields(config);

        GeoReportHeaderConfig existing = selectByProjectAndBusinessType(config.getProjectId(), businessType);
        if (existing == null) {
            config.setId(IdUtils.fastSimpleUUID());
            headerConfigMapper.insertGeoReportHeaderConfig(config);
            return config;
        }

        config.setId(existing.getId());
        headerConfigMapper.updateGeoReportHeaderConfig(config);
        return selectByProjectAndBusinessType(config.getProjectId(), businessType);
    }

    @Override
    public GeoReportHeaderConfig saveSampleReportHeaderConfig(GeoReportHeaderConfig config) {
        if (config == null || StringUtils.isEmpty(config.getSampleId())) {
            throw new IllegalArgumentException("样品ID不能为空");
        }

        String businessType = normalizeBusinessType(config.getBusinessType());
        config.setBusinessType(businessType);
        normalizeBlankFields(config);
        if (StringUtils.isEmpty(config.getProjectId())) {
            GeoReportHeaderConfig defaultConfig = buildDefaultSampleConfig(config.getSampleId(), businessType);
            config.setProjectId(defaultConfig.getProjectId());
        }

        GeoReportHeaderConfig existing = headerConfigMapper.selectBySampleAndBusinessType(config.getSampleId(), businessType);
        if (existing == null) {
            config.setId(IdUtils.fastSimpleUUID());
            headerConfigMapper.insertGeoReportHeaderConfig(config);
            return config;
        }

        config.setId(existing.getId());
        if (StringUtils.isEmpty(config.getProjectId())) {
            config.setProjectId(existing.getProjectId());
        }
        headerConfigMapper.updateGeoReportHeaderConfig(config);
        return headerConfigMapper.selectBySampleAndBusinessType(config.getSampleId(), businessType);
    }

    @Override
    public GeoReportHeaderConfig resolveRockPointLoadExportConfig(String projectId, String executionStandard,
                                                                  Boolean instrumentChecked) {
        GeoReportHeaderConfig config = selectEffectiveConfig(projectId, ROCK_POINT_LOAD_BUSINESS_TYPE);
        if (StringUtils.isNotEmpty(executionStandard)) {
            config.setExecutionStandard(normalizeRockPointLoadExecutionStandard(executionStandard));
        }
        if (instrumentChecked != null) {
            config.setInstrumentChecked(instrumentChecked);
        }
        return config;
    }

    @Override
    public GeoReportHeaderConfig saveRockPointLoadExportOptions(String projectId, String executionStandard,
                                                                Boolean instrumentChecked, String username) {
        GeoReportHeaderConfig config = resolveRockPointLoadExportConfig(
                projectId, executionStandard, instrumentChecked);
        config.setCreateBy(firstNonBlank(config.getCreateBy(), username));
        config.setUpdateBy(username);
        return saveGeoReportHeaderConfig(config);
    }

    private GeoReportHeaderConfig buildDefaultConfig(String projectId, String businessType) {
        GeoReportHeaderConfig config = new GeoReportHeaderConfig();
        config.setProjectId(projectId);
        config.setBusinessType(businessType);

        ReportHeaderInfo headerInfo = batchMapper.selectReportHeaderInfo(projectId);
        config.setEntrustingOrganization(headerInfo != null ? nullToEmpty(headerInfo.getOwnerCompany()) : "");
        config.setProjectName(headerInfo != null ? nullToEmpty(headerInfo.getProjectName()) : "");

        String orderType = resolveOrderType(businessType);
        String testNumber = StringUtils.isNotEmpty(orderType)
                ? batchMapper.selectTestNumbersByProjectId(projectId, orderType)
                : "";
        config.setTestNumber(nullToEmpty(testNumber));

        SimpleDateFormat sdf = new SimpleDateFormat(resolveDatePattern(businessType));
        config.setReportDate(sdf.format(new Date()));
        config.setExecutionStandard(defaultExecutionStandard(businessType));
        if (ROCK_POINT_LOAD_BUSINESS_TYPE.equals(businessType)) {
            config.setInstrumentChecked(Boolean.TRUE);
        }
        return config;
    }

    private GeoReportHeaderConfig buildDefaultSampleConfig(String sampleId, String businessType) {
        SampleHeaderContext context = loadSampleHeaderContext(sampleId, businessType);
        GeoReportHeaderConfig config = new GeoReportHeaderConfig();
        config.setSampleId(sampleId);
        config.setProjectId(context.projectId);
        config.setBusinessType(businessType);

        ReportHeaderInfo headerInfo = StringUtils.isNotEmpty(context.projectId)
                ? batchMapper.selectReportHeaderInfo(context.projectId)
                : null;
        config.setEntrustingOrganization(headerInfo != null ? nullToEmpty(headerInfo.getOwnerCompany()) : "");
        String projectName = headerInfo != null ? headerInfo.getProjectName() : null;
        if (StringUtils.isEmpty(projectName) && context.entrust != null) {
            projectName = context.entrust.getProjectName();
        }
        config.setProjectName(nullToEmpty(projectName));

        config.setTestNumber(context.batch != null ? nullToEmpty(context.batch.getTestNumber()) : "");
        Date sampleDeliveryDate = context.batch != null ? context.batch.getSampleDeliveryDate() : null;
        config.setSubmitDate(nullToEmpty(formatRecordDate(
                sampleDeliveryDate != null ? sampleDeliveryDate : context.updateTime)));
        config.setTestDate(nullToEmpty(formatRecordDate(context.updateTime)));
        config.setSampleNumber(nullToEmpty(firstNonBlank(
                context.samping.getBatchSampleNumber(),
                context.sampleNo,
                context.samping.getSampingCode()
        )));
        config.setBoreholeCode(nullToEmpty(context.samping.getZkCode()));
        config.setSampleDepth(nullToEmpty(formatDepth(context.samping.getSampingDepth())));
        config.setSampleSource(WATER_CORROSION_BUSINESS_TYPE.equals(businessType) ? "混合水" : "");
        if (WATER_CORROSION_BUSINESS_TYPE.equals(businessType)) {
            config.setExecutionStandard(WATER_STANDARD_NB_T_35052_2015);
        } else if (SOIL_SOLUBLE_SALT_BUSINESS_TYPE.equals(businessType)) {
            config.setExecutionStandard(SOIL_STANDARD_GB_T_50123_2019);
        }
        return config;
    }

    private SampleHeaderContext loadSampleHeaderContext(String sampleId, String businessType) {
        ZkEntrustSamping samping = sampingMapper.selectZkEntrustSampingById(sampleId);
        if (samping == null) {
            samping = sampingMapper.selectSamplingById(sampleId);
        }
        if (samping == null) {
            samping = sampingMapper.selectTemporarySamplingById(sampleId);
        }
        if (samping == null) {
            throw new IllegalArgumentException("样品不存在: " + sampleId);
        }

        String projectId = null;
        String entrustId = samping.getEntrustId();
        String batchId = samping.getBatchId();
        String sampleNo = null;
        Date updateTime = null;

        if (WATER_CORROSION_BUSINESS_TYPE.equals(businessType)) {
            GeoWaterCorrosionProcess data = waterCorrosionMapper.selectBySampleId(sampleId);
            if (data == null) {
                throw new IllegalArgumentException("没有找到水腐蚀性试验数据: " + sampleId);
            }
            projectId = data.getProjectId();
            entrustId = firstNonBlank(entrustId, data.getEntrustId());
            batchId = firstNonBlank(batchId, data.getBatchId());
            sampleNo = data.getSampleNo();
            updateTime = data.getUpdateTime();
        } else if (SOIL_SOLUBLE_SALT_BUSINESS_TYPE.equals(businessType)) {
            GeoSoilSolubleSaltProcess data = solubleSaltMapper.selectBySampleId(sampleId);
            if (data == null) {
                throw new IllegalArgumentException("没有找到土中易溶盐试验数据: " + sampleId);
            }
            projectId = data.getProjectId();
            entrustId = firstNonBlank(entrustId, data.getEntrustId());
            batchId = firstNonBlank(batchId, data.getBatchId());
            sampleNo = data.getSampleNo();
            updateTime = data.getUpdateTime();
        }

        UkTestEntrust entrust = StringUtils.isNotEmpty(entrustId) ? entrustMapper.selectUkTestEntrustById(entrustId) : null;
        UkEntrustBatchVo batch = resolveSampleBatch(samping, batchId, sampleId);
        if (entrust == null && batch != null && batch.getEntrustId() != null) {
            entrust = entrustMapper.selectUkTestEntrustById(batch.getEntrustId());
        }
        if (StringUtils.isEmpty(projectId) && entrust != null) {
            projectId = entrust.getProjectId();
        }
        return new SampleHeaderContext(samping, entrust, batch, projectId, sampleNo, updateTime);
    }

    private UkEntrustBatchVo resolveSampleBatch(ZkEntrustSamping samping, String batchId, String sampleId) {
        String samplingIdForBatch = firstNonBlank(samping.getSampingId(), sampleId);
        List<UkEntrustBatchVo> batches = batchMapper.selectListBySamplingId(samplingIdForBatch);
        if (batches != null && !batches.isEmpty()) {
            return batches.get(0);
        }
        if (StringUtils.isNotEmpty(batchId)) {
            return batchMapper.selectUkEntrustBatchById(batchId);
        }
        return null;
    }

    private String normalizeBusinessType(String businessType) {
        return StringUtils.isEmpty(businessType) ? GEO_BUSINESS_TYPE : businessType;
    }

    private String resolveOrderType(String businessType) {
        if (GEO_BUSINESS_TYPE.equals(businessType)) {
            return "土样";
        }
        if (ROCK_UNIAXIAL_BUSINESS_TYPE.equals(businessType) || ROCK_POINT_LOAD_BUSINESS_TYPE.equals(businessType)) {
            return "岩样";
        }
        return "";
    }

    private String resolveDatePattern(String businessType) {
        if (ROCK_UNIAXIAL_BUSINESS_TYPE.equals(businessType) || ROCK_POINT_LOAD_BUSINESS_TYPE.equals(businessType)) {
            return "yyyy.MM";
        }
        return "yyyy/MM";
    }

    private void normalizeBlankFields(GeoReportHeaderConfig config) {
        config.setProjectId(nullToEmpty(config.getProjectId()));
        config.setSampleId(nullToEmpty(config.getSampleId()));
        config.setEntrustingOrganization(nullToEmpty(config.getEntrustingOrganization()));
        config.setProjectName(nullToEmpty(config.getProjectName()));
        config.setTestNumber(nullToEmpty(config.getTestNumber()));
        config.setReportDate(nullToEmpty(config.getReportDate()));
        config.setSubmitDate(nullToEmpty(config.getSubmitDate()));
        config.setTestDate(nullToEmpty(config.getTestDate()));
        config.setSampleNumber(nullToEmpty(config.getSampleNumber()));
        config.setBoreholeCode(nullToEmpty(config.getBoreholeCode()));
        config.setSampleSource(nullToEmpty(config.getSampleSource()));
        config.setSampleDepth(nullToEmpty(config.getSampleDepth()));
        if (WATER_CORROSION_BUSINESS_TYPE.equals(config.getBusinessType())) {
            config.setExecutionStandard(normalizeWaterExecutionStandard(config.getExecutionStandard()));
        } else if (SOIL_SOLUBLE_SALT_BUSINESS_TYPE.equals(config.getBusinessType())) {
            config.setExecutionStandard(normalizeSoilExecutionStandard(config.getExecutionStandard()));
        } else if (ROCK_POINT_LOAD_BUSINESS_TYPE.equals(config.getBusinessType())) {
            config.setExecutionStandard(normalizeRockPointLoadExecutionStandard(config.getExecutionStandard()));
            if (config.getInstrumentChecked() == null) {
                config.setInstrumentChecked(Boolean.TRUE);
            }
        } else {
            config.setExecutionStandard(nullToEmpty(config.getExecutionStandard()));
        }
    }

    private String normalizeWaterExecutionStandard(String executionStandard) {
        return WATER_STANDARD_TB_10104_2003.equals(executionStandard)
                ? WATER_STANDARD_TB_10104_2003
                : WATER_STANDARD_NB_T_35052_2015;
    }

    private String normalizeSoilExecutionStandard(String executionStandard) {
        if (SOIL_STANDARD_JTG_3430_2020.equals(executionStandard)) {
            return SOIL_STANDARD_JTG_3430_2020;
        }
        if (SOIL_STANDARD_TB_10102_2010.equals(executionStandard)) {
            return SOIL_STANDARD_TB_10102_2010;
        }
        return SOIL_STANDARD_GB_T_50123_2019;
    }

    private String normalizeRockPointLoadExecutionStandard(String executionStandard) {
        if (ROCK_POINT_LOAD_STANDARD_JTG_E41_2005.equals(executionStandard)) {
            return ROCK_POINT_LOAD_STANDARD_JTG_E41_2005;
        }
        if (ROCK_POINT_LOAD_STANDARD_TB_10115_2014.equals(executionStandard)) {
            return ROCK_POINT_LOAD_STANDARD_TB_10115_2014;
        }
        if (ROCK_POINT_LOAD_STANDARD_SL_T_264_2020.equals(executionStandard)) {
            return ROCK_POINT_LOAD_STANDARD_SL_T_264_2020;
        }
        if (ROCK_POINT_LOAD_STANDARD_OTHER.equals(executionStandard)) {
            return ROCK_POINT_LOAD_STANDARD_OTHER;
        }
        return ROCK_POINT_LOAD_STANDARD_GB_T_50266_2013;
    }

    private String defaultExecutionStandard(String businessType) {
        if (WATER_CORROSION_BUSINESS_TYPE.equals(businessType)) {
            return WATER_STANDARD_NB_T_35052_2015;
        }
        if (SOIL_SOLUBLE_SALT_BUSINESS_TYPE.equals(businessType)) {
            return SOIL_STANDARD_GB_T_50123_2019;
        }
        if (ROCK_POINT_LOAD_BUSINESS_TYPE.equals(businessType)) {
            return ROCK_POINT_LOAD_STANDARD_GB_T_50266_2013;
        }
        return "";
    }

    private String formatRecordDate(Date updateTime) {
        return updateTime != null ? new SimpleDateFormat("yyyy.MM.dd").format(updateTime) : null;
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (StringUtils.isNotEmpty(value) && StringUtils.isNotEmpty(value.trim())) {
                return value.trim();
            }
        }
        return null;
    }

    private String formatDepth(String depth) {
        if (StringUtils.isEmpty(depth) || StringUtils.isEmpty(depth.trim())) {
            return null;
        }
        String trimmed = depth.trim();
        String withoutUnit = (trimmed.endsWith("m") || trimmed.endsWith("M"))
                ? trimmed.substring(0, trimmed.length() - 1).trim()
                : trimmed;
        String[] parts = withoutUnit.split("-");
        DecimalFormat df = new DecimalFormat("0.00");
        try {
            if (parts.length == 2) {
                return df.format(new BigDecimal(parts[0].trim())) + "-" + df.format(new BigDecimal(parts[1].trim())) + "m";
            }
            if (parts.length == 1) {
                return df.format(new BigDecimal(parts[0].trim())) + "m";
            }
        } catch (NumberFormatException ignored) {
            return trimmed.endsWith("m") || trimmed.endsWith("M") ? trimmed : trimmed + "m";
        }
        return trimmed.endsWith("m") || trimmed.endsWith("M") ? trimmed : trimmed + "m";
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static class SampleHeaderContext {
        final ZkEntrustSamping samping;
        final UkTestEntrust entrust;
        final UkEntrustBatchVo batch;
        final String projectId;
        final String sampleNo;
        final Date updateTime;

        SampleHeaderContext(ZkEntrustSamping samping, UkTestEntrust entrust, UkEntrustBatchVo batch,
                            String projectId, String sampleNo, Date updateTime) {
            this.samping = samping;
            this.entrust = entrust;
            this.batch = batch;
            this.projectId = projectId;
            this.sampleNo = sampleNo;
            this.updateTime = updateTime;
        }
    }
}
