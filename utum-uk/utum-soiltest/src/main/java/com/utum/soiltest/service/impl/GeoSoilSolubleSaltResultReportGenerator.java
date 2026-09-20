package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.domain.UkTestEntrust;
import com.utum.soiltest.domain.vo.UkEntrustBatchVo;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.ReportDataPreview;
import com.utum.soiltest.domain.vo.ReportPersonnelInfo;
import com.utum.soiltest.mapper.GeoSoilSolubleSaltProcessMapper;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.mapper.UkTestEntrustMapper;
import com.utum.soiltest.mapper.ZkEntrustSampingMapper;
import com.utum.soiltest.util.CellValueHelper;
import com.utum.soiltest.util.NaturalOrderComparator;
import com.utum.soiltest.util.PersonnelSignHelper;
import com.utum.soiltest.util.ReportPreviewCellReader;
import com.utum.soiltest.util.SoilSolubleSaltProcessCalculator;
import com.utum.soiltest.util.StampImageHelper;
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
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 土中易溶盐分析成果表生成器
 * 
 * 模板结构（通过Python脚本分析确认）：
 * - Row 4: 委托单位(A4), 送样日期(D4)
 * - Row 5: 工程名称(A5), 试验日期(D5)
 * - Row 6: 试验编号(A6), 试样编号(D6)
 * - Row 7: 钻孔编号(A7), 土样深度(D7)
 * - Row 8-10: CO32- (b, %, mg/kg)
 * - Row 11-13: HCO3- (b, %, mg/kg)
 * - Row 14-16: Cl- (b, %, mg/kg)
 * - Row 17-19: SO42- (b, %, mg/kg)
 * - Row 20-22: Ca2+ (b, %, mg/kg)
 * - Row 23-25: Mg2+ (b, %, mg/kg)
 * - Row 26: pH值
 * 
 * @author gemini
 * @date 2026-02-06
 */
@Component
public class GeoSoilSolubleSaltResultReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(GeoSoilSolubleSaltResultReportGenerator.class);

    private static final String TEMPLATE_PATH = "template/水工-土中易溶盐分析报告.xls";
    /** 模板第一页完整打印块行数。每个取样复制一整页，PDF打印时按该行数分页。 */
    private static final int PAGE_ROW_COUNT = 34;
    /** 土中易溶盐模板有效打印范围固定为A-E，避免右侧空样式列被纳入打印区域。 */
    private static final int PRINT_LAST_COL = 4;
    /** 模板底部页码在每页第34行，生成PDF时改用Excel页脚动态页码，该尾行仅作为复制分页占位。 */
    private static final int PAGE_NUMBER_ROW_OFFSET = PAGE_ROW_COUNT - 1;
    /** 每页实际打印到第33行；第34行隐藏，避免静态页码行参与LibreOffice分页。 */
    private static final int PRINT_LAST_ROW_OFFSET = PAGE_ROW_COUNT - 2;
    /** 左右边距保持一致后再水平居中，避免LibreOffice按模板原始非对称边距打印偏移。 */
    private static final double PRINT_HORIZONTAL_MARGIN_INCH = 0.45D;
    private static final double PRINT_FOOTER_MARGIN_INCH = 0.30D;
    private static final String PRINT_FOOTER_CENTER = "第&P页  共&N页";

    // ===== 表头位置常量 (0-indexed) =====
    private static final int ROW_ENTRUST_UNIT = 3; // 委托单位 - Excel行4
    private static final int ROW_PROJECT_NAME = 4; // 工程名称 - Excel行5
    private static final int ROW_TEST_NO = 5; // 试验编号 - Excel行6
    private static final int ROW_SAMPLE_INFO = 6; // 钻孔编号/土样深度 - Excel行7
    /** 工程名称超过18个中文显示宽度时，将字号从模板默认12号降为11号。 */
    private static final double PROJECT_NAME_LONG_WIDTH_THRESHOLD = 18D;
    private static final short PROJECT_NAME_LONG_FONT_POINTS = 11;

    // ===== 离子数据行位置常量 (0-indexed) =====
    // CO32-: 行8-10 (Excel行8, 9, 10)
    private static final int ROW_CO3_MMOL = 7; // CO32- b(mmol/kg土)
    private static final int ROW_CO3_PERCENT = 8; // CO32- (%)
    private static final int ROW_CO3_MG = 9; // CO32- (mg/kg土)
    // HCO3-: 行11-13
    private static final int ROW_HCO3_MMOL = 10;
    private static final int ROW_HCO3_PERCENT = 11;
    private static final int ROW_HCO3_MG = 12;
    // Cl-: 行14-16
    private static final int ROW_CL_MMOL = 13;
    private static final int ROW_CL_PERCENT = 14;
    private static final int ROW_CL_MG = 15;
    // SO42-: 行17-19
    private static final int ROW_SO4_MMOL = 16;
    private static final int ROW_SO4_PERCENT = 17;
    private static final int ROW_SO4_MG = 18;
    // Ca2+: 行20-22
    private static final int ROW_CA_MMOL = 19;
    private static final int ROW_CA_PERCENT = 20;
    private static final int ROW_CA_MG = 21;
    // Mg2+: 行23-25
    private static final int ROW_MG_MMOL = 22;
    private static final int ROW_MG_PERCENT = 23;
    private static final int ROW_MG_MG = 24;
    // pH值: 行26
    private static final int ROW_PH = 25;

    // ===== 数据列位置常量 =====
    private static final int COL_DATA_START = 3; // 数据起始列 (D列 = 3)

    /**
     * 签名偏移量 - 水平(X)和垂直(Y)百分比
     */
    private static class SignOffset {
        final int x;
        final int y;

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

    /** 签名布局配置: A31第一负责人, C31第二负责人/试验, D31校对, A32审核, C32审定, D32批准 */
    private static final SignatureLayoutConfig SIGNATURE_CONFIG = new SignatureLayoutConfig(
            30, 0, // firstLeader: A31
            30, 2, // secondLeader: C31
            30, 2, // tester: C31(追加)
            30, 3, // checker: D31
            31, 0, // auditor: A32
            31, 2, // authorize: C32
            31, 3, // approver: D32
            30, // signHeight
            new SignOffset(135, -10), // firstLeader 签名偏移
            new SignOffset(25, -10), // secondLeader 签名偏移
            new SignOffset(70, -10), // tester 签名偏移
            new SignOffset(135, -10), // checker 签名偏移
            new SignOffset(140, -10), // auditor 签名偏移
            new SignOffset(70, -10), // authorize 签名偏移
            new SignOffset(135, -10) // approver 签名偏移
    );

    /** 有第二负责人时，试验员签名需右移，避免与第二负责人签名图片在 C31 内重叠 */
    private static final SignOffset TESTER_SIGN_WITH_SECOND_LEADER = new SignOffset(95, -10);

    @Autowired
    private GeoSoilSolubleSaltProcessMapper solubleSaltMapper;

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
            log.info("生成土中易溶盐分析成果表，样品ID: {}, 编号: {}, 批次: {}",
                    sampleId, context.samping.getSampingCode(),
                    context.batch != null ? context.batch.getTestNumber() : "无");
            String projectId = resolveProjectId(context, null, approval);
            return generateReportInternal(Collections.singletonList(context), projectId, approval,
                    generateFileName(context.samping), "土中易溶盐分析成果表");
        } catch (Exception e) {
            log.error("生成土中易溶盐分析成果表失败", e);
            throw new RuntimeException("生成土中易溶盐分析成果表失败: " + e.getMessage(), e);
        }
    }

    /** 获取与成果Excel共用模板和格式处理链路的结构化预览数据。 */
    public ReportDataPreview generatePreviewData(String sampleId) {
        try {
            ReportSampleContext context = loadSampleContext(sampleId);
            String projectId = resolveProjectId(context, null, null);
            try (HSSFWorkbook workbook = buildReportWorkbook(
                    Collections.singletonList(context), projectId, null)) {
                return extractPreviewData(workbook);
            }
        } catch (Exception e) {
            log.error("生成土中易溶盐分析成果数据预览失败，样品ID: {}", sampleId, e);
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
                log.warn("项目{}没有可生成的土中易溶盐试验数据", projectId);
                return "";
            }
            return generateReportInternal(contexts, projectId, approval,
                    generateProjectFileName(projectId), "项目土中易溶盐分析成果表");
        } catch (Exception e) {
            log.error("生成项目土中易溶盐分析成果表失败", e);
            throw new RuntimeException("生成项目土中易溶盐分析成果表失败: " + e.getMessage(), e);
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
                SoilSolubleSaltProcessCalculator.fillCalculatedFields(context.data);
                fillHeaderInfo(sheet, context.samping, context.data, context.entrust, context.batch,
                        currentProjectId, baseRow);
                fillIonAnalysisData(sheet, context.data, baseRow);
                fillPhValue(sheet, context.data, baseRow);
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
        preview.setBusinessType("salt");
        preview.setTitle("土中易溶盐分析成果预览");
        preview.setHeaderFields(Arrays.asList(
                field("委托单位", cells.text(sheet, 3, 1)),
                field("送样日期", cells.valueAfterLabel(sheet, 3, 3, "送样日期:")),
                field("工程名称", cells.text(sheet, 4, 1)),
                field("试验日期", cells.valueAfterLabel(sheet, 4, 3, "试验日期:")),
                field("试验编号", cells.text(sheet, 5, 1)),
                field("试样编号", cells.valueAfterLabel(sheet, 5, 3, "试样编号:")),
                field("钻孔编号", cells.text(sheet, 6, 1)),
                field("土样深度", cells.valueAfterLabel(sheet, 6, 3, "土样深度:"))
        ));

        List<ReportDataPreview.Row> ionRows = Arrays.asList(
                resultRow("CO₃²⁻", sheet, cells, ROW_CO3_MMOL, ROW_CO3_PERCENT, ROW_CO3_MG),
                resultRow("HCO₃⁻", sheet, cells, ROW_HCO3_MMOL, ROW_HCO3_PERCENT, ROW_HCO3_MG),
                resultRow("Cl⁻", sheet, cells, ROW_CL_MMOL, ROW_CL_PERCENT, ROW_CL_MG),
                resultRow("SO₄²⁻", sheet, cells, ROW_SO4_MMOL, ROW_SO4_PERCENT, ROW_SO4_MG),
                resultRow("Ca²⁺", sheet, cells, ROW_CA_MMOL, ROW_CA_PERCENT, ROW_CA_MG),
                resultRow("Mg²⁺", sheet, cells, ROW_MG_MMOL, ROW_MG_PERCENT, ROW_MG_MG)
        );

        preview.setSections(Arrays.asList(
                new ReportDataPreview.Section("离子分析",
                        Arrays.asList("分析项目", "质量摩尔浓度(mmol/kg土)", "含量(%)", "含量(mg/kg土)"), ionRows),
                new ReportDataPreview.Section("一般分析",
                        Arrays.asList("分析项目", "结果", "单位"),
                        Collections.singletonList(new ReportDataPreview.Row(
                                "", "pH值", Arrays.asList(cells.text(sheet, ROW_PH, COL_DATA_START), ""), false)))
        ));
        return preview;
    }

    private ReportDataPreview.Field field(String label, String value) {
        return new ReportDataPreview.Field(label, value);
    }

    private ReportDataPreview.Row resultRow(String label, Sheet sheet, ReportPreviewCellReader cells,
            int mmolRow, int percentRow, int mgRow) {
        return new ReportDataPreview.Row("", label, Arrays.asList(
                cells.text(sheet, mmolRow, COL_DATA_START),
                cells.text(sheet, percentRow, COL_DATA_START),
                cells.text(sheet, mgRow, COL_DATA_START)), false);
    }

    private List<ReportSampleContext> loadProjectSampleContexts(String projectId) {
        List<Map<String, Object>> samples = solubleSaltMapper.selectSampleListByProjectId(projectId);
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
                log.error("土中易溶盐取样{}加载失败，跳过", sampleId, e);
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
     * 根据模板位置 (0-indexed)：
     * - Row 4 (idx=3): A4=委托单位:, B4-C4合并填值, D4-E4=送样日期: 追加值
     * - Row 5 (idx=4): A5=工程名称:, B5-C5合并填值, D5-E5=试验日期: 追加值
     * - Row 6 (idx=5): A6=试验编号:, B6-C6合并填值, D6-E6=试样编号: 追加值
     * - Row 7 (idx=6): A7=钻孔编号:, B7-C7合并填值, D7-E7=土样深度: 追加值
     * 
     * 委托单位/工程名称来自项目表；送样日期和试验日期统一使用过程数据记录更新时间。
     */
    private void fillHeaderInfo(Sheet sheet, ZkEntrustSamping samping, GeoSoilSolubleSaltProcess data,
            UkTestEntrust entrust, UkEntrustBatchVo batch, String projectId) {
        fillHeaderInfo(sheet, samping, data, entrust, batch, projectId, 0);
    }

    private void fillHeaderInfo(Sheet sheet, ZkEntrustSamping samping, GeoSoilSolubleSaltProcess data,
            UkTestEntrust entrust, UkEntrustBatchVo batch, String projectId, int baseRow) {
        GeoReportHeaderConfig headerConfig = headerConfigService.selectEffectiveSampleConfig(
                firstNonBlank(data.getSampleId(), samping.getId(), samping.getSampingId()),
                GeoReportHeaderConfigServiceImpl.SOIL_SOLUBLE_SALT_BUSINESS_TYPE);
        String entrustingOrg = headerConfig.getEntrustingOrganization();
        String projectName = headerConfig.getProjectName();
        String testNumber = headerConfig.getTestNumber();
        String submitDate = headerConfig.getSubmitDate();
        String testDate = headerConfig.getTestDate();
        String sampleNumber = headerConfig.getSampleNumber();
        String zkCode = headerConfig.getBoreholeCode();
        String depth = headerConfig.getSampleDepth();

        // Row 4: 委托单位 (B4) 和 送样日期 (追加到D4)
        if (entrustingOrg != null && !entrustingOrg.isEmpty()) {
            setCellValue(sheet, baseRow + ROW_ENTRUST_UNIT, 1, entrustingOrg); // B4
        }
        if (submitDate != null) {
            appendCellValue(sheet, baseRow + ROW_ENTRUST_UNIT, 3, submitDate); // 追加到D4
        }

        // Row 5: 工程名称 (B5) 和 试验日期 (追加到D5)
        if (projectName != null && !projectName.isEmpty()) {
            setCellValue(sheet, baseRow + ROW_PROJECT_NAME, 1, projectName); // B5
            adjustProjectNameFontIfLong(sheet, baseRow + ROW_PROJECT_NAME, 1, projectName);
        }
        if (testDate != null) {
            appendCellValue(sheet, baseRow + ROW_PROJECT_NAME, 3, testDate); // 追加到D5
        }

        // Row 6: 试验编号 (B6) 和 试样编号 (追加到D6)
        if (testNumber != null && !testNumber.isEmpty()) {
            setCellValue(sheet, baseRow + ROW_TEST_NO, 1, testNumber); // B6 试验编号
        }
        if (sampleNumber != null) {
            appendCellValue(sheet, baseRow + ROW_TEST_NO, 3, sampleNumber); // 追加到D6 试样编号
        }

        // Row 7: 钻孔编号 (B7) 和 土样深度 (追加到D7)
        if (zkCode != null && !zkCode.isEmpty()) {
            setCellValue(sheet, baseRow + ROW_SAMPLE_INFO, 1, zkCode); // B7 钻孔编号
        }
        if (depth != null) {
            appendCellValue(sheet, baseRow + ROW_SAMPLE_INFO, 3, depth); // 追加到D7 土样深度
        }
    }

    /** 最小显示值：当数值过小修约为0时，用此值替代写入 */
    private static final BigDecimal MIN_DISPLAY_VALUE = new BigDecimal("0.001");

    /**
     * 填充离子分析数据
     */
    private void fillIonAnalysisData(Sheet sheet, GeoSoilSolubleSaltProcess data) {
        fillIonAnalysisData(sheet, data, 0);
    }

    private void fillIonAnalysisData(Sheet sheet, GeoSoilSolubleSaltProcess data, int baseRow) {
        // 调试日志：输出各离子结果值
        log.info("===== 土中易溶盐数据填充 =====");
        log.info("CO32-: mmolKg={}, percent={}, mgKg={}", data.getCo3MmolKg(), data.getCo3Percent(), data.getCo3MgKg());
        log.info("HCO3-: mmolKg={}, percent={}, mgKg={}", data.getHco3MmolKg(), data.getHco3Percent(),
                data.getHco3MgKg());
        log.info("Cl-: mmolKg={}, percent={}, mgKg={}", data.getClMmolKg(), data.getClPercent(), data.getClMgKg());
        log.info("SO42-: mmolKg={}, percent={}, mgKg={}", data.getSo4MmolKg(), data.getSo4Percent(), data.getSo4MgKg());
        log.info("Ca2+: mmolKg={}, percent={}, mgKg={}", data.getCaMmolKg(), data.getCaPercent(), data.getCaMgKg());
        log.info("Mg2+: mmolKg={}, percent={}, mgKg={}", data.getMgMmolKg(), data.getMgPercent(), data.getMgMgKg());
        log.info("pH值: {}", data.getPhValue());

        // CO32-
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_CO3_MMOL, COL_DATA_START,
                nvl(data.getCo3MmolKg()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_CO3_PERCENT, COL_DATA_START,
                nvl(data.getCo3Percent()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellValueWithSignificantDigits(sheet, baseRow + ROW_CO3_MG, COL_DATA_START,
                nvl(data.getCo3MgKg()), 3, RoundingMode.HALF_UP);

        // HCO3-
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_HCO3_MMOL, COL_DATA_START,
                nvl(data.getHco3MmolKg()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_HCO3_PERCENT, COL_DATA_START,
                nvl(data.getHco3Percent()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellValueWithSignificantDigits(sheet, baseRow + ROW_HCO3_MG, COL_DATA_START,
                nvl(data.getHco3MgKg()), 3, RoundingMode.HALF_UP);

        // Cl-
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_CL_MMOL, COL_DATA_START,
                nvl(data.getClMmolKg()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_CL_PERCENT, COL_DATA_START,
                nvl(data.getClPercent()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellValueWithSignificantDigits(sheet, baseRow + ROW_CL_MG, COL_DATA_START,
                nvl(data.getClMgKg()), 3, RoundingMode.HALF_UP);

        // SO42-
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_SO4_MMOL, COL_DATA_START,
                nvl(data.getSo4MmolKg()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_SO4_PERCENT, COL_DATA_START,
                nvl(data.getSo4Percent()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellValueWithSignificantDigits(sheet, baseRow + ROW_SO4_MG, COL_DATA_START,
                nvl(data.getSo4MgKg()), 3, RoundingMode.HALF_UP);

        // Ca2+
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_CA_MMOL, COL_DATA_START,
                nvl(data.getCaMmolKg()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_CA_PERCENT, COL_DATA_START,
                nvl(data.getCaPercent()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellValueWithSignificantDigits(sheet, baseRow + ROW_CA_MG, COL_DATA_START,
                nvl(data.getCaMgKg()), 3, RoundingMode.HALF_UP);

        // Mg2+
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_MG_MMOL, COL_DATA_START,
                nvl(data.getMgMmolKg()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellDecimalValueWithMinimum(sheet, baseRow + ROW_MG_PERCENT, COL_DATA_START,
                nvl(data.getMgPercent()), MIN_DISPLAY_VALUE);
        CellValueHelper.setCellValueWithSignificantDigits(sheet, baseRow + ROW_MG_MG, COL_DATA_START,
                nvl(data.getMgMgKg()), 3, RoundingMode.HALF_UP);
    }

    /**
     * 填充pH值
     */
    private void fillPhValue(Sheet sheet, GeoSoilSolubleSaltProcess data) {
        fillPhValue(sheet, data, 0);
    }

    private void fillPhValue(Sheet sheet, GeoSoilSolubleSaltProcess data, int baseRow) {
        setCellDecimalValue(sheet, baseRow + ROW_PH, COL_DATA_START, data.getPhValue());
    }

    /**
     * null 转 BigDecimal.ZERO
     */
    private BigDecimal nvl(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    // ===== 工具方法 =====

    private void setCellValue(Sheet sheet, int rowIndex, int colIndex, String value) {
        if (value == null)
            return;
        Row row = sheet.getRow(rowIndex);
        if (row == null)
            row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex);
        if (cell == null)
            cell = row.createCell(colIndex);
        cell.setCellValue(value);
    }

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
            String existingValue = "";
            if (cell.getCellType() == CellType.STRING) {
                existingValue = cell.getStringCellValue();
            }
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
        cell.setCellValue(value != null ? value.doubleValue() : 0);
    }

    private void adjustProjectNameFontIfLong(Sheet sheet, int rowIndex, int colIndex, String projectName) {
        if (calculateChineseDisplayWidth(projectName) <= PROJECT_NAME_LONG_WIDTH_THRESHOLD) {
            return;
        }

        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            return;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            return;
        }

        CellStyle adjustedStyle = createFontSizeAdjustedStyle(sheet.getWorkbook(), cell.getCellStyle(),
                PROJECT_NAME_LONG_FONT_POINTS);
        CellRangeAddress region = findMergedRegion(sheet, rowIndex, colIndex);
        if (region == null) {
            cell.setCellStyle(adjustedStyle);
            return;
        }

        for (int r = region.getFirstRow(); r <= region.getLastRow(); r++) {
            Row regionRow = sheet.getRow(r);
            if (regionRow == null) {
                regionRow = sheet.createRow(r);
            }
            for (int c = region.getFirstColumn(); c <= region.getLastColumn(); c++) {
                Cell regionCell = regionRow.getCell(c);
                if (regionCell == null) {
                    regionCell = regionRow.createCell(c);
                }
                regionCell.setCellStyle(adjustedStyle);
            }
        }
    }

    private CellStyle createFontSizeAdjustedStyle(Workbook workbook, CellStyle sourceStyle, short fontHeightInPoints) {
        CellStyle adjustedStyle = workbook.createCellStyle();
        adjustedStyle.cloneStyleFrom(sourceStyle);

        Font sourceFont = workbook.getFontAt(sourceStyle.getFontIndex());
        Font adjustedFont = workbook.createFont();
        adjustedFont.setFontName(sourceFont.getFontName());
        adjustedFont.setFontHeightInPoints(fontHeightInPoints);
        adjustedFont.setBold(sourceFont.getBold());
        adjustedFont.setItalic(sourceFont.getItalic());
        adjustedFont.setStrikeout(sourceFont.getStrikeout());
        adjustedFont.setUnderline(sourceFont.getUnderline());
        adjustedFont.setTypeOffset(sourceFont.getTypeOffset());
        adjustedFont.setCharSet(sourceFont.getCharSet());
        adjustedFont.setColor(sourceFont.getColor());
        adjustedStyle.setFont(adjustedFont);
        return adjustedStyle;
    }

    private CellRangeAddress findMergedRegion(Sheet sheet, int rowIndex, int colIndex) {
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            if (region.isInRange(rowIndex, colIndex)) {
                return region;
            }
        }
        return null;
    }

    private double calculateChineseDisplayWidth(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0D;
        }

        double width = 0D;
        String trimmed = value.trim();
        for (int i = 0; i < trimmed.length();) {
            int codePoint = trimmed.codePointAt(i);
            width += isHalfWidthCodePoint(codePoint) ? 0.5D : 1D;
            i += Character.charCount(codePoint);
        }
        return width;
    }

    private boolean isHalfWidthCodePoint(int codePoint) {
        return codePoint <= 0x007E
                || (codePoint >= 0xFF61 && codePoint <= 0xFFDC)
                || (codePoint >= 0xFFE8 && codePoint <= 0xFFEE);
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
        // 清理文件名中的非法字符
        sampleCode = sampleCode.replaceAll("[\\\\/:*?\"<>|]", "_");
        return "土中易溶盐分析_" + sampleCode + "_" + timestamp + ".xls";
    }

    private String generateProjectFileName(String projectId) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        String safeProjectId = projectId != null ? projectId.replaceAll("[\\\\/:*?\"<>|]", "_") : "project";
        return "土中易溶盐分析_" + safeProjectId + "_" + timestamp + ".xls";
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

        GeoSoilSolubleSaltProcess data = solubleSaltMapper.selectBySampleId(sampleId);
        if (data == null) {
            throw new RuntimeException("没有找到土中易溶盐试验数据: " + sampleId);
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
            ensureMinRowHeight(sheet, baseRow + 1, 26F);
            ensureMinRowHeight(sheet, baseRow + 2, 27F);
            clearRowContents(sheet, baseRow + PAGE_NUMBER_ROW_OFFSET);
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

    private void clearRowContents(Sheet sheet, int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            return;
        }
        short lastCellNum = row.getLastCellNum();
        if (lastCellNum < 0) {
            return;
        }
        for (int colIndex = 0; colIndex < lastCellNum; colIndex++) {
            Cell cell = row.getCell(colIndex);
            if (cell != null) {
                cell.setBlank();
            }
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
                        // 深拷贝模板表头/离子名称中的富文本格式（上下标、局部字体等），避免第2页起样式丢失。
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
        final GeoSoilSolubleSaltProcess data;
        final UkTestEntrust entrust;
        final UkEntrustBatchVo batch;

        ReportSampleContext(String sampleId, ZkEntrustSamping samping, GeoSoilSolubleSaltProcess data,
                UkTestEntrust entrust, UkEntrustBatchVo batch) {
            this.sampleId = sampleId;
            this.samping = samping;
            this.data = data;
            this.entrust = entrust;
            this.batch = batch;
        }
    }

    /**
     * 检查样品是否有过程数据
     */
    public boolean hasProcessData(String sampleId) {
        GeoSoilSolubleSaltProcess data = solubleSaltMapper.selectBySampleId(sampleId);
        return data != null;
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
        // 土可溶盐(业务类型5)对应水工试验角色 water_tester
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

        // 预处理：无论是几个项目负责人，先去除模板中可能存在的首尾空白字符，确保“试验”和“审定”没有多余空格
        trimCellWhitespace(sheet, baseRow + cfg.testerRow, cfg.testerCol);
        trimCellWhitespace(sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol);

        if (!hasSecondLeader) {
            // 只有一个项目负责人时，要求试验所在单元格水平居中（审定也一起居中以保证对齐）
            setCellCenterAlignmentSafe(sheet, baseRow + cfg.testerRow, cfg.testerCol);
            setCellCenterAlignmentSafe(sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol);
        } else {
            // 有两个负责人时，要求试验和审定所在单元格左对齐，以便后续利用隐形文字完美对齐宽度
            setCellLeftAlignmentSafe(sheet, baseRow + cfg.testerRow, cfg.testerCol);
            setCellLeftAlignmentSafe(sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol);
        }

        // 填充姓名
        appendCellValue(sheet, baseRow + cfg.firstLeaderRow, cfg.firstLeaderCol, formatName(info.getFirstLeaderName()));
        // C31: 前面追加第二负责人（后面加十个空格，即原3个再加7个）
        String secondLeaderName = info.getSecondLeaderName();
        if (hasSecondLeader) {
            secondLeaderName = formatName(secondLeaderName) + "          ";
            prependCellValue(sheet, baseRow + cfg.secondLeaderRow, cfg.secondLeaderCol, secondLeaderName);
        }
        
        appendCellValue(sheet, baseRow + cfg.testerRow, cfg.testerCol, formatName(info.getTesterName()));
        appendCellValue(sheet, baseRow + cfg.checkerRow, cfg.checkerCol, formatName(info.getCheckerName()));
        appendCellValue(sheet, baseRow + cfg.auditorRow, cfg.auditorCol, formatName(info.getAuditorName()));
        appendCellValue(sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol, formatName(info.getAuthorizeName()));
        appendCellValue(sheet, baseRow + cfg.approverRow, cfg.approverCol, formatName(approverName));

        if (hasSecondLeader) {
            // 给审定单元格前面追加与 secondLeaderName 完全一样但颜色为透明(白色)的文字，达到像素级精确的等宽对齐
            prependInvisibleTextHSSF(workbook, sheet, baseRow + cfg.authorizeRow, cfg.authorizeCol, secondLeaderName);
        }

        // 添加签名图片（传入X和Y偏移）
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getFirstLeaderSign(), cfg.firstLeaderCol,
                baseRow + cfg.firstLeaderRow, cfg.signHeight, cfg.firstLeaderSign.x, cfg.firstLeaderSign.y);
        if (hasSecondLeader) {
            PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getSecondLeaderSign(), cfg.secondLeaderCol,
                    baseRow + cfg.secondLeaderRow, cfg.signHeight, cfg.secondLeaderSign.x, cfg.secondLeaderSign.y);
        }
        // 有第二负责人时，试验员签名右移，避免与第二负责人签名在同一单元格内重叠
        SignOffset testerSignOffset = hasSecondLeader ? TESTER_SIGN_WITH_SECOND_LEADER : cfg.testerSign;
        // 有第二负责人时，审定签名和文字一起右移，所以签名也要采用和试验类似的偏移
        SignOffset authorizeSignOffset = hasSecondLeader ? TESTER_SIGN_WITH_SECOND_LEADER : cfg.authorizeSign;
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getTesterSign(), cfg.testerCol,
                baseRow + cfg.testerRow, cfg.signHeight, testerSignOffset.x, testerSignOffset.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getCheckerSign(), cfg.checkerCol,
                baseRow + cfg.checkerRow, cfg.signHeight, cfg.checkerSign.x, cfg.checkerSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getAuditorSign(), cfg.auditorCol,
                baseRow + cfg.auditorRow, cfg.signHeight, cfg.auditorSign.x, cfg.auditorSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getAuthorizeSign(), cfg.authorizeCol,
                baseRow + cfg.authorizeRow, cfg.signHeight, authorizeSignOffset.x, authorizeSignOffset.y);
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

    /**
     * 在原有内容前面追加值
     */
    private void prependCellValue(Sheet sheet, int rowIndex, int colIndex, String value) {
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
            String existingValue = "";
            if (cell.getCellType() == CellType.STRING) {
                existingValue = cell.getStringCellValue();
            }
            cell.setCellValue(value + existingValue);
        }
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
     * 在单元格前面追加一段隐形（白色）文字，用于等宽对齐排版
     */
    private void prependInvisibleTextHSSF(HSSFWorkbook workbook, Sheet sheet, int rowIndex, int colIndex, String invisiblePrefix) {
        Row row = sheet.getRow(rowIndex);
        if (row != null) {
            Cell cell = row.getCell(colIndex);
            if (cell != null && cell.getCellType() == CellType.STRING) {
                String originalText = cell.getStringCellValue();
                if (originalText == null) originalText = "";
                
                String fullText = invisiblePrefix + originalText;
                HSSFRichTextString richString = new HSSFRichTextString(fullText);
                
                // 获取原单元格字体（如果没有则使用默认字体）
                short fontIndex = cell.getCellStyle().getFontIndex();
                org.apache.poi.hssf.usermodel.HSSFFont originalFont = workbook.getFontAt(fontIndex);
                
                // 创建白色字体
                org.apache.poi.hssf.usermodel.HSSFFont whiteFont = workbook.createFont();
                whiteFont.setFontName(originalFont.getFontName());
                whiteFont.setFontHeight(originalFont.getFontHeight());
                whiteFont.setBold(originalFont.getBold());
                whiteFont.setItalic(originalFont.getItalic());
                whiteFont.setColor(org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
                
                // 给前缀部分应用白色字体
                richString.applyFont(0, invisiblePrefix.length(), whiteFont);
                // 后半部分应用原有字体
                richString.applyFont(invisiblePrefix.length(), fullText.length(), originalFont);
                
                cell.setCellValue(richString);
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
            log.warn("土可溶盐填充人员签名：文件路径为空，跳过");
            return existingFilePath;
        }

        String realPath = UtumConfig.getProfile() + existingFilePath.replace("/profile", "");
        File file = new File(realPath);
        if (!file.exists()) {
            log.warn("土可溶盐填充人员签名：文件不存在: {}", realPath);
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

            log.info("土可溶盐人员签名填充完成: {}", realPath);
            return existingFilePath;

        } catch (Exception e) {
            log.error("土可溶盐人员签名填充失败: {}", realPath, e);
            return existingFilePath;
        }
    }

    /**
     * 添加签章图片
     * MA章放在表名左边，检验检测专用章放在表名右边
     * 使用StampImageHelper工具类，保持图片原始纵横比
     * 
     * 注意：土中易溶盐模板只有8列(A-H)，列宽较窄，需要使用较小的签章尺寸
     */
    private void addStampImages(HSSFWorkbook workbook, Sheet sheet) {
        // 土中易溶盐模板: MA章col=0, 检验章放在D列中间开始 (col=3.3, row=1)
        // 使用支持浮点数列位置的重载方法
        StampImageHelper.addStampImagesHSSF(workbook, sheet, 0, 0, 3.5, 1, 100, 130);
    }
}
