package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import com.utum.soiltest.domain.UkTestEntrust;
import com.utum.soiltest.domain.vo.UkEntrustBatchVo;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.ReportDataPreview;
import com.utum.soiltest.domain.vo.ReportPersonnelInfo;
import com.utum.soiltest.mapper.GeoWaterCorrosionProcessMapper;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.mapper.UkTestEntrustMapper;
import com.utum.soiltest.mapper.ZkEntrustSampingMapper;
import com.utum.soiltest.util.NaturalOrderComparator;
import com.utum.soiltest.util.PersonnelSignHelper;
import com.utum.soiltest.util.ReportPreviewCellReader;
import com.utum.soiltest.util.StampImageHelper;
import com.utum.soiltest.util.WaterCorrosionAlkalinityCalculator;
import com.utum.soiltest.util.WaterSoilDilutionFactorHelper;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 水工水腐蚀性分析成果表生成器
 * 
 * 模板结构（通过Python脚本分析确认）：
 * - [5,0]=委托单位, [5,9]=送样日期
 * - [6,0]=工程名称, [6,9]=试验日期
 * - [7,0]=试验编号, [7,9]=水样来源
 * - [8,0]=试样编号, [8,3]=钻孔编号, [8,9]=水样深度
 * - 阳离子：行13-17
 * - 阴离子：行18-23
 * - 一般分析：列9-10
 * 
 * @author gemini
 * @date 2026-02-05
 */
@Component
public class GeoWaterCorrosionResultReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(GeoWaterCorrosionResultReportGenerator.class);

    private static final String TEMPLATE_PATH = "template/水工-水腐蚀性分析报告.xls";
    /** 模板第一页完整打印块行数。每个取样复制一整页，PDF打印时按该行数分页。 */
    private static final int PAGE_ROW_COUNT = 32;
    /** 水腐蚀性模板有效打印范围固定为A-K，避免把右侧仅有样式的空白列算入打印区域。 */
    private static final int PRINT_LAST_COL = 10;
    /** 模板底部页码在第32行D列，生成PDF时改用Excel页脚动态页码，该模板尾行仅作为复制分页占位。 */
    private static final int PAGE_NUMBER_ROW_OFFSET = PAGE_ROW_COUNT - 1;
    private static final int PAGE_NUMBER_COL = 3;
    /** 每页实际打印到第31行；第32行隐藏，避免LibreOffice把清空后的页码行打印成空白页。 */
    private static final int PRINT_LAST_ROW_OFFSET = PAGE_ROW_COUNT - 2;
    /** 左右边距保持一致后再水平居中，避免LibreOffice按模板原始非对称边距打印偏移。 */
    private static final double PRINT_HORIZONTAL_MARGIN_INCH = 0.45D;
    private static final double PRINT_FOOTER_MARGIN_INCH = 0.30D;
    private static final String PRINT_FOOTER_CENTER = "第&P页  共&N页";

    // ===== 表头位置常量 =====
    private static final int ROW_ENTRUST_UNIT = 5; // 委托单位
    private static final int ROW_PROJECT_NAME = 6; // 工程名称
    private static final int ROW_TEST_NO = 7; // 试验编号
    private static final int ROW_SAMPLE_INFO = 8; // 试样编号、钻孔编号、水样深度

    // ===== 离子分析行位置常量 (Excel行号，0-indexed) =====
    // 用户确认：C15=Ca2+，C16=Mg2+，C17=NH4+
    private static final int ROW_K_NA = 13; // K++Na+ - Excel行14
    private static final int ROW_CA = 14; // Ca2+ - Excel行15
    private static final int ROW_MG = 15; // Mg2+ - Excel行16
    private static final int ROW_NH4 = 16; // NH4+ - Excel行17
    private static final int ROW_CATION_TOTAL = 17; // 阳离子小计 - Excel行18
    private static final int ROW_CL = 18; // Cl- - Excel行19
    private static final int ROW_SO4 = 19; // SO42- - Excel行20
    private static final int ROW_HCO3 = 20; // HCO3- - Excel行21
    private static final int ROW_CO3 = 21; // CO32- - Excel行22
    private static final int ROW_OH = 22; // OH- - Excel行23
    private static final int ROW_ANION_TOTAL = 23; // 阴离子小计 - Excel行24

    // ===== 离子分析列位置常量 =====
    private static final int COL_ION_MG_L = 2; // ρ(BZ±) mg/L - 对应_equiv字段
    private static final int COL_ION_MMOL_L = 3; // c(mmol/L) - 对应_molar字段

    // ===== 一般分析位置常量 =====
    private static final int COL_GENERAL_VALUE = 10;

    /**
     * 签名偏移量 - 水平(X)和垂直(Y)百分比
     */
    private static class SignOffset {
        final int x; // 水平偏移百分比
        final int y; // 垂直偏移百分比

        SignOffset(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * 签名布局配置 - 存储各角色的位置和签名偏移量
     */
    private static class SignatureLayoutConfig {
        final int firstLeaderRow, firstLeaderCol;
        final int secondLeaderRow, secondLeaderCol;
        final int testerRow, testerCol;
        final int checkerRow, checkerCol;
        final int auditorRow, auditorCol;
        final int authorizeRow, authorizeCol;
        final int approverRow, approverCol;
        final int signHeight;
        final SignOffset firstLeaderSign;
        final SignOffset secondLeaderSign;
        final SignOffset testerSign;
        final SignOffset checkerSign;
        final SignOffset auditorSign;
        final SignOffset authorizeSign;
        final SignOffset approverSign;

        SignatureLayoutConfig(
                int firstLeaderRow, int firstLeaderCol, int secondLeaderRow, int secondLeaderCol,
                int testerRow, int testerCol, int checkerRow, int checkerCol,
                int auditorRow, int auditorCol, int authorizeRow, int authorizeCol,
                int approverRow, int approverCol,
                int signHeight,
                SignOffset firstLeaderSign, SignOffset secondLeaderSign,
                SignOffset testerSign, SignOffset checkerSign,
                SignOffset auditorSign, SignOffset authorizeSign, SignOffset approverSign) {
            this.firstLeaderRow = firstLeaderRow;
            this.firstLeaderCol = firstLeaderCol;
            this.secondLeaderRow = secondLeaderRow;
            this.secondLeaderCol = secondLeaderCol;
            this.testerRow = testerRow;
            this.testerCol = testerCol;
            this.checkerRow = checkerRow;
            this.checkerCol = checkerCol;
            this.auditorRow = auditorRow;
            this.auditorCol = auditorCol;
            this.authorizeRow = authorizeRow;
            this.authorizeCol = authorizeCol;
            this.approverRow = approverRow;
            this.approverCol = approverCol;
            this.signHeight = signHeight;
            this.firstLeaderSign = firstLeaderSign;
            this.secondLeaderSign = secondLeaderSign;
            this.testerSign = testerSign;
            this.checkerSign = checkerSign;
            this.auditorSign = auditorSign;
            this.authorizeSign = authorizeSign;
            this.approverSign = approverSign;
        }
    }

    /** 签名布局配置: A29第一负责人, C29第二负责人, D29试验, J29校对, A30审核, D30审定, J30批准 */
    private static final SignatureLayoutConfig SIGNATURE_CONFIG = new SignatureLayoutConfig(
            28, 0, // firstLeader: A29
            28, 2, // secondLeader: C29
            28, 3, // tester: D29
            28, 9, // checker: J29
            29, 0, // auditor: A30
            29, 3, // authorize: D30
            29, 9, // approver: J30
            30, // signHeight
            new SignOffset(135, -10), // firstLeader 签名偏移
            new SignOffset(75, -10), // secondLeader 签名偏移
            new SignOffset(450, -10), // tester 签名偏移
            new SignOffset(105, -5), // checker 签名偏移
            new SignOffset(140, -10), // auditor 签名偏移
            new SignOffset(450, -10), // authorize 签名偏移
            new SignOffset(110, -10) // approver 签名偏移
    );

    @Autowired
    private GeoWaterCorrosionProcessMapper waterCorrosionMapper;

    @Autowired
    private ZkEntrustSampingMapper sampingMapper;

    @Autowired
    private UkTestEntrustMapper entrustMapper;

    @Autowired
    private UkEntrustBatchMapper batchMapper;

    @Autowired
    private GeoReportHeaderConfigServiceImpl headerConfigService;

    public String generateReport(String sampleId) {
        return generateReport(sampleId, null);
    }

    public String generateReport(String sampleId, GeoResultApproval approval) {
        try {
            ReportSampleContext context = loadSampleContext(sampleId);
            log.info("生成水腐蚀性分析成果表，样品ID: {}, 编号: {}, 批次: {}",
                    sampleId, context.samping.getSampingCode(),
                    context.batch != null ? context.batch.getTestNumber() : "无");
            String projectId = resolveProjectId(context, null, approval);
            return generateReportInternal(Collections.singletonList(context), projectId, approval,
                    generateFileName(context.samping), "水腐蚀性分析成果表");
        } catch (Exception e) {
            log.error("生成水腐蚀性分析成果表失败", e);
            throw new RuntimeException("生成水腐蚀性分析成果表失败: " + e.getMessage(), e);
        }
    }

    /** 获取与成果Excel共用模板和公式计算链路的结构化预览数据。 */
    public ReportDataPreview generatePreviewData(String sampleId) {
        try {
            ReportSampleContext context = loadSampleContext(sampleId);
            String projectId = resolveProjectId(context, null, null);
            try (HSSFWorkbook workbook = buildReportWorkbook(
                    Collections.singletonList(context), projectId, null)) {
                return extractPreviewData(workbook);
            }
        } catch (Exception e) {
            log.error("生成水腐蚀性分析成果数据预览失败，样品ID: {}", sampleId, e);
            throw new RuntimeException("生成成果数据预览失败: " + e.getMessage(), e);
        }
    }

    /**
     * 按项目生成一个Excel成果文件：每个取样占一页，按钻孔编号、取样编号自然排序。
     */
    public String generateProjectReport(String projectId, GeoResultApproval approval) {
        try {
            List<ReportSampleContext> contexts = loadProjectSampleContexts(projectId);
            if (contexts.isEmpty()) {
                log.warn("项目{}没有可生成的水腐蚀性试验数据", projectId);
                return "";
            }
            return generateReportInternal(contexts, projectId, approval,
                    generateProjectFileName(projectId), "项目水腐蚀性分析成果表");
        } catch (Exception e) {
            log.error("生成项目水腐蚀性分析成果表失败", e);
            throw new RuntimeException("生成项目水腐蚀性分析成果表失败: " + e.getMessage(), e);
        }
    }

    private String generateReportInternal(List<ReportSampleContext> contexts, String projectId,
            GeoResultApproval approval, String fileName, String reportLabel)
            throws IOException {
        if (contexts == null || contexts.isEmpty()) {
            return "";
        }

        try (HSSFWorkbook workbook = buildReportWorkbook(contexts, projectId, approval)) {
            return saveWorkbook(workbook, fileName, reportLabel);
        }
    }

    private HSSFWorkbook buildReportWorkbook(List<ReportSampleContext> contexts, String projectId,
            GeoResultApproval approval) throws IOException {
        if (contexts == null || contexts.isEmpty()) {
            throw new IllegalArgumentException("成果表取样数据不能为空");
        }

        HSSFWorkbook workbook;
        ClassPathResource resource = new ClassPathResource(TEMPLATE_PATH);
        try (InputStream templateStream = resource.getInputStream()) {
            workbook = new HSSFWorkbook(templateStream);
        }

        try {
            Sheet sheet = workbook.getSheetAt(0);
            int pageCount = contexts.size();
            for (int pageIndex = 1; pageIndex < pageCount; pageIndex++) {
                copyRows(sheet, 0, PAGE_ROW_COUNT - 1, pageIndex * PAGE_ROW_COUNT);
            }
            for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
                int baseRow = pageIndex * PAGE_ROW_COUNT;
                ReportSampleContext context = contexts.get(pageIndex);
                String currentProjectId = resolveProjectId(context, projectId, approval);
                WaterSoilDilutionFactorHelper.normalize(context.data);
                WaterCorrosionAlkalinityCalculator.fillCalculatedFields(context.data);
                fillHeaderInfo(sheet, context.samping, context.data, context.entrust, context.batch,
                        currentProjectId, baseRow);
                fillIonAnalysisData(sheet, context.data, baseRow);
                fillGeneralAnalysisData(sheet, context.data, baseRow);
                if (pageIndex < pageCount - 1) {
                    sheet.setRowBreak(baseRow + PAGE_ROW_COUNT - 1);
                }
            }

            ReportSampleContext firstContext = contexts.get(0);
            ReportPersonnelInfo personnelInfo = getPersonnelInfo(firstContext.sampleId, firstContext.entrust, approval);
            if (personnelInfo != null) {
                for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
                    fillPersonnelInfo(workbook, sheet, personnelInfo, pageIndex * PAGE_ROW_COUNT);
                }
            }
            configurePrintSettings(workbook, pageCount);
            recalculateFormulas(workbook);
            normalizeHardnessDisplay(sheet, pageCount);
            return workbook;
        } catch (RuntimeException e) {
            workbook.close();
            throw e;
        }
    }

    private ReportDataPreview extractPreviewData(HSSFWorkbook workbook) {
        Sheet sheet = workbook.getSheetAt(0);
        ReportPreviewCellReader cells = new ReportPreviewCellReader(workbook);
        ReportDataPreview preview = new ReportDataPreview();
        preview.setBusinessType("water");
        preview.setTitle("水腐蚀性分析成果预览");
        preview.setHeaderFields(Arrays.asList(
                field("委托单位", cells.text(sheet, 5, 1)),
                field("送样日期", cells.valueAfterLabel(sheet, 5, 9, "送样日期:")),
                field("工程名称", cells.text(sheet, 6, 1)),
                field("试验日期", cells.valueAfterLabel(sheet, 6, 9, "试验日期:")),
                field("试验编号", cells.text(sheet, 7, 1)),
                field("水样来源", cells.valueAfterLabel(sheet, 7, 9, "水样来源:")),
                field("试样编号", cells.text(sheet, 8, 1)),
                field("钻孔编号", cells.valueAfterLabel(sheet, 8, 3, "钻孔编号:")),
                field("水样深度", cells.valueAfterLabel(sheet, 8, 9, "水样深度:"))
        ));

        List<ReportDataPreview.Row> ionRows = Arrays.asList(
                resultRow("阳离子", "K⁺+Na⁺", sheet, cells, ROW_K_NA, false),
                resultRow("阳离子", "Ca²⁺", sheet, cells, ROW_CA, false),
                resultRow("阳离子", "Mg²⁺", sheet, cells, ROW_MG, false),
                resultRow("阳离子", "NH₄⁺", sheet, cells, ROW_NH4, false),
                resultRow("阳离子", "小计", sheet, cells, ROW_CATION_TOTAL, true),
                resultRow("阴离子", "Cl⁻", sheet, cells, ROW_CL, false),
                resultRow("阴离子", "SO₄²⁻", sheet, cells, ROW_SO4, false),
                resultRow("阴离子", "HCO₃⁻", sheet, cells, ROW_HCO3, false),
                resultRow("阴离子", "CO₃²⁻", sheet, cells, ROW_CO3, false),
                resultRow("阴离子", "OH⁻", sheet, cells, ROW_OH, false),
                resultRow("阴离子", "小计", sheet, cells, ROW_ANION_TOTAL, true)
        );

        List<ReportDataPreview.Row> generalRows = Arrays.asList(
                generalRow("总硬度", cells.text(sheet, 13, COL_GENERAL_VALUE), "mg/L"),
                generalRow("暂时硬度", cells.text(sheet, 14, COL_GENERAL_VALUE), "mg/L"),
                generalRow("永久硬度", cells.text(sheet, 15, COL_GENERAL_VALUE), "mg/L"),
                generalRow("负硬度", cells.text(sheet, 16, COL_GENERAL_VALUE), "mg/L"),
                generalRow("游离CO₂", cells.text(sheet, 19, COL_GENERAL_VALUE), "mg/L"),
                generalRow("侵蚀性CO₂", cells.text(sheet, 20, COL_GENERAL_VALUE), "mg/L"),
                generalRow("pH值", cells.text(sheet, 22, COL_GENERAL_VALUE), ""),
                generalRow("总矿化度", cells.text(sheet, 23, COL_GENERAL_VALUE), "mg/L")
        );

        preview.setSections(Arrays.asList(
                new ReportDataPreview.Section("离子分析",
                        Arrays.asList("类别", "分析项目", "含量(mg/L)", "摩尔含量(mmol/L)", "比例(%)"), ionRows),
                new ReportDataPreview.Section("一般分析",
                        Arrays.asList("分析项目", "结果", "单位"), generalRows)
        ));
        return preview;
    }

    private ReportDataPreview.Field field(String label, String value) {
        return new ReportDataPreview.Field(label, value);
    }

    private ReportDataPreview.Row resultRow(String group, String label, Sheet sheet,
            ReportPreviewCellReader cells, int rowIndex, boolean total) {
        return new ReportDataPreview.Row(group, label, Arrays.asList(
                cells.text(sheet, rowIndex, COL_ION_MG_L),
                cells.text(sheet, rowIndex, COL_ION_MMOL_L),
                cells.text(sheet, rowIndex, 6)), total);
    }

    private ReportDataPreview.Row generalRow(String label, String value, String unit) {
        return new ReportDataPreview.Row("", label, Arrays.asList(value, unit), false);
    }

    private List<ReportSampleContext> loadProjectSampleContexts(String projectId) {
        List<Map<String, Object>> samples = waterCorrosionMapper.selectSampleListByProjectId(projectId);
        if (samples == null || samples.isEmpty()) {
            return Collections.emptyList();
        }
        sortSamples(samples);

        List<ReportSampleContext> contexts = new ArrayList<>();
        for (Map<String, Object> sample : samples) {
            String sampleId = asString(sample.get("sample_id"));
            if (sampleId == null) {
                continue;
            }
            try {
                contexts.add(loadSampleContext(sampleId));
            } catch (Exception e) {
                log.error("水腐蚀性取样{}加载失败，跳过", sampleId, e);
            }
        }
        return contexts;
    }

    private String resolveProjectId(ReportSampleContext context, String projectId, GeoResultApproval approval) {
        return firstNonBlank(context.data.getProjectId(),
                context.entrust != null ? context.entrust.getProjectId() : null,
                projectId,
                approval != null ? approval.getProjectId() : null);
    }

    private void recalculateFormulas(HSSFWorkbook workbook) {
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        evaluator.clearAllCachedResultValues();
        evaluator.evaluateAll();
        workbook.setForceFormulaRecalculation(true);
    }

    private String saveWorkbook(HSSFWorkbook workbook, String fileName, String reportLabel) throws IOException {
        String subPath = "/soiltest/result/" + fileName;
        String fullPath = UtumConfig.getProfile() + subPath;

        File dir = new File(UtumConfig.getProfile() + "/soiltest/result");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(fullPath)) {
            workbook.write(fos);
        }

        log.info("{}生成成功: {}", reportLabel, fullPath);
        return "/profile" + subPath;
    }

    /**
     * 填充表头信息
     * 根据模板位置：
     * - [5,1]=委托单位值, [5,10]=送样日期值
     * - [6,1]=工程名称值, [6,10]=试验日期值
     * - [7,1]=试验编号值, [7,10]=水样来源值
     * - [8,1]=试样编号值, [8,4]=钻孔编号值, [8,10]=水样深度值
     * 
     * 委托单位/工程名称来自项目表；送样日期和试验日期统一使用过程数据记录更新时间。
     */
    private void fillHeaderInfo(Sheet sheet, ZkEntrustSamping samping, GeoWaterCorrosionProcess data,
            UkTestEntrust entrust, UkEntrustBatchVo batch, String projectId) {
        fillHeaderInfo(sheet, samping, data, entrust, batch, projectId, 0);
    }

    private void fillHeaderInfo(Sheet sheet, ZkEntrustSamping samping, GeoWaterCorrosionProcess data,
            UkTestEntrust entrust, UkEntrustBatchVo batch, String projectId, int baseRow) {
        GeoReportHeaderConfig headerConfig = headerConfigService.selectEffectiveSampleConfig(
                firstNonBlank(data.getSampleId(), samping.getId(), samping.getSampingId()),
                GeoReportHeaderConfigServiceImpl.WATER_CORROSION_BUSINESS_TYPE);
        String entrustingOrg = headerConfig.getEntrustingOrganization();
        String projectName = headerConfig.getProjectName();
        String testNumber = headerConfig.getTestNumber();
        String submitDate = headerConfig.getSubmitDate();
        String testDate = headerConfig.getTestDate();
        String sampleSource = headerConfig.getSampleSource();
        String sampleNumber = headerConfig.getSampleNumber();
        String zkCode = headerConfig.getBoreholeCode();
        String depth = headerConfig.getSampleDepth();

        // 委托单位 (行5, 标签后面)
        if (entrustingOrg != null && !entrustingOrg.isEmpty()) {
            setCellValue(sheet, baseRow + ROW_ENTRUST_UNIT, 1, entrustingOrg);
        }

        // 送样日期 (J6 = 行5, 列9)
        if (submitDate != null) {
            appendCellValue(sheet, baseRow + ROW_ENTRUST_UNIT, 9, submitDate);
        }

        // 工程名称 (行6, 标签后面)
        if (projectName != null && !projectName.isEmpty()) {
            setCellValue(sheet, baseRow + ROW_PROJECT_NAME, 1, projectName);
        }

        // 试验日期 (J7 = 行6, 列9)
        if (testDate != null) {
            appendCellValue(sheet, baseRow + ROW_PROJECT_NAME, 9, testDate);
        }

        // 试验编号 (行7, 列1后面)
        if (testNumber != null && !testNumber.isEmpty()) {
            setCellValue(sheet, baseRow + ROW_TEST_NO, 1, testNumber);
        }

        // 水样来源 (J8 = 行7, 列9)
        appendCellValue(sheet, baseRow + ROW_TEST_NO, 9, sampleSource);

        // 试样编号 (行8, 列1后面)
        setCellValue(sheet, baseRow + ROW_SAMPLE_INFO, 1, sampleNumber);

        // 钻孔编号 (D9 = 行8, 列3) - 追加到现有内容后面
        log.info("钻孔编号填充: zkCode={}, sampingCode={}, sampingId={}", zkCode, samping.getSampingCode(),
                samping.getSampingId());
        if (zkCode != null && !zkCode.isEmpty()) {
            appendCellValue(sheet, baseRow + ROW_SAMPLE_INFO, 3, zkCode);
        }

        // 水样深度 (J9 = 行8, 列9)
        if (depth != null) {
            appendCellValue(sheet, baseRow + ROW_SAMPLE_INFO, 9, depth);
        }
    }

    /**
     * 填充离子分析数据
     * equiv字段 → 列2 (ρ mg/L)
     * molar字段 → 列3 (c mmol/L)
     */
    private void fillIonAnalysisData(Sheet sheet, GeoWaterCorrosionProcess data) {
        fillIonAnalysisData(sheet, data, 0);
    }

    private void fillIonAnalysisData(Sheet sheet, GeoWaterCorrosionProcess data, int baseRow) {
        // 打印所有离子数据用于调试 - 使用计算字段
        log.info("===== 离子数据填充调试 (使用Calculate字段) =====");
        log.info("K++Na+ (totalAlkali): equiv={}, molar={}", data.getTotalAlkaliEquivCalculate(),
                data.getTotalAlkaliMolarCalculate());
        log.info("Ca2+: equiv={}, molar={}", data.getCaEquivCalculate(), data.getCaMolarCalculate());
        log.info("Mg2+: equiv={}, molar={}", data.getMgEquivCalculate(), data.getMgMolarCalculate());
        log.info("NH4+: equiv={}, molar={}", data.getNh4EquivCalculate(), data.getNh4MolarCalculate());
        log.info("Cl-: equiv={}, molar={}", data.getClEquivCalculate(), data.getClMolarCalculate());
        log.info("SO42-: equiv={}, molar={}", data.getSo4EquivCalculate(), data.getSo4MolarCalculate());
        log.info("HCO3- (甲基橙): equiv={}, molar={}", data.getHco3MethylEquivCalculate(),
                data.getHco3MethylMolarCalculate());
        log.info("CO32-: equiv={}, molar={}", data.getCo3EquivCalculate(), data.getCo3MolarCalculate());
        log.info("OH-: equiv={}, molar={}", data.getOhEquivCalculate(), data.getOhMolarCalculate());
        log.info("游离CO2: molar={}", data.getCo2FreeMolarCalculate());
        log.info("侵蚀性CO2: molar={}", data.getCo2CorrMolarCalculate());
        log.info("pH值: {}", data.getPhValue());
        log.info("===========================");

        // ===== 阳离子 ===== 使用Calculate字段（BigDecimal类型，无需parseEquiv）
        // K++Na+ (行13) - 使用总碱数据
        fillIonRow(sheet, baseRow + ROW_K_NA, data.getTotalAlkaliEquivCalculate(), data.getTotalAlkaliMolarCalculate());

        // Ca2+ (行14)
        fillIonRow(sheet, baseRow + ROW_CA, data.getCaEquivCalculate(), data.getCaMolarCalculate());

        // Mg2+ (行15)
        fillIonRow(sheet, baseRow + ROW_MG, data.getMgEquivCalculate(), data.getMgMolarCalculate());

        // NH4+ (行16) - ρ(BZ±)直接取含量mg/L, (mmol/L)取摩尔含量
        fillIonRow(sheet, baseRow + ROW_NH4, nh4FinalContent(data), data.getNh4MolarCalculate());

        // 阳离子小计 (行17) - 只填充molar小计
        BigDecimal cationMolarTotal = sumValues(
                data.getTotalAlkaliMolarCalculate(), data.getCaMolarCalculate(), data.getMgMolarCalculate(),
                data.getNh4MolarCalculate());
        setCellDecimalValue(sheet, baseRow + ROW_CATION_TOTAL, COL_ION_MMOL_L, cationMolarTotal);

        // ===== 阴离子 =====
        // Cl- (行18)
        fillIonRow(sheet, baseRow + ROW_CL, data.getClEquivCalculate(), data.getClMolarCalculate());

        // SO42- (行19)
        fillIonRow(sheet, baseRow + ROW_SO4, data.getSo4EquivCalculate(), data.getSo4MolarCalculate());

        // HCO3- (行20) - 使用甲基橙数据
        fillIonRow(sheet, baseRow + ROW_HCO3, data.getHco3MethylEquivCalculate(), data.getHco3MethylMolarCalculate());

        // CO32- (行21)
        fillIonRow(sheet, baseRow + ROW_CO3, data.getCo3EquivCalculate(), data.getCo3MolarCalculate());

        // OH- (行22)
        fillIonRow(sheet, baseRow + ROW_OH, data.getOhEquivCalculate(), data.getOhMolarCalculate());

        // 阴离子小计 (行23) - 只填充molar小计
        BigDecimal anionMolarTotal = sumValues(
                data.getClMolarCalculate(), data.getSo4MolarCalculate(), data.getHco3MethylMolarCalculate(),
                data.getCo3MolarCalculate(), data.getOhMolarCalculate());
        setCellDecimalValue(sheet, baseRow + ROW_ANION_TOTAL, COL_ION_MMOL_L, anionMolarTotal);
    }

    /**
     * 填充一般分析数据
     */
    private void fillGeneralAnalysisData(Sheet sheet, GeoWaterCorrosionProcess data) {
        fillGeneralAnalysisData(sheet, data, 0);
    }

    private void fillGeneralAnalysisData(Sheet sheet, GeoWaterCorrosionProcess data, int baseRow) {
        // 游离CO2 (行19) - 使用含量Calculate字段
        setCellDecimalValue(sheet, baseRow + 19, COL_GENERAL_VALUE, data.getCo2FreeEquivCalculate());

        // 侵蚀性CO2 (行20) - 使用含量Calculate字段
        setCellDecimalValue(sheet, baseRow + 20, COL_GENERAL_VALUE, data.getCo2CorrEquivCalculate());

        // 总硬度 (TotalAlkali硬度) - K14 = 行13, 列10
        BigDecimal totalHardness = data.getTotalAlkaliHardnessCalculate();
        setCellDecimalValue(sheet, baseRow + 13, COL_GENERAL_VALUE, totalHardness);

        // 暂时硬度取值逻辑：
        // V1(HCO3-酚酞原始V平均)不为0时取N9联动硬度，否则取N10甲基橙硬度。
        BigDecimal temporaryHardness = WaterCorrosionAlkalinityCalculator.getTemporaryHardness(data);

        // 填充暂时硬度 - K15 = 行14, 列10
        setCellDecimalValue(sheet, baseRow + 14, COL_GENERAL_VALUE, temporaryHardness);

        // 永久硬度 = 总硬度 - 暂时硬度。结果为负时，永久硬度留空，负硬度 = 暂时硬度 - 总硬度。
        if (totalHardness != null && temporaryHardness != null) {
            BigDecimal permanentHardness = totalHardness.subtract(temporaryHardness);
            if (permanentHardness.compareTo(BigDecimal.ZERO) < 0) {
                BigDecimal negativeHardness = temporaryHardness.subtract(totalHardness);
                setCellDecimalValue(sheet, baseRow + 16, COL_GENERAL_VALUE, negativeHardness);
                // 负硬度有值时，永久硬度不显示；放在负硬度写入之后再清一次，兜底清除模板/复制页残留公式。
                clearCellValue(sheet, baseRow + 15, COL_GENERAL_VALUE);
            } else {
                setCellDecimalValue(sheet, baseRow + 15, COL_GENERAL_VALUE, permanentHardness);
                clearCellValue(sheet, baseRow + 16, COL_GENERAL_VALUE);
            }
        } else {
            clearCellValue(sheet, baseRow + 15, COL_GENERAL_VALUE);
            clearCellValue(sheet, baseRow + 16, COL_GENERAL_VALUE);
        }

        // pH值 (行22)
        setCellDecimalValue(sheet, baseRow + 22, COL_GENERAL_VALUE, data.getPhValue());
    }

    /**
     * 填充离子行数据
     * 
     * @param equivValue ρ(BZ±) mg/L → 列2
     * @param molarValue c(mmol/L) → 列3
     */
    private void fillIonRow(Sheet sheet, int rowIdx, BigDecimal equivValue, BigDecimal molarValue) {
        // 列2: ρ(BZ±) mg/L - equiv字段
        setCellDecimalValue(sheet, rowIdx, COL_ION_MG_L, equivValue);
        // 列3: c(mmol/L) - molar字段
        setCellDecimalValue(sheet, rowIdx, COL_ION_MMOL_L, molarValue);
    }

    /**
     * 解析并计算equiv字符串
     * 支持简单表达式如 "40.08/2", "96.06/2", "61.02" 等
     * 
     * @param equivStr equiv字符串（可能是数字或简单表达式）
     * @return 计算后的BigDecimal值
     */
    private BigDecimal parseEquiv(String equivStr) {
        if (equivStr == null || equivStr.isEmpty()) {
            return null;
        }

        try {
            String trimmed = equivStr.trim();

            // 检查是否包含除号
            if (trimmed.contains("/")) {
                String[] parts = trimmed.split("/");
                if (parts.length == 2) {
                    BigDecimal numerator = new BigDecimal(parts[0].trim());
                    BigDecimal denominator = new BigDecimal(parts[1].trim());
                    if (denominator.compareTo(BigDecimal.ZERO) != 0) {
                        return numerator.divide(denominator, 4, java.math.RoundingMode.HALF_UP);
                    }
                }
            }

            // 检查是否包含乘号
            if (trimmed.contains("*")) {
                String[] parts = trimmed.split("\\*");
                if (parts.length == 2) {
                    BigDecimal left = new BigDecimal(parts[0].trim());
                    BigDecimal right = new BigDecimal(parts[1].trim());
                    return left.multiply(right).setScale(4, java.math.RoundingMode.HALF_UP);
                }
            }

            // 尝试直接解析为数字
            return new BigDecimal(trimmed);

        } catch (NumberFormatException | ArithmeticException e) {
            log.warn("无法解析equiv表达式: {}, 错误: {}", equivStr, e.getMessage());
            return null;
        }
    }

    private BigDecimal sumValues(BigDecimal... values) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal val : values) {
            if (val != null) {
                sum = sum.add(val);
            }
        }
        return sum;
    }

    private void setCellValue(Sheet sheet, int rowIndex, int colIndex, String value) {
        if (value == null || value.isEmpty())
            return;
        Row row = sheet.getRow(rowIndex);
        if (row == null)
            row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex);
        if (cell == null)
            cell = row.createCell(colIndex);
        cell.setCellValue(value);
    }

    /**
     * 追加值到现有单元格内容后面（保留原有标签文本）
     */
    private void appendCellValue(Sheet sheet, int rowIndex, int colIndex, String value) {
        if (value == null || value.isEmpty())
            return;
        Row row = sheet.getRow(rowIndex);
        if (row == null)
            row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
            cell.setCellValue(value);
        } else {
            // 获取现有内容并追加新值
            String existingValue = cell.getStringCellValue();
            cell.setCellValue(existingValue + value);
        }
    }

    private void setCellDecimalValue(Sheet sheet, int rowIndex, int colIndex, BigDecimal value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null)
            row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex);
        if (cell == null)
            cell = row.createCell(colIndex);
        // 不要重建公式单元格。POI 对公式单元格 setCellValue(double) 只更新缓存结果，
        // 会保留原公式；如果先 removeCell/createCell，会导致成果 Excel 中模板公式丢失。
        cell.setCellValue(value != null ? value.doubleValue() : 0);
    }

    private BigDecimal nh4FinalContent(GeoWaterCorrosionProcess data) {
        if (data.getNh4EquivCalculate() != null) {
            return data.getNh4EquivCalculate();
        }
        if (data.getNh4Content() == null) {
            return null;
        }
        return data.getNh4Content().multiply(
                com.utum.soiltest.util.WaterSoilDilutionFactorHelper.value(data.getNh4DilutionFactor()));
    }

    private void clearCellValue(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null)
            row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex);
        if (cell == null)
            cell = row.createCell(colIndex);
        cell = recreateFormulaCellIfNeeded(row, cell, colIndex);
        cell.setBlank();
    }

    /**
     * 负硬度行有显示值时，永久硬度行不能再显示模板公式计算出的负数。
     * 放在公式重算后做最终兜底，避免多页复制或旧模板残留公式导致预览仍显示“(7.69)”。
     */
    private void normalizeHardnessDisplay(Sheet sheet, int pageCount) {
        for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
            int baseRow = pageIndex * PAGE_ROW_COUNT;
            if (hasVisibleCellValue(sheet, baseRow + 16, COL_GENERAL_VALUE)) {
                clearCellValue(sheet, baseRow + 15, COL_GENERAL_VALUE);
            }
        }
    }

    private boolean hasVisibleCellValue(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            return false;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            return false;
        }
        return hasVisibleCellValue(cell);
    }

    private boolean hasVisibleCellValue(Cell cell) {
        switch (cell.getCellType()) {
            case NUMERIC:
                return Math.abs(cell.getNumericCellValue()) > 0.0000000001D;
            case STRING:
                String stringValue = cell.getStringCellValue();
                return stringValue != null && !stringValue.trim().isEmpty();
            case BOOLEAN:
                return true;
            case FORMULA:
                return hasVisibleFormulaValue(cell);
            default:
                return false;
        }
    }

    private boolean hasVisibleFormulaValue(Cell cell) {
        switch (cell.getCachedFormulaResultType()) {
            case NUMERIC:
                return Math.abs(cell.getNumericCellValue()) > 0.0000000001D;
            case STRING:
                String stringValue = cell.getStringCellValue();
                return stringValue != null && !stringValue.trim().isEmpty();
            case BOOLEAN:
                return true;
            default:
                return false;
        }
    }

    /**
     * HSSF 的公式单元格仅 removeFormula()+setBlank()/setValue 后，写出再读可能恢复原公式。
     * 因此遇到公式单元格时移除并按原样式重建，确保永久硬度等模板公式真正被清掉。
     */
    private Cell recreateFormulaCellIfNeeded(Row row, Cell cell, int colIndex) {
        if (cell == null || cell.getCellType() != CellType.FORMULA) {
            return cell;
        }
        CellStyle style = cell.getCellStyle();
        row.removeCell(cell);
        Cell newCell = row.createCell(colIndex, CellType.BLANK);
        if (style != null) {
            newCell.setCellStyle(style);
        }
        return newCell;
    }

    private String formatRecordDate(Date updateTime) {
        return updateTime != null ? new SimpleDateFormat("yyyy.MM.dd").format(updateTime) : null;
    }

    private String firstNonBlank(String... values) {
        if (values == null)
            return null;
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value;
            }
        }
        return null;
    }

    private String formatDepth(String depth) {
        if (depth == null || depth.trim().isEmpty())
            return null;
        String trimmed = depth.trim();
        String withoutUnit = (trimmed.endsWith("m") || trimmed.endsWith("M"))
                ? trimmed.substring(0, trimmed.length() - 1).trim()
                : trimmed;
        String[] parts = withoutUnit.split("-");
        DecimalFormat df = new DecimalFormat("0.00");
        try {
            if (parts.length == 2) {
                return df.format(new BigDecimal(parts[0].trim())) + "-" + df.format(new BigDecimal(parts[1].trim()))
                        + "m";
            }
            if (parts.length == 1) {
                return df.format(new BigDecimal(parts[0].trim())) + "m";
            }
        } catch (NumberFormatException ignored) {
            return trimmed.endsWith("m") || trimmed.endsWith("M") ? trimmed : trimmed + "m";
        }
        return trimmed.endsWith("m") || trimmed.endsWith("M") ? trimmed : trimmed + "m";
    }

    private String generateFileName(ZkEntrustSamping samping) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        String sampleCode = samping.getSampingCode() != null ? samping.getSampingCode() : "unknown";
        sampleCode = sampleCode.replaceAll("[\\\\/:*?\"<>|]", "_");
        return "水腐蚀性分析报告_" + sampleCode + "_" + timestamp + ".xls";
    }

    private String generateProjectFileName(String projectId) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        String safeProjectId = projectId != null ? projectId.replaceAll("[\\\\/:*?\"<>|]", "_") : "project";
        return "水腐蚀性分析报告_" + safeProjectId + "_" + timestamp + ".xls";
    }

    private ReportSampleContext loadSampleContext(String sampleId) {
        ZkEntrustSamping samping = sampingMapper.selectZkEntrustSampingById(sampleId);
        if (samping == null) {
            samping = sampingMapper.selectSamplingById(sampleId);
        }
        if (samping == null) {
            samping = sampingMapper.selectTemporarySamplingById(sampleId);
        }
        if (samping == null) {
            throw new RuntimeException("样品不存在: " + sampleId);
        }

        GeoWaterCorrosionProcess data = waterCorrosionMapper.selectBySampleId(sampleId);
        if (data == null) {
            throw new RuntimeException("没有找到水腐蚀性试验数据: " + sampleId);
        }

        UkTestEntrust entrust = null;
        String entrustId = firstNonBlank(samping.getEntrustId(), data.getEntrustId());
        if (entrustId != null) {
            entrust = entrustMapper.selectUkTestEntrustById(entrustId);
        }

        UkEntrustBatchVo batch = null;
        String samplingIdForBatch = firstNonBlank(samping.getSampingId(), sampleId);
        List<UkEntrustBatchVo> batches = batchMapper.selectListBySamplingId(samplingIdForBatch);
        if (batches != null && !batches.isEmpty()) {
            batch = batches.get(0);
        }
        if (batch == null) {
            String batchId = firstNonBlank(samping.getBatchId(), data.getBatchId());
            if (batchId != null) {
                batch = batchMapper.selectUkEntrustBatchById(batchId);
            }
        }
        if (entrust == null && batch != null && batch.getEntrustId() != null) {
            entrust = entrustMapper.selectUkTestEntrustById(batch.getEntrustId());
        }
        return new ReportSampleContext(sampleId, samping, data, entrust, batch);
    }

    private void sortSamples(List<Map<String, Object>> samples) {
        Comparator<String> natural = NaturalOrderComparator.getInstance();
        samples.sort((a, b) -> {
            int zkCompare = natural.compare(asString(a.get("zk_code")), asString(b.get("zk_code")));
            if (zkCompare != 0) {
                return zkCompare;
            }
            return natural.compare(asString(a.get("samping_code")), asString(b.get("samping_code")));
        });
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private void configurePrintSettings(HSSFWorkbook workbook, int pageCount) {
        clearPrintNames(workbook);
        Sheet sheet = workbook.getSheetAt(0);
        int safePageCount = Math.max(1, pageCount);
        int printLastRow = Math.max(0, (safePageCount - 1) * PAGE_ROW_COUNT + PRINT_LAST_ROW_OFFSET);
        normalizePrintedPages(sheet, safePageCount);
        sheet.setHorizontallyCenter(true);
        sheet.setVerticallyCenter(false);
        sheet.setFitToPage(true);
        sheet.setAutobreaks(true);
        sheet.setMargin(Sheet.LeftMargin, PRINT_HORIZONTAL_MARGIN_INCH);
        sheet.setMargin(Sheet.RightMargin, PRINT_HORIZONTAL_MARGIN_INCH);
        sheet.setMargin(Sheet.FooterMargin, PRINT_FOOTER_MARGIN_INCH);
        sheet.getFooter().setCenter(PRINT_FOOTER_CENTER);

        PrintSetup printSetup = sheet.getPrintSetup();
        printSetup.setPaperSize(PrintSetup.A4_PAPERSIZE);
        printSetup.setLandscape(false);
        printSetup.setScale((short) 100);
        printSetup.setFitWidth((short) 1);
        printSetup.setFitHeight((short) 0);
        printSetup.setValidSettings(true);
        workbook.setPrintArea(0, 0, PRINT_LAST_COL, 0, printLastRow);
    }

    private void normalizePrintedPages(Sheet sheet, int pageCount) {
        for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
            int baseRow = pageIndex * PAGE_ROW_COUNT;
            trimTrailingSpaces(sheet, baseRow + 1, 0);
            ensureMinRowHeight(sheet, baseRow + 1, 22.5F);
            ensureMinRowHeight(sheet, baseRow + 3, 24F);
            clearCellValue(sheet, baseRow + PAGE_NUMBER_ROW_OFFSET, PAGE_NUMBER_COL);
            hideRow(sheet, baseRow + PAGE_NUMBER_ROW_OFFSET);
        }
    }

    private void trimTrailingSpaces(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            return;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null || cell.getCellType() != CellType.STRING) {
            return;
        }
        String value = cell.getStringCellValue();
        String trimmed = value.replaceFirst("[\\s\\u3000]+$", "");
        if (!value.equals(trimmed)) {
            cell.setCellValue(trimmed);
        }
    }

    private void ensureMinRowHeight(Sheet sheet, int rowIndex, float minHeightPoints) {
        Row row = sheet.getRow(rowIndex);
        if (row != null && row.getHeightInPoints() < minHeightPoints) {
            row.setHeightInPoints(minHeightPoints);
        }
    }

    private void hideRow(Sheet sheet, int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        row.setZeroHeight(true);
    }

    private void clearPrintNames(HSSFWorkbook workbook) {
        for (int i = workbook.getNumberOfNames() - 1; i >= 0; i--) {
            Name name = workbook.getNameAt(i);
            if ("Print_Area".equalsIgnoreCase(name.getNameName())
                    || "Print_Titles".equalsIgnoreCase(name.getNameName())) {
                workbook.removeName(i);
            }
        }
    }

    private void copyRows(Sheet sheet, int sourceStartRow, int sourceEndRow, int targetStartRow) {
        int rowOffset = targetStartRow - sourceStartRow;
        for (int i = 0; i <= sourceEndRow - sourceStartRow; i++) {
            Row sourceRow = sheet.getRow(sourceStartRow + i);
            Row targetRow = sheet.getRow(targetStartRow + i);
            if (targetRow == null) {
                targetRow = sheet.createRow(targetStartRow + i);
            }
            if (sourceRow == null) {
                continue;
            }
            targetRow.setHeight(sourceRow.getHeight());
            for (int j = 0; j < sourceRow.getLastCellNum(); j++) {
                Cell sourceCell = sourceRow.getCell(j);
                Cell targetCell = targetRow.getCell(j);
                if (targetCell == null) {
                    targetCell = targetRow.createCell(j);
                }
                if (sourceCell == null) {
                    continue;
                }
                targetCell.setCellStyle(sourceCell.getCellStyle());
                switch (sourceCell.getCellType()) {
                    case STRING:
                        // 深拷贝模板表头中的富文本格式（上下标、局部字体等），避免第2页起样式丢失。
                        targetCell.setCellValue(copyRichText(sourceCell));
                        break;
                    case NUMERIC:
                        targetCell.setCellValue(sourceCell.getNumericCellValue());
                        break;
                    case BOOLEAN:
                        targetCell.setCellValue(sourceCell.getBooleanCellValue());
                        break;
                    case FORMULA:
                        targetCell.setCellFormula(adjustFormula(sourceCell.getCellFormula(), rowOffset));
                        break;
                    case BLANK:
                        targetCell.setBlank();
                        break;
                    default:
                        break;
                }
            }
        }

        List<CellRangeAddress> mergedRegions = new ArrayList<>();
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            if (region.getFirstRow() >= sourceStartRow && region.getLastRow() <= sourceEndRow) {
                mergedRegions.add(new CellRangeAddress(
                        region.getFirstRow() + rowOffset,
                        region.getLastRow() + rowOffset,
                        region.getFirstColumn(),
                        region.getLastColumn()));
            }
        }
        for (CellRangeAddress region : mergedRegions) {
            sheet.addMergedRegion(region);
        }
    }

    private HSSFRichTextString copyRichText(Cell sourceCell) {
        HSSFRichTextString sourceRichText = (HSSFRichTextString) sourceCell.getRichStringCellValue();
        HSSFRichTextString targetRichText = new HSSFRichTextString(sourceRichText.getString());
        int runCount = sourceRichText.numFormattingRuns();
        for (int i = 0; i < runCount; i++) {
            int startIndex = sourceRichText.getIndexOfFormattingRun(i);
            int endIndex = i + 1 < runCount
                    ? sourceRichText.getIndexOfFormattingRun(i + 1)
                    : sourceRichText.length();
            short fontIndex = sourceRichText.getFontOfFormattingRun(i);
            if (startIndex < endIndex && fontIndex != HSSFRichTextString.NO_FONT) {
                targetRichText.applyFont(startIndex, endIndex, fontIndex);
            }
        }
        return targetRichText;
    }

    private String adjustFormula(String formula, int rowOffset) {
        Pattern pattern = Pattern.compile("(\\$?[A-Z]{1,3})(\\$?)(\\d+)");
        Matcher matcher = pattern.matcher(formula);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String colPart = matcher.group(1);
            String rowDollar = matcher.group(2);
            int rowNum = Integer.parseInt(matcher.group(3));
            if (rowDollar.isEmpty()) {
                rowNum += rowOffset;
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(colPart + rowDollar + rowNum));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private int resolvePageCount(Sheet sheet) {
        int lastRow = Math.max(sheet.getLastRowNum(), PAGE_ROW_COUNT - 1);
        return Math.max(1, (int) Math.ceil((lastRow + 1) / (double) PAGE_ROW_COUNT));
    }

    private static class ReportSampleContext {
        final String sampleId;
        final ZkEntrustSamping samping;
        final GeoWaterCorrosionProcess data;
        final UkTestEntrust entrust;
        final UkEntrustBatchVo batch;

        ReportSampleContext(String sampleId, ZkEntrustSamping samping, GeoWaterCorrosionProcess data,
                UkTestEntrust entrust, UkEntrustBatchVo batch) {
            this.sampleId = sampleId;
            this.samping = samping;
            this.data = data;
            this.entrust = entrust;
            this.batch = batch;
        }
    }

    /**
     * 获取人员信息
     * approval为null时（发起审批场景），不查询数据库
     */
    private ReportPersonnelInfo getPersonnelInfo(String sampleId, UkTestEntrust entrust, GeoResultApproval approval) {
        ReportPersonnelInfo personnelInfo = new ReportPersonnelInfo();
        if (approval != null && Integer.valueOf(4).equals(approval.getAuditStatus())) {
            personnelInfo = buildPersonnelInfoFromApproval(approval);
        }
        // 项目负责人姓名和签名仅在审批完全通过（auditStatus=4）时填充
        String projectId = entrust != null ? entrust.getProjectId() : null;
        // 委托信息为空时，从审批记录获取projectId
        if (projectId == null && approval != null) {
            projectId = approval.getProjectId();
        }
        if (projectId != null && approval != null && Integer.valueOf(4).equals(approval.getAuditStatus())) {
            ReportPersonnelInfo leaderInfo = batchMapper.selectProjectLeaders(projectId);
            if (leaderInfo != null) {
                personnelInfo.setFirstLeaderName(leaderInfo.getFirstLeaderName());
                personnelInfo.setSecondLeaderName(leaderInfo.getSecondLeaderName());
                // 解析项目负责人的签名路径
                if (leaderInfo.getFirstLeaderSign() != null) {
                    personnelInfo
                            .setFirstLeaderSign(PersonnelSignHelper.resolveSignPath(leaderInfo.getFirstLeaderSign()));
                }
                if (leaderInfo.getSecondLeaderSign() != null) {
                    personnelInfo
                            .setSecondLeaderSign(PersonnelSignHelper.resolveSignPath(leaderInfo.getSecondLeaderSign()));
                }
            }
        }
        return personnelInfo;
    }

    private ReportPersonnelInfo buildPersonnelInfoFromApproval(GeoResultApproval approval) {
        ReportPersonnelInfo info = new ReportPersonnelInfo();
        // 水腐蚀性(业务类型4)对应水工试验角色 water_tester
        info.setTesterName(approval.getWaterTesterName());
        info.setCheckerName(approval.getCheckerName());
        info.setAuditorName(approval.getAuditorName());
        info.setAuthorizeName(approval.getAuthorizeName());
        info.setReviewerName(approval.getReviewerName());
        info.setApproverName(approval.getApproverName());

        // 查询各角色的电子签名
        com.utum.soiltest.domain.vo.EntrustUserSign sign;
        if (approval.getWaterTesterId() != null) {
            sign = batchMapper.getUserSign(approval.getWaterTesterId());
            if (sign != null && sign.getSign() != null) {
                info.setTesterSign(com.utum.soiltest.util.PersonnelSignHelper.resolveSignPath(sign.getSign()));
            }
        }
        if (approval.getCheckerId() != null) {
            sign = batchMapper.getUserSign(approval.getCheckerId());
            if (sign != null && sign.getSign() != null) {
                info.setCheckerSign(com.utum.soiltest.util.PersonnelSignHelper.resolveSignPath(sign.getSign()));
            }
        }
        if (approval.getAuditorId() != null) {
            sign = batchMapper.getUserSign(approval.getAuditorId());
            if (sign != null && sign.getSign() != null) {
                info.setAuditorSign(com.utum.soiltest.util.PersonnelSignHelper.resolveSignPath(sign.getSign()));
            }
        }
        if (approval.getAuthorizeId() != null) {
            sign = batchMapper.getUserSign(approval.getAuthorizeId());
            if (sign != null && sign.getSign() != null) {
                info.setAuthorizeSign(com.utum.soiltest.util.PersonnelSignHelper.resolveSignPath(sign.getSign()));
            }
        }
        if (approval.getReviewerId() != null) {
            sign = batchMapper.getUserSign(approval.getReviewerId());
            if (sign != null && sign.getSign() != null) {
                info.setReviewerSign(com.utum.soiltest.util.PersonnelSignHelper.resolveSignPath(sign.getSign()));
            }
        }
        if (approval.getApproverId() != null) {
            sign = batchMapper.getUserSign(approval.getApproverId());
            if (sign != null && sign.getSign() != null) {
                info.setApproverSign(com.utum.soiltest.util.PersonnelSignHelper.resolveSignPath(sign.getSign()));
            }
        }
        return info;
    }

    /**
     * 填充人员信息（配置驱动）
     * 从 SIGNATURE_CONFIG 获取各角色位置和签名偏移
     */
    private void fillPersonnelInfo(HSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info) {
        fillPersonnelInfo(workbook, sheet, info, 0);
    }

    private void fillPersonnelInfo(HSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info, int baseRow) {
        if (info == null)
            return;

        SignatureLayoutConfig cfg = SIGNATURE_CONFIG;
        boolean hasSecondLeader = hasText(info.getSecondLeaderName());

        String approverName = info.getApproverName() != null ? info.getApproverName() : info.getReviewerName();
        String approverSign = info.getApproverSign();

        // 预处理：无论是几个项目负责人，先去除试验和审定前面的空格，以保证格式的一致性
        trimCellWhitespace(sheet, baseRow + cfg.testerRow, cfg.testerCol);
        trimCellWhitespace(sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol);

        if (!hasSecondLeader) {
            // 单个项目负责人：动态设置为左对齐
            setCellLeftAlignmentSafe(sheet, baseRow + cfg.testerRow, cfg.testerCol);
            setCellLeftAlignmentSafe(sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol);
        } else {
            // 两个项目负责人：动态设置为水平居中
            setCellCenterAlignmentSafe(sheet, baseRow + cfg.testerRow, cfg.testerCol);
            setCellCenterAlignmentSafe(sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol);
        }

        // 填充姓名
        appendCellValue(sheet, baseRow + cfg.firstLeaderRow, cfg.firstLeaderCol, formatName(info.getFirstLeaderName()));
        setCellValueOrBlank(sheet, baseRow + cfg.secondLeaderRow, cfg.secondLeaderCol,
                hasSecondLeader ? formatName(info.getSecondLeaderName()) : "");
        appendCellValue(sheet, baseRow + cfg.testerRow, cfg.testerCol, formatName(info.getTesterName()));
        appendCellValue(sheet, baseRow + cfg.checkerRow, cfg.checkerCol, formatName(info.getCheckerName()));
        appendCellValue(sheet, baseRow + cfg.auditorRow, cfg.auditorCol, formatName(info.getAuditorName()));
        appendCellValue(sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol, formatName(info.getAuthorizeName()));
        appendCellValue(sheet, baseRow + cfg.approverRow, cfg.approverCol, formatName(approverName));

        // 添加签名图片（传入X和Y偏移）
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getFirstLeaderSign(), cfg.firstLeaderCol,
                baseRow + cfg.firstLeaderRow, cfg.signHeight, cfg.firstLeaderSign.x, cfg.firstLeaderSign.y);
        if (hasSecondLeader) {
            PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getSecondLeaderSign(), cfg.secondLeaderCol,
                    baseRow + cfg.secondLeaderRow, cfg.signHeight, cfg.secondLeaderSign.x, cfg.secondLeaderSign.y);
        }

        int testerSignX = hasSecondLeader ? cfg.testerSign.x : 270;
        int authorizeSignX = hasSecondLeader ? cfg.authorizeSign.x : 270;

        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getTesterSign(), cfg.testerCol,
                baseRow + cfg.testerRow, cfg.signHeight, testerSignX, cfg.testerSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getCheckerSign(), cfg.checkerCol,
                baseRow + cfg.checkerRow, cfg.signHeight, cfg.checkerSign.x, cfg.checkerSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getAuditorSign(), cfg.auditorCol,
                baseRow + cfg.auditorRow, cfg.signHeight, cfg.auditorSign.x, cfg.auditorSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getAuthorizeSign(), cfg.authorizeCol,
                baseRow + cfg.authorizeRow, cfg.signHeight, authorizeSignX, cfg.authorizeSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, approverSign, cfg.approverCol, baseRow + cfg.approverRow,
                cfg.signHeight, cfg.approverSign.x, cfg.approverSign.y);
    }

    /**
     * 格式化人员名称：如果名称为两个字，则在中间增加两个空格
     */
    private String formatName(String name) {
        if (name != null && name.trim().length() == 2) {
            return name.trim().charAt(0) + "  " + name.trim().charAt(1);
        }
        return name;
    }

    private void setCellValueOrBlank(Sheet sheet, int rowIndex, int colIndex, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null)
            row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex);
        if (cell == null)
            cell = row.createCell(colIndex);
        cell.setCellValue(value != null ? value : "");
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * 清除单元格首尾空白
     */
    private void trimCellWhitespace(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row != null) {
            Cell cell = row.getCell(colIndex);
            if (cell != null && cell.getCellType() == CellType.STRING) {
                String val = cell.getStringCellValue();
                if (val != null) {
                    cell.setCellValue(val.replaceAll("^[\\s\\u3000]+|[\\s\\u3000]+$", ""));
                }
            }
        }
    }

    /**
     * 安全地设置单元格为水平左对齐
     */
    private void setCellLeftAlignmentSafe(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row != null) {
            Cell cell = row.getCell(colIndex);
            if (cell != null) {
                org.apache.poi.ss.util.CellUtil.setAlignment(cell, HorizontalAlignment.LEFT);
            }
        }
    }

    /**
     * 安全地设置单元格为水平居中
     */
    private void setCellCenterAlignmentSafe(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row != null) {
            Cell cell = row.getCell(colIndex);
            if (cell != null) {
                org.apache.poi.ss.util.CellUtil.setAlignment(cell, HorizontalAlignment.CENTER);
            }
        }
    }

    /**
     * 在已生成的文件上填充人员签名（不重新生成数据）
     * 
     * @param existingFilePath 已有文件的 /profile 路径
     * @param approval         审批记录（包含人员信息）
     * @return 填充签名后的文件路径（覆盖原文件）
     */
    public String signExistingReport(String existingFilePath, GeoResultApproval approval) {
        if (existingFilePath == null || existingFilePath.isEmpty()) {
            log.warn("水腐蚀性填充人员签名：文件路径为空，跳过");
            return existingFilePath;
        }

        String realPath = UtumConfig.getProfile() + existingFilePath.replace("/profile", "");
        File file = new File(realPath);
        if (!file.exists()) {
            log.warn("水腐蚀性填充人员签名：文件不存在: {}", realPath);
            return existingFilePath;
        }

        try {
            // 1. 打开已有 XLS 文件
            HSSFWorkbook workbook;
            try (FileInputStream fis = new FileInputStream(realPath)) {
                workbook = new HSSFWorkbook(fis);
            }
            Sheet sheet = workbook.getSheetAt(0);

            // 2. 获取人员信息，并按模板页块逐页填充
            ReportPersonnelInfo personnelInfo = buildPersonnelInfoFromApproval(approval);
            // 填充项目负责人信息
            String projectId = approval.getProjectId();
            if (projectId != null && Integer.valueOf(4).equals(approval.getAuditStatus())) {
                ReportPersonnelInfo leaderInfo = batchMapper.selectProjectLeaders(projectId);
                if (leaderInfo != null) {
                    personnelInfo.setFirstLeaderName(leaderInfo.getFirstLeaderName());
                    personnelInfo.setSecondLeaderName(leaderInfo.getSecondLeaderName());
                    if (leaderInfo.getFirstLeaderSign() != null) {
                        personnelInfo.setFirstLeaderSign(
                                PersonnelSignHelper.resolveSignPath(leaderInfo.getFirstLeaderSign()));
                    }
                    if (leaderInfo.getSecondLeaderSign() != null) {
                        personnelInfo.setSecondLeaderSign(
                                PersonnelSignHelper.resolveSignPath(leaderInfo.getSecondLeaderSign()));
                    }
                }
            }

            // 3. 填充人员信息
            int pageCount = resolvePageCount(sheet);
            for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
                fillPersonnelInfo(workbook, sheet, personnelInfo, pageIndex * PAGE_ROW_COUNT);
            }
            configurePrintSettings(workbook, pageCount);

            // 4. 覆盖保存原文件
            try (FileOutputStream fos = new FileOutputStream(realPath)) {
                workbook.write(fos);
            }
            workbook.close();

            log.info("水腐蚀性人员签名填充完成: {}", realPath);
            return existingFilePath;

        } catch (Exception e) {
            log.error("水腐蚀性人员签名填充失败: {}", realPath, e);
            return existingFilePath;
        }
    }

    /**
     * 添加签章图片
     * MA章放在表名左边，检验检测专用章放在表名右边
     * 使用StampImageHelper工具类，保持图片原始纵横比
     * 参考土中易溶盐模板的签章配置
     */
    private void addStampImages(HSSFWorkbook workbook, Sheet sheet) {
        // 水腐蚀性模板: MA章col=0, 检验章col=3.5 (D列中间), row=1
        // 尺寸参考土中易溶盐模板: 100x130
        StampImageHelper.addStampImagesHSSF(workbook, sheet, 0, 0, 9, 1, 100, 130);
    }
}
