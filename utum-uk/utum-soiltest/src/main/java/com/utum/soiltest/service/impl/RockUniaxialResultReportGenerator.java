package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import com.utum.soiltest.domain.UkTestEntrust;
import com.utum.soiltest.domain.vo.ReportPersonnelInfo;
import com.utum.soiltest.mapper.GeoResultApprovalMapper;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.mapper.UkProjectRockUniaxialOriginalMapper;
import com.utum.soiltest.mapper.UkTestEntrustMapper;
import com.utum.soiltest.util.CellValueHelper;
import com.utum.soiltest.util.NaturalOrderComparator;
import com.utum.soiltest.util.PersonnelSignHelper;
import com.utum.soiltest.util.StampImageHelper;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 岩石单轴抗压成果表生成器
 * 
 * @author gemini
 * @date 2026-02-02
 */
@Component
public class RockUniaxialResultReportGenerator {
    
    private static final Logger log = LoggerFactory.getLogger(RockUniaxialResultReportGenerator.class);
    
    /** 模板类型常量 */
    private static final int TEMPLATE_SATURATED = 1;           // 饱和模板
    private static final int TEMPLATE_NATURAL_DRIED_SATURATED = 2;  // 天然风干饱和模板
    private static final int TEMPLATE_SUBWAY = 3;              // 地铁模板
    private static final int RESULT_SIGNIFICANT_DIGITS = 3;    // 成果表数值保留3位有效数字
    private static final int SATURATED_TEMPLATE_STRENGTH_TITLE_ROW = 7;
    private static final int SATURATED_TEMPLATE_STRENGTH_TITLE_COL = 6;
    private static final int SATURATED_PROJECT_NAME_ROW = 5;
    private static final int SATURATED_PROJECT_NAME_FIRST_COL = 1;
    private static final int SATURATED_PROJECT_NAME_LAST_COL = 5;
    private static final double SATURATED_PROJECT_NAME_WIDTH_PADDING = 2D;
    private static final float PROJECT_NAME_LINE_HEIGHT_FACTOR = 1.2F;
    
    /**
     * 签名偏移量 - 水平(X)和垂直(Y)百分比
     */
    private static class SignOffset {
        final int x;  // 水平偏移百分比
        final int y;  // 垂直偏移百分比
        
        SignOffset(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
    
    /**
     * 签名布局配置 - 存储每种模板下各角色的位置和签名偏移量
     */
    private static class SignatureLayoutConfig {
        // 各角色位置（行, 列）
        final int firstLeaderRow, firstLeaderCol;
        final int secondLeaderRow, secondLeaderCol;
        final int testerRow, testerCol;
        final int checkerRow, checkerCol;
        final int auditorRow, auditorCol;
        final int authorizeRow, authorizeCol;
        final int approverRow, approverCol;
        // 签名图片高度
        final int signHeight;
        // 各角色签名偏移（X水平, Y垂直）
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
            this.firstLeaderRow = firstLeaderRow; this.firstLeaderCol = firstLeaderCol;
            this.secondLeaderRow = secondLeaderRow; this.secondLeaderCol = secondLeaderCol;
            this.testerRow = testerRow; this.testerCol = testerCol;
            this.checkerRow = checkerRow; this.checkerCol = checkerCol;
            this.auditorRow = auditorRow; this.auditorCol = auditorCol;
            this.authorizeRow = authorizeRow; this.authorizeCol = authorizeCol;
            this.approverRow = approverRow; this.approverCol = approverCol;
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
    
    /** 各模板类型的签名布局配置 */
    private static final Map<Integer, SignatureLayoutConfig> SIGNATURE_CONFIGS = new HashMap<>();
    static {
        // 饱和模板: A32第一负责人, C32第二负责人, D32试验, H32校对, A34审核, C34审定, H34批准
        SIGNATURE_CONFIGS.put(TEMPLATE_SATURATED, new SignatureLayoutConfig(
            31, 0,   // firstLeader: A32
            31, 2,   // secondLeader: C32
            31, 3,   // tester: D32
            31, 7,   // checker: H32
            33, 0,   // auditor: A34
            33, 2,   // authorize: C34
            33, 7,   // approver: H34
            30,      // signHeight
            new SignOffset(120, 25),  // firstLeader 签名偏移(X, Y)
            new SignOffset(70, 25),   // secondLeader 签名偏移
            new SignOffset(150, 25),  // tester 签名偏移
            new SignOffset(150, 25),  // checker 签名偏移
            new SignOffset(120, 5),   // auditor 签名偏移
            new SignOffset(280, 5),   // authorize 签名偏移
            new SignOffset(150, 5)    // approver 签名偏移
        ));
        
        // 天然风干饱和模板: A32第一负责人, C32第二负责人, G32试验, O32校对, A33审核, G33审定, O33批准
        SIGNATURE_CONFIGS.put(TEMPLATE_NATURAL_DRIED_SATURATED, new SignatureLayoutConfig(
            31, 0,   // firstLeader: A32
            31, 2,   // secondLeader: C32
            31, 6,   // tester: G32
            31, 14,  // checker: O32
            32, 0,   // auditor: A33
            32, 6,   // authorize: G33
            32, 14,  // approver: O33
            30,  // signHeight
            new SignOffset(130, 0),   // firstLeader 签名偏移
            new SignOffset(90, 0),   // secondLeader 签名偏移
            new SignOffset(190, 0),   // tester 签名偏移
            new SignOffset(170, 0),   // checker 签名偏移
            new SignOffset(130, 0),   // auditor 签名偏移
            new SignOffset(190, 0),   // authorize 签名偏移
            new SignOffset(170, 0)    // approver 签名偏移
        ));
        
        // 地铁模板: A32第一负责人, D32第二负责人, H32试验, R32校对, A33审核, H33审定, R32批准
        SIGNATURE_CONFIGS.put(TEMPLATE_SUBWAY, new SignatureLayoutConfig(
            31, 0,   // firstLeader: A32
            31, 3,   // secondLeader: D32
            31, 7,   // tester: H32
            31, 17,  // checker: R32
            32, 0,   // auditor: A33
            32, 7,   // authorize: H33
            32, 17,  // approver: R33
            30,  // signHeight
            new SignOffset(130, 0),   // firstLeader 签名偏移
            new SignOffset(75, 0),   // secondLeader 签名偏移
            new SignOffset(190, 0),   // tester 签名偏移
            new SignOffset(170, 0),   // checker 签名偏移
            new SignOffset(130, 0),   // auditor 签名偏移
            new SignOffset(190, 0),   // authorize 签名偏移
            new SignOffset(170, 0)    // approver 签名偏移
        ));
    }
    
    /** 模板文件路径 */
    private static final String TEMPLATE_PATH_SATURATED = "template/岩石-单轴抗压试验报告表——饱和.xls";
    private static final String TEMPLATE_PATH_NATURAL_DRIED_SATURATED = "template/岩石-单轴抗压试验报告表——天然风干饱和.xls";
    private static final String TEMPLATE_PATH_SUBWAY = "template/岩石-单轴抗压试验报告表——地铁.xls";
    
    @Autowired
    private UkProjectRockUniaxialOriginalMapper rockUniaxialMapper;
    
    @Autowired
    private UkTestEntrustMapper entrustMapper;
    
    @Autowired
    private UkEntrustBatchMapper batchMapper;
    
    @Autowired
    private GeoResultApprovalMapper approvalMapper;

    @Autowired
    private GeoReportHeaderConfigServiceImpl headerConfigService;

    /**
     * 生成岩石单轴抗压成果表
     * 
     * @param projectId 项目ID
     * @return 生成的文件路径
     */
    public String generateReport(String projectId) {
        return generateReport(projectId, null);
    }
    
    /**
     * 生成岩石单轴抗压成果表（带审批人员信息）
     */
    public String generateReport(String projectId, GeoResultApproval approval) {
        try {
            // 1. 按项目查询试验数据
            List<UkProjectRockUniaxialOriginal> dataList = rockUniaxialMapper.selectUkProjectRockUniaxialOriginalListForReport(projectId);
            
            if (dataList.isEmpty()) {
                throw new RuntimeException("没有找到试验数据，项目ID: " + projectId);
            }
            
            // 2. 按钻孔编号自然排序（如 XZK7 < XZK15）
            dataList.sort(NaturalOrderComparator.comparing(UkProjectRockUniaxialOriginal::getFieldNo)
                .thenComparing(NaturalOrderComparator.comparing(UkProjectRockUniaxialOriginal::getSampleNo)));
            
            log.info("准备生成岩石单轴抗压成果表，项目ID: {}, 数据量: {}", projectId, dataList.size());
            
            // 3. 确定模板类型
            int templateType = determineTemplateType(dataList);
            String templatePath = getTemplatePath(templateType);
            log.info("使用模版类型: {}, 路径: {}", templateType, templatePath);
            
            // 4. 加载模板（.xls格式使用HSSFWorkbook）
            ClassPathResource resource = new ClassPathResource(templatePath);
            HSSFWorkbook workbook;
            try (InputStream templateStream = resource.getInputStream()) {
                workbook = new HSSFWorkbook(templateStream);
            }
            
            Sheet sheet = workbook.getSheetAt(0);
            updateSaturatedTemplateStrengthTitle(sheet, templateType, dataList);
            
            // 5. 获取模板的分页参数
            // 地铁模板: 33行 (行0-7表头, 行8-27数据区20行, 行28-32页脚5行)
            // 分页时只复制行8-32（数据区+页脚），不复制表头
            int dataStartRow = getDataStartRow(templateType);  // 数据区起始行（地铁:8, 饱和:9）
            int rowsPerPage = getRowsPerPage(templateType);    // 每页数据行数
            int footerStartRow = getFooterStartRow(templateType);
            int footerRows = getFooterRows(templateType);
            
            // 5.1 清理模板多余行 - 只保留第一页（最小可复制单元）
            int templatePageRows = footerStartRow + footerRows;  // 一页的总行数 (33行)
            int originalRows = sheet.getLastRowNum() + 1;
            if (originalRows > templatePageRows) {
                log.info("清理模板多余行: 原始{}行, 保留{}行", originalRows, templatePageRows);
                cleanupExtraRows(sheet, workbook, templatePageRows);
            }
            
            // 需要复制的范围：从数据起始行到页脚结束
            int copyStartRow = dataStartRow;  // 复制起始行（不包括表头）
            int copyEndRow = footerStartRow + footerRows - 1;  // 复制结束行（包含页脚）
            int copyRowCount = copyEndRow - copyStartRow + 1;  // 复制的行数
            
            // 6. 计算需要的页数
            int totalPages = (int) Math.ceil(dataList.size() / (double) rowsPerPage);
            log.info("数据量: {}, 每页行数: {}, 需要页数: {}", dataList.size(), rowsPerPage, totalPages);
            
            // 7. 如果需要多页，动态复制数据区+页脚生成后续页面（不复制表头）
            if (totalPages > 1) {
                log.info("开始复制页面，copyStartRow={}, copyEndRow={}, copyRowCount={}", 
                    copyStartRow, copyEndRow, copyRowCount);
                    
                // 在第一页末尾添加分页符
                setPageBreak(sheet, copyEndRow);
                
                for (int page = 1; page < totalPages; page++) {
                    // 后续页面紧接在前一页后面，不需要表头
                    // 第一页结束于copyEndRow，第二页从copyEndRow+1开始
                    int targetStartRow = copyEndRow + 1 + (page - 1) * copyRowCount;
                    log.info("复制第{}页: 从源行{}-{}复制到目标行{}-{}", 
                        page + 1, copyStartRow, copyEndRow, targetStartRow, targetStartRow + copyRowCount - 1);
                    // 只复制数据区+页脚（不包括表头）
                    copyRows(sheet, copyStartRow, copyEndRow, targetStartRow);
                    
                    // 在当前页末尾添加分页符（除了最后一页）
                    if (page < totalPages - 1) {
                        int currentPageEnd = targetStartRow + copyRowCount - 1;
                        setPageBreak(sheet, currentPageEnd);
                    }
                }
                log.info("页面复制完成，工作表总行数: {}", sheet.getLastRowNum() + 1);
            }
            
            
            
            // 8. 清除所有页面的示例数据
            for (int page = 0; page < totalPages; page++) {
                int pageDataStart;
                if (page == 0) {
                    pageDataStart = dataStartRow;  // 第一页数据起始位置
                } else {
                    // 后续页面：紧接在前一页末尾，数据区从复制区域开始
                    pageDataStart = copyEndRow + 1 + (page - 1) * copyRowCount;
                }
                clearExampleData(sheet, pageDataStart, rowsPerPage, templateType);
            }
            
            // 9. 填充表头信息
            fillHeaderInfo(sheet, templateType, projectId);
            
            // 10. 按页填充数据
            int dataIndex = 0;
            for (int page = 0; page < totalPages && dataIndex < dataList.size(); page++) {
                int pageDataStart;
                if (page == 0) {
                    pageDataStart = dataStartRow;
                } else {
                    pageDataStart = copyEndRow + 1 + (page - 1) * copyRowCount;
                }
                
                log.info("填充第{}页数据: 起始行={}, 数据索引={}", page + 1, pageDataStart, dataIndex);
                
                // 填充当前页的数据
                for (int i = 0; i < rowsPerPage && dataIndex < dataList.size(); i++, dataIndex++) {
                    fillDataRow(sheet, pageDataStart + i, dataList.get(dataIndex), templateType);
                }
                log.info("第{}页填充完成，当前数据索引={}", page + 1, dataIndex);
            }
            log.info("所有数据填充完成！");

            markLastPageBlankLine(sheet, dataList.size(), totalPages, dataStartRow,
                    rowsPerPage, copyEndRow, copyRowCount, templateType);
            
            // 11. 动态设置打印区域（数据填充完毕后设置）
            // 计算实际需要打印的最后一行（基于数据量）
            int printLastRow;
            if (totalPages == 1) {
                printLastRow = copyEndRow;  // 单页：到第一页结束 (行32，即第33行)
            } else {
                printLastRow = copyEndRow + (totalPages - 1) * copyRowCount;  // 多页
            }
            
            // 使用模板固定的列数
            int printLastCol;
            switch (templateType) {
                case TEMPLATE_SATURATED:
                    printLastCol = 11;  // 饱和: L列(0-11)
                    break;
                case TEMPLATE_NATURAL_DRIED_SATURATED:
                    printLastCol = 19;  // 天然风干饱和: T列(0-19)
                    break;
                case TEMPLATE_SUBWAY:
                default:
                    printLastCol = 23;  // 地铁: X列(0-23)
                    break;
            }
            
            log.info("设置打印区域参数: totalPages={}, copyEndRow={}, copyRowCount={}, printLastRow={}", 
                totalPages, copyEndRow, copyRowCount, printLastRow);
            
            configurePrintSettings(workbook, templateType, printLastCol, printLastRow);
            
            // 12. 填充人员信息
            ReportPersonnelInfo personnelInfo = getPersonnelInfo(projectId, approval);
            fillPersonnelInfo((HSSFWorkbook) workbook, sheet, personnelInfo, templateType, totalPages, dataStartRow, rowsPerPage, copyRowCount, copyEndRow);
            keepFirstSheetOnly(workbook);
            
            // 13. 保存文件
            String fileName = generateFileName(templateType);
            String subPath = "/soiltest/result/" + fileName;
            String fullPath = UtumConfig.getProfile() + subPath;
            
            // 确保目录存在
            File dir = new File(UtumConfig.getProfile() + "/soiltest/result");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            try (FileOutputStream fos = new FileOutputStream(fullPath)) {
                workbook.getCreationHelper().createFormulaEvaluator().evaluateAll();
                workbook.write(fos);
            }
            workbook.close();
            
            log.info("岩石单轴抗压成果表生成成功: {}", fullPath);
            
            // 返回带 /profile 前缀的URL路径供前端访问
            return "/profile" + subPath;
            
        } catch (Exception e) {
            log.error("生成岩石单轴抗压成果表失败", e);
            throw new RuntimeException("生成岩石单轴抗压成果表失败: " + e.getMessage(), e);
        }
    }

    private void configurePrintSettings(HSSFWorkbook workbook, int templateType, int printLastCol, int printLastRow) {
        Sheet sheet = workbook.getSheetAt(0);
        clearPrintNames(workbook);
        workbook.setPrintArea(0, 0, printLastCol, 0, printLastRow);
        int titleEndRow = getDataStartRow(templateType) - 1;
        sheet.setRepeatingRows(CellRangeAddress.valueOf("1:" + (titleEndRow + 1)));
        log.info("设置打印区域和重复表头成功: sheet=0, printLastCol={}, printLastRow={}, titleRows=1-{}",
                printLastCol, printLastRow + 1, titleEndRow + 1);
    }

    private void clearPrintNames(HSSFWorkbook workbook) {
        for (int i = workbook.getNumberOfNames() - 1; i >= 0; i--) {
            org.apache.poi.ss.usermodel.Name name = workbook.getNameAt(i);
            if ("Print_Area".equalsIgnoreCase(name.getNameName())
                    || "Print_Titles".equalsIgnoreCase(name.getNameName())) {
                workbook.removeName(i);
            }
        }
    }

    private void keepFirstSheetOnly(HSSFWorkbook workbook) {
        if (workbook == null || workbook.getNumberOfSheets() <= 1) {
            return;
        }
        for (int i = workbook.getNumberOfSheets() - 1; i >= 1; i--) {
            workbook.removeSheetAt(i);
        }
        workbook.setActiveSheet(0);
        workbook.setSelectedTab(0);
        log.info("岩石单轴抗压成果表仅保留第一个Sheet，避免打印模板残留Sheet");
    }
    
    /**
     * 确定模板类型
     * 规则：
     * 1. 有密度数据 → 地铁模板
     * 2. 有2种及以上状态（天然/烘干/饱和）→ 天然风干饱和模板
     * 3. 仅1种状态 → 饱和模板
     */
    private int determineTemplateType(List<UkProjectRockUniaxialOriginal> dataList) {
        boolean hasDensity = false;
        boolean hasNatural = false;
        boolean hasDried = false;
        boolean hasSaturated = false;
        
        for (UkProjectRockUniaxialOriginal data : dataList) {
            // 检查密度数据
            if (data.getNaturalDensity() != null || 
                data.getDriedDensity() != null || 
                data.getSaturatedDensity() != null) {
                hasDensity = true;
            }
            
            // 检查天然状态数据：优先识别换算后强度，兼容原强度和平均强度
            if (hasNaturalReportStrength(data)) {
                hasNatural = true;
            }

            // 检查风干状态数据：优先识别换算后强度，兼容原强度和平均强度
            if (hasDriedReportStrength(data)) {
                hasDried = true;
            }

            // 检查饱和状态数据：优先识别换算后强度，兼容原强度和平均强度
            if (hasSaturatedReportStrength(data)) {
                hasSaturated = true;
            }
        }
        
        // 有密度数据，使用地铁模板
        if (hasDensity) {
            return TEMPLATE_SUBWAY;
        }
        
        // 统计状态数量
        int stateCount = (hasNatural ? 1 : 0) + (hasDried ? 1 : 0) + (hasSaturated ? 1 : 0);
        
        // 两种及以上状态，使用天然风干饱和模板
        if (stateCount >= 2) {
            return TEMPLATE_NATURAL_DRIED_SATURATED;
        }
        
        // 默认使用饱和模板
        return TEMPLATE_SATURATED;
    }

    private void updateSaturatedTemplateStrengthTitle(Sheet sheet, int templateType,
                                                      List<UkProjectRockUniaxialOriginal> dataList) {
        if (templateType != TEMPLATE_SATURATED) {
            return;
        }
        String strengthType = resolveSingleStrengthType(dataList);
        setCellValue(sheet, SATURATED_TEMPLATE_STRENGTH_TITLE_ROW, SATURATED_TEMPLATE_STRENGTH_TITLE_COL,
                strengthType + "单轴抗压强度(MPa)");
        log.info("饱和模板强度表头按实际数据类型更新为: {}单轴抗压强度(MPa)", strengthType);
    }

    private String resolveSingleStrengthType(List<UkProjectRockUniaxialOriginal> dataList) {
        boolean hasNatural = false;
        boolean hasDried = false;
        boolean hasSaturated = false;

        for (UkProjectRockUniaxialOriginal data : dataList) {
            if (hasNaturalReportStrength(data)) {
                hasNatural = true;
            }
            if (hasDriedReportStrength(data)) {
                hasDried = true;
            }
            if (hasSaturatedReportStrength(data)) {
                hasSaturated = true;
            }
        }

        if (hasSaturated) {
            return "饱和";
        }
        if (hasNatural) {
            return "天然";
        }
        if (hasDried) {
            return "烘干";
        }
        return "饱和";
    }
    
    /**
     * 获取模板路径
     */
    private String getTemplatePath(int templateType) {
        switch (templateType) {
            case TEMPLATE_SUBWAY:
                return TEMPLATE_PATH_SUBWAY;
            case TEMPLATE_NATURAL_DRIED_SATURATED:
                return TEMPLATE_PATH_NATURAL_DRIED_SATURATED;
            case TEMPLATE_SATURATED:
            default:
                return TEMPLATE_PATH_SATURATED;
        }
    }
    
    /**
     * 获取数据起始行（0-indexed）
     */
    private int getDataStartRow(int templateType) {
        switch (templateType) {
            case TEMPLATE_SATURATED:
                return 9;  // 饱和模板从第10行开始（0-indexed: 9）
            case TEMPLATE_NATURAL_DRIED_SATURATED:
            case TEMPLATE_SUBWAY:
            default:
                return 8;  // 天然风干饱和和地铁模板从第9行开始（0-indexed: 8）
        }
    }
    
    /**
     * 获取每页数据行数
     * 饱和模板: 行9-25 = 17行
     * 天然风干饱和/地铁模板: 行8-27 = 20行
     */
    private int getRowsPerPage(int templateType) {
        switch (templateType) {
            case TEMPLATE_SATURATED:
                return 17;  // 饱和模板每页17行数据
            case TEMPLATE_NATURAL_DRIED_SATURATED:
            case TEMPLATE_SUBWAY:
            default:
                return 20;  // 天然风干饱和和地铁模板每页20行数据
        }
    }
    
    /**
     * 获取页脚起始行（0-indexed）
     */
    private int getFooterStartRow(int templateType) {
        switch (templateType) {
            case TEMPLATE_SATURATED:
                return 26;  // 饱和模板页脚从第27行开始
            case TEMPLATE_NATURAL_DRIED_SATURATED:
            case TEMPLATE_SUBWAY:
            default:
                return 28;  // 天然风干饱和和地铁模板页脚从第29行开始
        }
    }
    
    /**
     * 获取页脚行数
     */
    private int getFooterRows(int templateType) {
        switch (templateType) {
            case TEMPLATE_SATURATED:
                return 8;   // 饱和模板8行页脚
            case TEMPLATE_NATURAL_DRIED_SATURATED:
            case TEMPLATE_SUBWAY:
            default:
                return 5;   // 天然风干饱和和地铁模板5行页脚
        }
    }
    
    /**
     * 复制行（包括样式、内容和合并单元格）
     * 
     * @param sheet 工作表
     * @param sourceStartRow 源起始行（0-indexed）
     * @param sourceEndRow 源结束行（0-indexed，包含）
     * @param targetStartRow 目标起始行（0-indexed）
     */
    private void copyRows(Sheet sheet, int sourceStartRow, int sourceEndRow, int targetStartRow) {
        int rowOffset = targetStartRow - sourceStartRow;
        
        // 1. 复制行数据和样式
        for (int i = 0; i <= sourceEndRow - sourceStartRow; i++) {
            Row sourceRow = sheet.getRow(sourceStartRow + i);
            Row targetRow = sheet.getRow(targetStartRow + i);
            if (targetRow == null) {
                targetRow = sheet.createRow(targetStartRow + i);
            }
            
            if (sourceRow == null) {
                continue;
            }
            
            // 复制行高
            targetRow.setHeight(sourceRow.getHeight());
            
            // 复制单元格
            for (int j = 0; j < sourceRow.getLastCellNum(); j++) {
                Cell sourceCell = sourceRow.getCell(j);
                Cell targetCell = targetRow.getCell(j);
                if (targetCell == null) {
                    targetCell = targetRow.createCell(j);
                }
                
                if (sourceCell == null) {
                    continue;
                }
                
                // 复制样式
                targetCell.setCellStyle(sourceCell.getCellStyle());
                
                // 复制值
                switch (sourceCell.getCellType()) {
                    case STRING:
                        targetCell.setCellValue(sourceCell.getStringCellValue());
                        break;
                    case NUMERIC:
                        targetCell.setCellValue(sourceCell.getNumericCellValue());
                        break;
                    case BOOLEAN:
                        targetCell.setCellValue(sourceCell.getBooleanCellValue());
                        break;
                    case FORMULA:
                        String adjustedFormula = adjustFormula(sourceCell.getCellFormula(), rowOffset);
                        targetCell.setCellFormula(adjustedFormula);
                        break;
                    case BLANK:
                        targetCell.setBlank();
                        break;
                    default:
                        break;
                }
            }
        }
        
        // 2. 复制合并单元格区域
        List<CellRangeAddress> mergedRegions = new ArrayList<>();
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            // 检查是否在源行范围内
            if (region.getFirstRow() >= sourceStartRow && region.getLastRow() <= sourceEndRow) {
                // 创建新的合并区域，偏移到目标位置
                CellRangeAddress newRegion = new CellRangeAddress(
                    region.getFirstRow() + rowOffset,
                    region.getLastRow() + rowOffset,
                    region.getFirstColumn(),
                    region.getLastColumn()
                );
                mergedRegions.add(newRegion);
            }
        }
        // 添加新的合并区域
        for (CellRangeAddress region : mergedRegions) {
            sheet.addMergedRegion(region);
        }
    }
    
    /**
     * 调整公式中的单元格行引用
     * 例如: AVERAGE(G10,H10,I10) + rowOffset=25 → AVERAGE(G35,H35,I35)
     * 支持绝对引用($)和相对引用
     * 
     * @param formula 原始公式字符串
     * @param rowOffset 行偏移量
     * @return 调整后的公式字符串
     */
    private String adjustFormula(String formula, int rowOffset) {
        // 匹配单元格引用: 可选$+列字母(1-3个)+可选$+行数字
        Pattern pattern = Pattern.compile("(\\$?[A-Z]{1,3})(\\$?)(\\d+)");
        Matcher matcher = pattern.matcher(formula);
        StringBuffer result = new StringBuffer();
        
        while (matcher.find()) {
            String colPart = matcher.group(1);    // 列部分（如 $A 或 G）
            String rowDollar = matcher.group(2);   // 行绝对引用标记($) 
            int rowNum = Integer.parseInt(matcher.group(3));
            
            // 只调整非绝对行引用（没有$的）
            if (rowDollar.isEmpty()) {
                rowNum += rowOffset;
            }
            
            matcher.appendReplacement(result, 
                Matcher.quoteReplacement(colPart + rowDollar + rowNum));
        }
        matcher.appendTail(result);
        
        return result.toString();
    }
    
    /**
     * 在指定行之后添加分页符
     * 
     * @param sheet 工作表
     * @param rowIndex 行索引（0-indexed）
     */
    private void setPageBreak(Sheet sheet, int rowIndex) {
        sheet.setRowBreak(rowIndex);
        log.info("在行{}之后添加分页符 (0-indexed: {})", rowIndex + 1, rowIndex);
    }
    
    /**
     * 清理模板中的多余行，只保留最小可复制页
     * 
     * @param sheet 工作表
     * @param workbook 工作簿
     * @param keepRows 保留的行数
     */
    private void cleanupExtraRows(Sheet sheet, Workbook workbook, int keepRows) {
        int lastRowNum = sheet.getLastRowNum();
        
        // 1. 删除超出范围的合并单元格
        List<Integer> removeIndices = new ArrayList<>();
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            if (region.getFirstRow() >= keepRows || region.getLastRow() >= keepRows) {
                removeIndices.add(i);
            }
        }
        // 从后向前删除
        for (int i = removeIndices.size() - 1; i >= 0; i--) {
            sheet.removeMergedRegion(removeIndices.get(i));
        }
        log.info("删除多余合并单元格: {}个", removeIndices.size());
        
        // 2. 删除多余行（从后向前删除）
        int removedRows = 0;
        for (int i = lastRowNum; i >= keepRows; i--) {
            Row row = sheet.getRow(i);
            if (row != null) {
                sheet.removeRow(row);
                removedRows++;
            }
        }
        log.info("删除多余行: {}行", removedRows);
        
        // 3. 清除原有的分页符
        int[] rowBreaks = sheet.getRowBreaks();
        for (int rowBreak : rowBreaks) {
            sheet.removeRowBreak(rowBreak);
        }
        if (rowBreaks.length > 0) {
            log.info("清除原有分页符: {}个", rowBreaks.length);
        }
        
        // 注意: 不修改打印区域，保持模板原有设置
    }


    /**
     * 清理示例数据
     */
    private void clearExampleData(Sheet sheet, int startRow, int rows, int templateType) {
        // 根据模板类型确定需要清理的列数
        int maxCol;
        switch (templateType) {
            case TEMPLATE_SATURATED:
                maxCol = 12;  // 饱和: A-L列
                break;
            case TEMPLATE_NATURAL_DRIED_SATURATED:
                maxCol = 20;  // 天然风干饱和: A-T列
                break;
            case TEMPLATE_SUBWAY:
            default:
                maxCol = 25;  // 地铁: A-Y列
                break;
        }
        
        for (int i = 0; i < rows; i++) {
            Row row = sheet.getRow(startRow + i);
            if (row != null) {
                for (int j = 0; j < maxCol; j++) {
                    Cell cell = row.getCell(j);
                    if (cell != null && cell.getCellType() != CellType.FORMULA) {
                        cell.setBlank();
                    }
                }
            }
        }
    }

    private void markLastPageBlankLine(Sheet sheet, int totalDataCount, int totalPages, int dataStartRow,
                                       int rowsPerPage, int copyEndRow, int copyRowCount, int templateType) {
        int lastPageDataCount = totalDataCount % rowsPerPage;
        if (lastPageDataCount == 0) {
            return;
        }

        int lastPageDataStartRow = totalPages == 1
                ? dataStartRow
                : copyEndRow + 1 + (totalPages - 2) * copyRowCount;
        int blankRowIndex = lastPageDataStartRow + lastPageDataCount;
        markBlankLine(sheet, blankRowIndex, 0, getDataLastCol(templateType));
    }

    private int getDataLastCol(int templateType) {
        switch (templateType) {
            case TEMPLATE_SATURATED:
                return 11;
            case TEMPLATE_NATURAL_DRIED_SATURATED:
                return 19;
            case TEMPLATE_SUBWAY:
            default:
                return 23;
        }
    }

    private void markBlankLine(Sheet sheet, int rowIndex, int firstCol, int lastCol) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }

        removeMergedRegions(sheet, rowIndex, firstCol, lastCol);

        CellStyle markerStyle = createBlankLineStyle(
                sheet.getWorkbook(),
                getOrCreateCell(row, firstCol).getCellStyle()
        );

        for (int col = firstCol; col <= lastCol; col++) {
            Cell cell = getOrCreateCell(row, col);
            cell.setBlank();
            cell.setCellStyle(markerStyle);
        }

        Cell firstCell = getOrCreateCell(row, firstCol);
        firstCell.setCellValue("以下空白");
        firstCell.setCellStyle(markerStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, firstCol, lastCol));
    }

    private Cell getOrCreateCell(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        return cell;
    }

    private CellStyle createBlankLineStyle(Workbook workbook, CellStyle baseStyle) {
        CellStyle style = workbook.createCellStyle();
        if (baseStyle != null) {
            style.cloneStyleFrom(baseStyle);
        }
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private void removeMergedRegions(Sheet sheet, int rowIndex, int firstCol, int lastCol) {
        List<Integer> removeIndices = new ArrayList<>();
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            boolean rowIntersects = region.getFirstRow() <= rowIndex && region.getLastRow() >= rowIndex;
            boolean colIntersects = region.getFirstColumn() <= lastCol && region.getLastColumn() >= firstCol;
            if (rowIntersects && colIntersects) {
                removeIndices.add(i);
            }
        }
        for (int i = removeIndices.size() - 1; i >= 0; i--) {
            sheet.removeMergedRegion(removeIndices.get(i));
        }
    }
    
    /**
     * 填充表头信息
     * @param projectId 项目ID
     */
    private void fillHeaderInfo(Sheet sheet, int templateType, String projectId) {
        GeoReportHeaderConfig headerConfig = headerConfigService.selectEffectiveConfig(projectId, GeoReportHeaderConfigServiceImpl.ROCK_UNIAXIAL_BUSINESS_TYPE);
        String entrustingOrg = headerConfig != null && headerConfig.getEntrustingOrganization() != null ? headerConfig.getEntrustingOrganization() : "";
        String projectName = headerConfig != null && headerConfig.getProjectName() != null ? headerConfig.getProjectName() : "";
        String testNumber = headerConfig != null && headerConfig.getTestNumber() != null ? headerConfig.getTestNumber() : "";
        String reportDate = headerConfig != null && headerConfig.getReportDate() != null ? headerConfig.getReportDate() : "";

        switch (templateType) {
            case TEMPLATE_SATURATED:
                setCellValue(sheet, 4, 1, entrustingOrg);
                setCellValue(sheet, 4, 8, testNumber);
                setCellValue(sheet, SATURATED_PROJECT_NAME_ROW, SATURATED_PROJECT_NAME_FIRST_COL, projectName);
                adjustSaturatedProjectNameLayout(sheet, projectName);
                setCellValue(sheet, 5, 8, reportDate);
                break;

            case TEMPLATE_NATURAL_DRIED_SATURATED:
                setCellValue(sheet, 0, 1, projectName);
                setCellValue(sheet, 3, 1, entrustingOrg);
                setCellValue(sheet, 3, 17, testNumber);
                setCellValue(sheet, 4, 1, projectName);
                setCellValue(sheet, 4, 17, reportDate);
                break;

            case TEMPLATE_SUBWAY:
                setCellValue(sheet, 0, 0, projectName);
                setCellValue(sheet, 4, 0, "委托单位:" + entrustingOrg);
                setCellValue(sheet, 4, 9, "试验编号：" + testNumber);
                setCellValue(sheet, 4, 20, "报告日期: " + reportDate);
                break;
        }
    }

    private void adjustSaturatedProjectNameLayout(Sheet sheet, String projectName) {
        if (projectName == null || projectName.isEmpty()) {
            return;
        }

        Row row = sheet.getRow(SATURATED_PROJECT_NAME_ROW);
        if (row == null) {
            row = sheet.createRow(SATURATED_PROJECT_NAME_ROW);
        }
        Cell cell = row.getCell(SATURATED_PROJECT_NAME_FIRST_COL);
        if (cell == null) {
            cell = row.createCell(SATURATED_PROJECT_NAME_FIRST_COL);
        }

        CellStyle wrappedStyle = sheet.getWorkbook().createCellStyle();
        wrappedStyle.cloneStyleFrom(cell.getCellStyle());
        wrappedStyle.setWrapText(true);
        wrappedStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cell.setCellStyle(wrappedStyle);

        double availableWidth = 0D;
        for (int column = SATURATED_PROJECT_NAME_FIRST_COL;
             column <= SATURATED_PROJECT_NAME_LAST_COL; column++) {
            availableWidth += sheet.getColumnWidth(column) / 256D;
        }
        availableWidth = Math.max(1D, availableWidth - SATURATED_PROJECT_NAME_WIDTH_PADDING);

        int requiredLines = calculateWrappedLineCount(projectName, availableWidth);
        Font font = sheet.getWorkbook().getFontAt(wrappedStyle.getFontIndex());
        float requiredHeight = requiredLines * font.getFontHeightInPoints() * PROJECT_NAME_LINE_HEIGHT_FACTOR;
        float roundedHeight = (float) (Math.ceil(requiredHeight * 4D) / 4D);
        if (roundedHeight > row.getHeightInPoints()) {
            row.setHeightInPoints(roundedHeight);
        }
    }

    private int calculateWrappedLineCount(String value, double availableWidth) {
        int lines = 0;
        for (String explicitLine : value.split("\\R", -1)) {
            double displayWidth = explicitLine.codePoints()
                    .mapToDouble(this::characterDisplayWidth)
                    .sum();
            lines += Math.max(1, (int) Math.ceil(displayWidth / availableWidth));
        }
        return Math.max(1, lines);
    }

    private double characterDisplayWidth(int codePoint) {
        if (codePoint == '\t') {
            return 4D;
        }
        if (codePoint <= 0x7F) {
            return 1D;
        }
        Character.UnicodeScript script = Character.UnicodeScript.of(codePoint);
        if (script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA
                || script == Character.UnicodeScript.HANGUL
                || codePoint >= 0x2E80) {
            return 2D;
        }
        return 1D;
    }
    
    /**
     * 填充数据行
     */
    private void fillDataRow(Sheet sheet, int rowIndex, UkProjectRockUniaxialOriginal data, int templateType) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        
        switch (templateType) {
            case TEMPLATE_SATURATED:
                fillDataRowSaturated(row, data);
                break;
            case TEMPLATE_NATURAL_DRIED_SATURATED:
                fillDataRowNaturalDriedSaturated(row, data);
                break;
            case TEMPLATE_SUBWAY:
                fillDataRowSubway(row, data);
                break;
        }
    }

    private boolean hasNaturalReportStrength(UkProjectRockUniaxialOriginal data) {
        return hasAny(
                data.getNaturalConvertedStrength1(), data.getNaturalConvertedStrength2(), data.getNaturalConvertedStrength3(),
                data.getNaturalStrength1(), data.getNaturalStrength2(), data.getNaturalStrength3(),
                data.getNaturalAvgStrength()
        );
    }

    private boolean hasDriedReportStrength(UkProjectRockUniaxialOriginal data) {
        return hasAny(
                data.getDriedConvertedStrength1(), data.getDriedConvertedStrength2(), data.getDriedConvertedStrength3(),
                data.getDriedStrength1(), data.getDriedStrength2(), data.getDriedStrength3(),
                data.getDriedAvgStrength()
        );
    }

    private boolean hasSaturatedReportStrength(UkProjectRockUniaxialOriginal data) {
        return hasAny(
                data.getSaturatedConvertedStrength1(), data.getSaturatedConvertedStrength2(), data.getSaturatedConvertedStrength3(),
                data.getSaturatedStrength1(), data.getSaturatedStrength2(), data.getSaturatedStrength3(),
                data.getSaturatedAvgStrength()
        );
    }

    private boolean hasAny(BigDecimal... values) {
        for (BigDecimal value : values) {
            if (value != null) {
                return true;
            }
        }
        return false;
    }

    private BigDecimal preferConverted(BigDecimal convertedValue, BigDecimal originalValue) {
        return convertedValue != null ? convertedValue : originalValue;
    }

    private BigDecimal getNaturalReportStrength1(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getNaturalConvertedStrength1(), data.getNaturalStrength1());
    }

    private BigDecimal getNaturalReportStrength2(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getNaturalConvertedStrength2(), data.getNaturalStrength2());
    }

    private BigDecimal getNaturalReportStrength3(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getNaturalConvertedStrength3(), data.getNaturalStrength3());
    }

    private BigDecimal getDriedReportStrength1(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getDriedConvertedStrength1(), data.getDriedStrength1());
    }

    private BigDecimal getDriedReportStrength2(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getDriedConvertedStrength2(), data.getDriedStrength2());
    }

    private BigDecimal getDriedReportStrength3(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getDriedConvertedStrength3(), data.getDriedStrength3());
    }

    private BigDecimal getSaturatedReportStrength1(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getSaturatedConvertedStrength1(), data.getSaturatedStrength1());
    }

    private BigDecimal getSaturatedReportStrength2(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getSaturatedConvertedStrength2(), data.getSaturatedStrength2());
    }

    private BigDecimal getSaturatedReportStrength3(UkProjectRockUniaxialOriginal data) {
        return preferConverted(data.getSaturatedConvertedStrength3(), data.getSaturatedStrength3());
    }
    
    /**
     * 填充饱和模板数据行
     * 注意：饱和模板是通用单一强度模板，填充任意有值的强度类型（天然/烘干/饱和）
     */
    private void fillDataRowSaturated(Row row, UkProjectRockUniaxialOriginal data) {
        setCellValue(row, 0, data.getSampleNo());           // 试样编号
        setCellValue(row, 1, data.getFieldNo());            // 钻孔编号
        setCellValue(row, 2, data.getSampleDepth());        // 取样深度
        setCellValue(row, 3, formatFieldNameForWrap(data.getFieldName())); // 野外定名（自动换行处理）
        setCellValue(row, 4, data.getRockColor());          // 颜色
        setCellValue(row, 5, "2:1");                        // 高径比（固定）
        
        // 优先级：饱和 > 天然 > 烘干；同一状态内优先使用用户录入的换算后强度
        BigDecimal strength1 = null, strength2 = null, strength3 = null, avgStrength = null;

        if (hasSaturatedReportStrength(data)) {
            strength1 = getSaturatedReportStrength1(data);
            strength2 = getSaturatedReportStrength2(data);
            strength3 = getSaturatedReportStrength3(data);
            avgStrength = data.getSaturatedAvgStrength();
        } else if (hasNaturalReportStrength(data)) {
            strength1 = getNaturalReportStrength1(data);
            strength2 = getNaturalReportStrength2(data);
            strength3 = getNaturalReportStrength3(data);
            avgStrength = data.getNaturalAvgStrength();
        } else if (hasDriedReportStrength(data)) {
            strength1 = getDriedReportStrength1(data);
            strength2 = getDriedReportStrength2(data);
            strength3 = getDriedReportStrength3(data);
            avgStrength = data.getDriedAvgStrength();
        }
        
        setCellDecimalValue(row, 6, strength1);   // 强度单值1
        setCellDecimalValue(row, 7, strength2);   // 强度单值2
        setCellDecimalValue(row, 8, strength3);   // 强度单值3
        setCellDecimalValue(row, 9, avgStrength); // 用户录入平均强度时以录入值为准
        setCellValue(row, 10, data.getRemark());  // 备注
        
        log.debug("填充饱和模板数据: 样本={}, 强度1={}, 强度2={}, 强度3={}, 平均={}", 
            data.getSampleNo(), strength1, strength2, strength3, avgStrength);
    }
    
    /**
     * 填充天然风干饱和模板数据行
     */
    private void fillDataRowNaturalDriedSaturated(Row row, UkProjectRockUniaxialOriginal data) {
        setCellValue(row, 0, data.getSampleNo());           // 试样编号
        setCellValue(row, 1, data.getFieldNo());            // 钻孔编号
        setCellValue(row, 2, data.getSampleDepth());        // 取样深度
        setCellValue(row, 3, formatFieldNameForWrap(data.getFieldName())); // 野外定名（自动换行处理）
        setCellValue(row, 4, data.getRockColor());          // 颜色
        setCellValue(row, 5, "2:1");                        // 高径比
        
        // 天然强度，优先使用用户录入的换算后强度
        setCellDecimalValue(row, 6, getNaturalReportStrength1(data));
        setCellDecimalValue(row, 7, getNaturalReportStrength2(data));
        setCellDecimalValue(row, 8, getNaturalReportStrength3(data));
        setCellDecimalValue(row, 9, data.getNaturalAvgStrength());

        // 烘干强度，优先使用用户录入的换算后强度
        setCellDecimalValue(row, 10, getDriedReportStrength1(data));
        setCellDecimalValue(row, 11, getDriedReportStrength2(data));
        setCellDecimalValue(row, 12, getDriedReportStrength3(data));
        setCellDecimalValue(row, 13, data.getDriedAvgStrength());

        // 饱和强度，优先使用用户录入的换算后强度
        setCellDecimalValue(row, 14, getSaturatedReportStrength1(data));
        setCellDecimalValue(row, 15, getSaturatedReportStrength2(data));
        setCellDecimalValue(row, 16, getSaturatedReportStrength3(data));
        setCellDecimalValue(row, 17, data.getSaturatedAvgStrength());
        
        // 软化系数（饱和/天然）
        if (data.getSaturatedAvgStrength() != null && data.getNaturalAvgStrength() != null 
            && data.getNaturalAvgStrength().compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal softeningCoeff = data.getSaturatedAvgStrength()
                .divide(data.getNaturalAvgStrength(), 4, BigDecimal.ROUND_HALF_UP);
            CellValueHelper.setCellValueWithDecimalPlaces(row, 18, softeningCoeff, 2);
        }
        
        setCellValue(row, 19, data.getRemark());            // 备注
    }
    
    /**
     * 填充地铁模板数据行
     */
    private void fillDataRowSubway(Row row, UkProjectRockUniaxialOriginal data) {
        setCellValue(row, 0, data.getSampleNo());           // 试样编号
        setCellValue(row, 1, data.getFieldNo());            // 野外编号
        setCellValue(row, 2, data.getSampleDepth());        // 取样深度
        setCellValue(row, 3, formatFieldNameForWrap(data.getFieldName())); // 野外定名（自动换行处理）
        setCellValue(row, 4, data.getRockColor());          // 岩石颜色
        setCellValue(row, 5, "2:1");                        // 高径比
        // 列6: 含水率（空）
        setCellDecimalValue(row, 7, data.getNaturalDensity());    // 天然密度
        setCellDecimalValue(row, 8, data.getDriedDensity());      // 烘干密度
        setCellDecimalValue(row, 9, data.getSaturatedDensity());  // 饱和密度
        
        // 天然强度，优先使用用户录入的换算后强度
        setCellDecimalValue(row, 10, getNaturalReportStrength1(data));
        setCellDecimalValue(row, 11, getNaturalReportStrength2(data));
        setCellDecimalValue(row, 12, getNaturalReportStrength3(data));
        setCellDecimalValue(row, 13, data.getNaturalAvgStrength());

        // 烘干强度，优先使用用户录入的换算后强度
        setCellDecimalValue(row, 14, getDriedReportStrength1(data));
        setCellDecimalValue(row, 15, getDriedReportStrength2(data));
        setCellDecimalValue(row, 16, getDriedReportStrength3(data));
        setCellDecimalValue(row, 17, data.getDriedAvgStrength());

        // 饱和强度，优先使用用户录入的换算后强度
        setCellDecimalValue(row, 18, getSaturatedReportStrength1(data));
        setCellDecimalValue(row, 19, getSaturatedReportStrength2(data));
        setCellDecimalValue(row, 20, getSaturatedReportStrength3(data));
        setCellDecimalValue(row, 21, data.getSaturatedAvgStrength());
        
        // 软化系数
        if (data.getSaturatedAvgStrength() != null && data.getNaturalAvgStrength() != null 
            && data.getNaturalAvgStrength().compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal softeningCoeff = data.getSaturatedAvgStrength()
                .divide(data.getNaturalAvgStrength(), 4, BigDecimal.ROUND_HALF_UP);
            CellValueHelper.setCellValueWithDecimalPlaces(row, 22, softeningCoeff, 2);
        }
        
        setCellValue(row, 23, data.getRemark());            // 备注
    }
    
    /**
     * 设置单元格字符串值
     */
    private void setCellValue(Row row, int colIndex, String value) {
        if (value != null && !value.isEmpty()) {
            Cell cell = row.getCell(colIndex);
            if (cell == null) {
                cell = row.createCell(colIndex);
            }
            cell.setCellValue(value);
            // 确保如果包含换行符，单元格开启了自动换行
            if (value.contains("\n")) {
                CellStyle style = cell.getCellStyle();
                if (style != null && !style.getWrapText()) {
                    style.setWrapText(true);
                }
            }
        }
    }

    /**
     * 格式化野外定名，超过一定长度且包含“风化”时进行换行
     */
    private String formatFieldNameForWrap(String fieldName) {
        if (fieldName == null || fieldName.isEmpty()) {
            return fieldName;
        }
        // 当长度达到6个字符（超出模板单行宽度预期）且包含“风化”时，在“风化”后插入换行符
        if (fieldName.length() >= 6 && fieldName.contains("风化")) {
            int index = fieldName.indexOf("风化") + 2;
            if (index < fieldName.length()) {
                return fieldName.substring(0, index) + "\n" + fieldName.substring(index);
            }
        }
        return fieldName;
    }
    
    /**
     * 设置单元格字符串值（sheet级别）
     */
    private void setCellValue(Sheet sheet, int rowIndex, int colIndex, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        cell.setCellValue(value != null ? value : "");
    }
    
    /**
     * 设置单元格数值
     */
    private void setCellDecimalValue(Row row, int colIndex, BigDecimal value) {
        if (value != null) {
            Cell cell = row.getCell(colIndex);
            if (cell == null) {
                cell = row.createCell(colIndex);
            }
            CellValueHelper.setCellValueWithSignificantDigits(
                    value,
                    RESULT_SIGNIFICANT_DIGITS,
                    RoundingMode.HALF_UP,
                    cell
            );
        }
    }
    
    /**
     * 生成文件名
     */
    private String generateFileName(int templateType) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        String templateName;
        switch (templateType) {
            case TEMPLATE_SUBWAY:
                templateName = "地铁";
                break;
            case TEMPLATE_NATURAL_DRIED_SATURATED:
                templateName = "天然风干饱和";
                break;
            case TEMPLATE_SATURATED:
            default:
                templateName = "饱和";
                break;
        }
        return "岩石单轴抗压_" + templateName + "_" + timestamp + ".xls";
    }
    
    /**
     * 获取人员信息
     * approval为null时（发起审批场景），不查询数据库
     */
    private ReportPersonnelInfo getPersonnelInfo(String projectId, GeoResultApproval approval) {
        ReportPersonnelInfo personnelInfo = new ReportPersonnelInfo();
        if (approval != null) {
            personnelInfo = buildPersonnelInfoFromApproval(approval);
        }
        // 项目负责人姓名和签名仅在审批完全通过后（auditStatus=4）才填入
        if (approval != null && Integer.valueOf(4).equals(approval.getAuditStatus())) {
            ReportPersonnelInfo leaderInfo = batchMapper.selectProjectLeaders(projectId);
            if (leaderInfo != null) {
                personnelInfo.setFirstLeaderName(leaderInfo.getFirstLeaderName());
                personnelInfo.setSecondLeaderName(leaderInfo.getSecondLeaderName());
                if (leaderInfo.getFirstLeaderSign() != null) {
                    personnelInfo.setFirstLeaderSign(com.utum.soiltest.util.PersonnelSignHelper.resolveSignPath(leaderInfo.getFirstLeaderSign()));
                }
                if (leaderInfo.getSecondLeaderSign() != null) {
                    personnelInfo.setSecondLeaderSign(com.utum.soiltest.util.PersonnelSignHelper.resolveSignPath(leaderInfo.getSecondLeaderSign()));
                }
            }
        }
        return personnelInfo;
    }

    private ReportPersonnelInfo buildPersonnelInfoFromApproval(GeoResultApproval approval) {
        ReportPersonnelInfo info = new ReportPersonnelInfo();
        // 岩石单轴(业务类型2)对应岩石试验角色 rock_tester
        info.setTesterName(approval.getRockTesterName());
        info.setCheckerName(approval.getCheckerName());
        info.setAuditorName(approval.getAuditorName());
        info.setAuthorizeName(approval.getAuthorizeName());
        info.setReviewerName(approval.getReviewerName());
        info.setApproverName(approval.getApproverName());

        // 查询各角色的电子签名
        com.utum.soiltest.domain.vo.EntrustUserSign sign;
        if (approval.getRockTesterId() != null) {
            sign = batchMapper.getUserSign(approval.getRockTesterId());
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
     * 填充人员信息到页脚
     * 同时在姓名右侧添加电子签名图片
     * 位置和签名偏移量由 SIGNATURE_CONFIGS 配置驱动
     */
    private void fillPersonnelInfo(HSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info, int templateType,
                                   int totalPages, int dataStartRow, int rowsPerPage, 
                                   int copyRowCount, int copyEndRow) {
        if (info == null) return;
        
        SignatureLayoutConfig cfg = SIGNATURE_CONFIGS.getOrDefault(templateType, SIGNATURE_CONFIGS.get(TEMPLATE_SUBWAY));
        
        String approverName = info.getApproverName() != null ? info.getApproverName() : info.getReviewerName();
        String approverSign = info.getApproverSign();
        
        // 填充第一页页脚并添加签名图片
        fillPagePersonnel(workbook, sheet, info, cfg, approverName, approverSign, 0);
        
        // 后续页面人员填充
        for (int page = 1; page < totalPages; page++) {
            int pageStartRow = copyEndRow + 1 + (page - 1) * copyRowCount;
            int rowOffset = pageStartRow - dataStartRow;
            fillPagePersonnel(workbook, sheet, info, cfg, approverName, approverSign, rowOffset);
        }
    }
    
    /**
     * 填充单页人员信息和签名图片
     */
    private void fillPagePersonnel(HSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info,
                                   SignatureLayoutConfig cfg, String approverName, String approverSign, int rowOffset) {
        boolean hasSecondLeader = hasText(info.getSecondLeaderName());

        // 填充姓名
        appendCellValue(sheet, cfg.firstLeaderRow + rowOffset, cfg.firstLeaderCol, info.getFirstLeaderName());
        setCellValue(sheet, cfg.secondLeaderRow + rowOffset, cfg.secondLeaderCol, hasSecondLeader ? info.getSecondLeaderName() : "");
        appendCellValue(sheet, cfg.testerRow + rowOffset, cfg.testerCol, info.getTesterName());
        appendCellValue(sheet, cfg.checkerRow + rowOffset, cfg.checkerCol, info.getCheckerName());
        appendCellValue(sheet, cfg.auditorRow + rowOffset, cfg.auditorCol, info.getAuditorName());
        appendCellValue(sheet, cfg.authorizeRow + rowOffset, cfg.authorizeCol, info.getAuthorizeName());
        appendCellValue(sheet, cfg.approverRow + rowOffset, cfg.approverCol, approverName);
        
        // 添加签名图片（传入X和Y偏移）
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getFirstLeaderSign(), cfg.firstLeaderCol, cfg.firstLeaderRow + rowOffset, cfg.signHeight, cfg.firstLeaderSign.x, cfg.firstLeaderSign.y);
        if (hasSecondLeader) {
            PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getSecondLeaderSign(), cfg.secondLeaderCol, cfg.secondLeaderRow + rowOffset, cfg.signHeight, cfg.secondLeaderSign.x, cfg.secondLeaderSign.y);
        }
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getTesterSign(), cfg.testerCol, cfg.testerRow + rowOffset, cfg.signHeight, cfg.testerSign.x, cfg.testerSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getCheckerSign(), cfg.checkerCol, cfg.checkerRow + rowOffset, cfg.signHeight, cfg.checkerSign.x, cfg.checkerSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getAuditorSign(), cfg.auditorCol, cfg.auditorRow + rowOffset, cfg.signHeight, cfg.auditorSign.x, cfg.auditorSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getAuthorizeSign(), cfg.authorizeCol, cfg.authorizeRow + rowOffset, cfg.signHeight, cfg.authorizeSign.x, cfg.authorizeSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, approverSign, cfg.approverCol, cfg.approverRow + rowOffset, cfg.signHeight, cfg.approverSign.x, cfg.approverSign.y);
    }
    
    /**
     * 追加值到单元格
     */
    private void appendCellValue(Sheet sheet, int rowIndex, int colIndex, String value) {
        if (value == null || value.isEmpty()) return;
        Row row = sheet.getRow(rowIndex);
        if (row == null) row = sheet.createRow(rowIndex);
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

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    /**
     * 在已生成的文件上填充人员签名（不重新生成数据）
     * 
     * @param existingFilePath 已有文件的 /profile 路径
     * @param approval 审批记录（包含人员信息）
     * @return 填充签名后的文件路径（覆盖原文件）
     */
    public String signExistingReport(String existingFilePath, GeoResultApproval approval) {
        if (existingFilePath == null || existingFilePath.isEmpty()) {
            log.warn("岩石单轴填充人员签名：文件路径为空，跳过");
            return existingFilePath;
        }
        
        String realPath = UtumConfig.getProfile() + existingFilePath.replace("/profile", "");
        File file = new File(realPath);
        if (!file.exists()) {
            log.warn("岩石单轴填充人员签名：文件不存在: {}", realPath);
            return existingFilePath;
        }
        
        try {
            // 1. 打开已有 XLS 文件
            HSSFWorkbook workbook;
            try (FileInputStream fis = new FileInputStream(realPath)) {
                workbook = new HSSFWorkbook(fis);
            }
            Sheet sheet = workbook.getSheetAt(0);
            
            // 2. 检测模板类型（通过文件名或列数）
            int templateType = detectTemplateType(realPath, sheet);
            
            // 3. 获取分页参数并计算总页数
            int dataStartRow = getDataStartRow(templateType);
            int rowsPerPage = getRowsPerPage(templateType);
            int footerStartRow = getFooterStartRow(templateType);
            int footerRows = getFooterRows(templateType);
            int copyStartRow = dataStartRow;
            int copyEndRow = footerStartRow + footerRows - 1;
            int copyRowCount = copyEndRow - copyStartRow + 1;
            
            int lastRowNum = sheet.getLastRowNum();
            int totalPages;
            if (lastRowNum <= copyEndRow) {
                totalPages = 1;
            } else {
                totalPages = 1 + (int) Math.ceil((lastRowNum - copyEndRow) / (double) copyRowCount);
            }
            
            // 4. 获取人员信息
            String projectId = approval.getProjectId();
            ReportPersonnelInfo personnelInfo = getPersonnelInfo(projectId, approval);
            
            // 5. 填充人员信息到每页页脚
            fillPersonnelInfo(workbook, sheet, personnelInfo, templateType, totalPages, dataStartRow, rowsPerPage, copyRowCount, copyEndRow);
            
            // 6. 覆盖保存原文件
            try (FileOutputStream fos = new FileOutputStream(realPath)) {
                workbook.write(fos);
            }
            workbook.close();
            
            log.info("岩石单轴人员签名填充完成: {}", realPath);
            return existingFilePath;
            
        } catch (Exception e) {
            log.error("岩石单轴人员签名填充失败: {}", realPath, e);
            return existingFilePath;
        }
    }
    
    /**
     * 检测已有文件的模板类型
     * 通过文件名关键字或列数推断
     */
    private int detectTemplateType(String filePath, Sheet sheet) {
        // 优先通过文件名判断
        if (filePath.contains("地铁")) return TEMPLATE_SUBWAY;
        if (filePath.contains("天然风干饱和")) return TEMPLATE_NATURAL_DRIED_SATURATED;
        if (filePath.contains("饱和")) return TEMPLATE_SATURATED;
        
        // 通过表头行列数推断
        Row headerRow = sheet.getRow(7); // 第8行
        if (headerRow != null) {
            int lastCol = headerRow.getLastCellNum();
            if (lastCol > 20) return TEMPLATE_SUBWAY;
            if (lastCol > 15) return TEMPLATE_NATURAL_DRIED_SATURATED;
        }
        return TEMPLATE_SATURATED;
    }
    
    /**
     * 添加签章图片
     * MA章放在表名左边，检验检测专用章放在表名右边
     * 使用StampImageHelper工具类，保持图片原始纵横比
     * 
     * 根据模板类型设置检验章位置:
     * - 饱和模板: col=8 (I列)
     * - 天然风干饱和模板: col=17 (R列)
     * - 地铁模板: col=21 (V列)
     */
    private void addStampImages(HSSFWorkbook workbook, Sheet sheet, int templateType) {
        int inspectionCol;
        switch (templateType) {
            case TEMPLATE_SATURATED:
                inspectionCol = 8;   // I列
                break;
            case TEMPLATE_NATURAL_DRIED_SATURATED:
                inspectionCol = 17;  // R列
                break;
            case TEMPLATE_SUBWAY:
            default:
                inspectionCol = 21;  // V列
                break;
        }
        StampImageHelper.addStampImagesHSSF(workbook, sheet, 0, 0, inspectionCol, 0);
    }
}
