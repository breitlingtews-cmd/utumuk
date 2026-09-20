package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import com.utum.soiltest.domain.UkTestEntrust;
import com.utum.soiltest.domain.vo.ReportPersonnelInfo;
import com.utum.soiltest.mapper.GeoResultApprovalMapper;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.mapper.UkProjectSoilTestGeoOriginalMapper;
import com.utum.soiltest.mapper.UkTestEntrustMapper;
import com.utum.soiltest.util.CellValueHelper;
import com.utum.soiltest.util.PersonnelSignHelper;
import com.utum.soiltest.util.SoilResultPrintLayout;
import com.utum.soiltest.util.StampImageHelper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 土工成果表生成器
 * 
 * @author gemini
 * @date 2026-01-29
 */
@Component
public class GeoResultReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(GeoResultReportGenerator.class);

    /** 模板文件路径 - 模版1（37列） */
    private static final String TEMPLATE_PATH_V1 = "template/土工成果表模版.xlsx";

    /** 模板文件路径 - 模版2（51列） */
    private static final String TEMPLATE_PATH_V2 = "template/土工成果表模版-2.xlsx";

    /** 每页数据行数 */
    private static final int ROWS_PER_PAGE = 16;

    /** 第一页数据起始行（0-indexed） */
    private static final int FIRST_PAGE_DATA_START_ROW = 14; // 第15行

    /** 后续页面周期行数 */
    private static final int PAGE_CYCLE_ROWS = 22;

    /** 第一页结束行（0-indexed，第36行） */
    private static final int FIRST_PAGE_LAST_ROW = 35;

    /** 模版1实际打印结束列（0-indexed，AG列） */
    private static final int PRINT_LAST_COL_V1 = 32;

    /** 模版2实际打印结束列（0-indexed，AM列） */
    private static final int PRINT_LAST_COL_V2 = 38;

    /** 土工成果表数值列默认保留1位小数 */
    private static final int DEFAULT_DECIMAL_PLACES = 1;

    /** 土工成果表饱和度按3位有效数字显示 */
    private static final int SATURATION_SIGNIFICANT_DIGITS = 3;

    /** 项目负责人标签文本，保留模板中原有间距 */
    private static final String PROJECT_LEADER_TEMPLATE_LABEL = "项目负责：        ";

    /** 同一项目负责人合并显示时，按“角色：姓名”紧凑排版 */
    private static final String PROJECT_LEADER_INLINE_LABEL = "项目负责：  ";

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
        final SignOffset sameLeaderSign;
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
                SignOffset sameLeaderSign, SignOffset firstLeaderSign, SignOffset secondLeaderSign,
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
            this.sameLeaderSign = sameLeaderSign;
            this.firstLeaderSign = firstLeaderSign;
            this.secondLeaderSign = secondLeaderSign;
            this.testerSign = testerSign;
            this.checkerSign = checkerSign;
            this.auditorSign = auditorSign;
            this.authorizeSign = authorizeSign;
            this.approverSign = approverSign;
        }
    }

    /** 各模板类型的签名布局配置 (key: false=模版1, true=模版2) */
    private static final Map<Boolean, SignatureLayoutConfig> SIGNATURE_CONFIGS = new HashMap<>();
    static {
        // 模版1(37列): B34第一负责人, B36第二负责人, D34试验, K34校对, Q34审核, X34审定, AC34批准
        SIGNATURE_CONFIGS.put(false, new SignatureLayoutConfig(
                33, 1, // firstLeader: B34
                35, 1, // secondLeader: B36
                33, 3, // tester: D34
                33, 10, // checker: K34
                33, 16, // auditor: Q34
                33, 23, // authorize: X34
                33, 28, // approver: AC34
                30, // signHeight
                new SignOffset(60, 90), // sameLeader 签名偏移
                new SignOffset(60, 30), // firstLeader 签名偏移
                new SignOffset(60, 0), // secondLeader 签名偏移
                new SignOffset(350, 90), // tester 签名偏移
                new SignOffset(250, 90), // checker 签名偏移
                new SignOffset(400, 90), // auditor 签名偏移
                new SignOffset(250, 90), // authorize 签名偏移
                new SignOffset(300, 90) // approver 签名偏移
        ));

        // 模版2(51列): B34第一负责人, B36第二负责人, E34试验, L34校对, T34审核, AB34审定, AI34批准
        SIGNATURE_CONFIGS.put(true, new SignatureLayoutConfig(
                33, 1, // firstLeader: B34
                35, 1, // secondLeader: B36
                33, 4, // tester: E34
                33, 11, // checker: L34
                33, 19, // auditor: T34
                33, 27, // authorize: AB34
                33, 34, // approver: AI34
                30, // signHeight
                new SignOffset(60, 90), // sameLeader 签名偏移
                new SignOffset(60, 30), // firstLeader 签名偏移
                new SignOffset(60, 0), // secondLeader 签名偏移
                new SignOffset(350, 90), // tester 签名偏移
                new SignOffset(370, 90), // checker 签名偏移
                new SignOffset(400, 90), // auditor 签名偏移
                new SignOffset(300, 90), // authorize 签名偏移
                new SignOffset(300, 90) // approver 签名偏移
        ));
    }

    @Autowired
    private UkProjectSoilTestGeoOriginalMapper geoOriginalMapper;

    @Autowired
    private UkTestEntrustMapper entrustMapper;

    @Autowired
    private UkEntrustBatchMapper batchMapper;

    @Autowired
    private GeoResultApprovalMapper approvalMapper;

    @Autowired
    private GeoReportHeaderConfigServiceImpl headerConfigService;

    /**
     * 生成土工成果表
     * 
     * @param projectId 项目ID
     * @return 生成的文件路径
     */
    public String generateReport(String projectId) {
        return generateReport(projectId, null);
    }

    /**
     * 生成土工成果表（带审批人员信息）
     * 
     * @param projectId 项目ID
     * @param approval  审批记录（包含人员信息，可为null）
     * @return 生成的文件路径
     */
    public String generateReport(String projectId, GeoResultApproval approval) {
        try {
            // 1. 按项目查询试验数据
            UkProjectSoilTestGeoOriginal query = new UkProjectSoilTestGeoOriginal();
            query.setProjectId(projectId);
            List<UkProjectSoilTestGeoOriginal> dataList = geoOriginalMapper
                    .selectUkProjectSoilTestGeoOriginalList(query);

            if (dataList.isEmpty()) {
                throw new RuntimeException("没有找到试验数据，项目ID: " + projectId);
            }

            log.info("准备生成土工成果表，项目ID: {}, 数据量: {}", projectId, dataList.size());

            // 3. 根据数据的templateType选择对应模版
            Integer templateType = dataList.get(0).getTemplateType();
            boolean useTemplateV2 = (templateType != null && templateType == 2);
            String templatePath = useTemplateV2 ? TEMPLATE_PATH_V2 : TEMPLATE_PATH_V1;
            log.info("使用模版: {}, templateType: {}", templatePath, templateType);

            // 4. 加载模板
            ClassPathResource resource = new ClassPathResource(templatePath);
            XSSFWorkbook workbook;
            try (InputStream templateStream = resource.getInputStream()) {
                workbook = new XSSFWorkbook(templateStream);
            }

            XSSFSheet sheet = workbook.getSheetAt(0);

            // 5. 清理模板中的示例数据（第15-30行，共16行）
            clearExampleData(sheet, FIRST_PAGE_DATA_START_ROW, ROWS_PER_PAGE);

            // 6. 填充表头信息
            fillHeaderInfo(sheet, useTemplateV2, projectId);

            // 7. 填充数据
            int totalPages = (int) Math.ceil(dataList.size() / (double) ROWS_PER_PAGE);
            int dataIndex = 0;

            // 第一页数据填充（行15-30，0-indexed: 14-29）
            for (int i = 0; i < ROWS_PER_PAGE && dataIndex < dataList.size(); i++, dataIndex++) {
                if (useTemplateV2) {
                    fillDataRowV2(sheet, FIRST_PAGE_DATA_START_ROW + i, dataList.get(dataIndex));
                } else {
                    fillDataRow(sheet, FIRST_PAGE_DATA_START_ROW + i, dataList.get(dataIndex));
                }
            }

            // 后续页面：动态生成
            // 模板第一页结构：行1-14表头，行15-30数据区，行31-36页脚
            // 后续页结构：行37开始，16行数据+6行页脚=22行/页
            for (int page = 1; page < totalPages; page++) {
                // 计算该页数据起始行（第2页从行37开始，第3页从行59开始...）
                int pageStartRow = 36 + (page - 1) * PAGE_CYCLE_ROWS; // 0-indexed: 36, 58, 80...

                // 1. 复制数据行样式模板（从第一页数据区行15-30复制样式）
                copyRows(sheet, FIRST_PAGE_DATA_START_ROW, FIRST_PAGE_DATA_START_ROW + ROWS_PER_PAGE - 1, pageStartRow);

                // 复制的是已填充真实数据的第一页行，必须先清空，避免末尾多余行残留旧数据
                clearExampleData(sheet, pageStartRow, ROWS_PER_PAGE);

                // 2. 复制页脚模板（行31-36）到新页末尾
                int footerSourceStart = 30; // 0-indexed: 行31
                int footerTargetStart = pageStartRow + ROWS_PER_PAGE; // 数据区后面
                copyRows(sheet, footerSourceStart, footerSourceStart + 5, footerTargetStart);

                // 3. 填充该页数据
                for (int i = 0; i < ROWS_PER_PAGE && dataIndex < dataList.size(); i++, dataIndex++) {
                    if (useTemplateV2) {
                        fillDataRowV2(sheet, pageStartRow + i, dataList.get(dataIndex));
                    } else {
                        fillDataRow(sheet, pageStartRow + i, dataList.get(dataIndex));
                    }
                }
            }

            markLastPageBlankLine(sheet, dataList.size(), totalPages, useTemplateV2);

            // 8. 填充人员信息
            ReportPersonnelInfo personnelInfo = getPersonnelInfo(projectId, approval);
            fillPersonnelInfo((XSSFWorkbook) workbook, sheet, personnelInfo, useTemplateV2, totalPages);

            // 9. 收口打印区域，避免模板残留空白行被Excel当成空白页打印
            normalizePrintLayout(workbook, sheet, useTemplateV2, totalPages);

            // 10. 保存文件
            String fileName = generateFileName();
            String subPath = "/soiltest/result/" + fileName;
            String fullPath = UtumConfig.getProfile() + subPath;

            // 确保目录存在
            File dir = new File(UtumConfig.getProfile() + "/soiltest/result");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            try (FileOutputStream fos = new FileOutputStream(fullPath)) {
                workbook.write(fos);
            }
            workbook.close();

            log.info("土工成果表生成成功: {}", fullPath);

            // 返回带 /profile 前缀的URL路径供前端访问
            return "/profile" + subPath;

        } catch (Exception e) {
            log.error("生成土工成果表失败", e);
            throw new RuntimeException("生成土工成果表失败: " + e.getMessage(), e);
        }
    }

    /**
     * 清理示例数据
     */
    private void clearExampleData(Sheet sheet, int startRow, int rows) {
        for (int i = 0; i < rows; i++) {
            Row row = sheet.getRow(startRow + i);
            if (row != null) {
                short lastCellNum = row.getLastCellNum();
                if (lastCellNum < 0) {
                    continue;
                }
                for (int j = 0; j < lastCellNum; j++) {
                    Cell cell = row.getCell(j);
                    if (cell != null) {
                        cell.setBlank();
                    }
                }
            }
        }
    }

    private void markLastPageBlankLine(Sheet sheet, int totalDataCount, int totalPages, boolean useTemplateV2) {
        int lastPageDataCount = totalDataCount % ROWS_PER_PAGE;
        if (lastPageDataCount == 0) {
            return;
        }

        int lastPageDataStartRow = totalPages == 1
                ? FIRST_PAGE_DATA_START_ROW
                : 36 + (totalPages - 2) * PAGE_CYCLE_ROWS;
        int blankRowIndex = lastPageDataStartRow + lastPageDataCount;
        int lastCol = resolveBlankLineLastCol(sheet, blankRowIndex, lastPageDataStartRow, useTemplateV2);
        markBlankLine(sheet, blankRowIndex, 0, lastCol);
    }

    private int resolveBlankLineLastCol(Sheet sheet, int blankRowIndex, int dataStartRow, boolean useTemplateV2) {
        int lastCol = getLastCellIndex(sheet.getRow(blankRowIndex));
        if (lastCol >= 0) {
            return lastCol;
        }

        lastCol = getLastCellIndex(sheet.getRow(dataStartRow));
        if (lastCol >= 0) {
            return lastCol;
        }

        return useTemplateV2 ? 38 : 32;
    }

    private int getLastCellIndex(Row row) {
        if (row == null || row.getLastCellNum() <= 0) {
            return -1;
        }
        return row.getLastCellNum() - 1;
    }

    private void markBlankLine(Sheet sheet, int rowIndex, int firstCol, int lastCol) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }

        removeMergedRegions(sheet, rowIndex, firstCol, lastCol);

        CellStyle markerStyle = createBlankLineStyle(
                sheet.getWorkbook(),
                getOrCreateCell(row, firstCol).getCellStyle());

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

    private void normalizePrintLayout(XSSFWorkbook workbook, Sheet sheet, boolean useTemplateV2, int totalPages) {
        int safeTotalPages = Math.max(1, totalPages);
        int printLastRow = resolvePrintLastRow(safeTotalPages);
        int printLastCol = resolvePrintLastCol(useTemplateV2);

        removeMergedRegionsOutsidePrintArea(sheet, printLastRow, printLastCol);
        removeRowsAfter(sheet, printLastRow);
        resetRowBreaks(sheet, safeTotalPages);
        workbook.setPrintArea(workbook.getSheetIndex(sheet), 0, printLastCol, 0, printLastRow);
        SoilResultPrintLayout.apply((XSSFSheet) sheet, printLastCol);
    }

    private int resolvePrintLastRow(int totalPages) {
        return FIRST_PAGE_LAST_ROW + (Math.max(1, totalPages) - 1) * PAGE_CYCLE_ROWS;
    }

    private int resolvePrintLastCol(boolean useTemplateV2) {
        return useTemplateV2 ? PRINT_LAST_COL_V2 : PRINT_LAST_COL_V1;
    }

    private void removeMergedRegionsOutsidePrintArea(Sheet sheet, int printLastRow, int printLastCol) {
        for (int i = sheet.getNumMergedRegions() - 1; i >= 0; i--) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            boolean outsideRows = region.getFirstRow() > printLastRow || region.getLastRow() > printLastRow;
            boolean outsideCols = region.getFirstColumn() > printLastCol || region.getLastColumn() > printLastCol;
            if (outsideRows || outsideCols) {
                sheet.removeMergedRegion(i);
            }
        }
    }

    private void removeRowsAfter(Sheet sheet, int printLastRow) {
        for (int i = sheet.getLastRowNum(); i > printLastRow; i--) {
            Row row = sheet.getRow(i);
            if (row != null) {
                sheet.removeRow(row);
            }
        }
    }

    private void resetRowBreaks(Sheet sheet, int totalPages) {
        for (int rowBreak : sheet.getRowBreaks()) {
            sheet.removeRowBreak(rowBreak);
        }
        for (int page = 0; page < totalPages - 1; page++) {
            sheet.setRowBreak(FIRST_PAGE_LAST_ROW + page * PAGE_CYCLE_ROWS);
        }
    }

    /**
     * 复制行（包括样式和合并单元格）
     * 
     * @param sheet          工作表
     * @param sourceStartRow 源起始行（0-indexed）
     * @param sourceEndRow   源结束行（0-indexed，包含）
     * @param targetStartRow 目标起始行（0-indexed）
     */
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
        copyMergedRegions(sheet, sourceStartRow, sourceEndRow, rowOffset);
    }

    private void copyMergedRegions(Sheet sheet, int sourceStartRow, int sourceEndRow, int rowOffset) {
        List<CellRangeAddress> targetRegions = new ArrayList<>();
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress sourceRegion = sheet.getMergedRegion(i);
            if (!isRegionWithinRows(sourceRegion, sourceStartRow, sourceEndRow)) {
                continue;
            }
            targetRegions.add(new CellRangeAddress(
                    sourceRegion.getFirstRow() + rowOffset,
                    sourceRegion.getLastRow() + rowOffset,
                    sourceRegion.getFirstColumn(),
                    sourceRegion.getLastColumn()));
        }

        removeOverlappingMergedRegions(sheet, targetRegions);

        for (CellRangeAddress targetRegion : targetRegions) {
            sheet.addMergedRegion(targetRegion);
        }
    }

    private boolean isRegionWithinRows(CellRangeAddress region, int firstRow, int lastRow) {
        return region.getFirstRow() >= firstRow && region.getLastRow() <= lastRow;
    }

    private void removeOverlappingMergedRegions(Sheet sheet, List<CellRangeAddress> targetRegions) {
        if (targetRegions.isEmpty()) {
            return;
        }

        List<Integer> removeIndices = new ArrayList<>();
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress existingRegion = sheet.getMergedRegion(i);
            for (CellRangeAddress targetRegion : targetRegions) {
                if (isRegionIntersecting(existingRegion, targetRegion)) {
                    removeIndices.add(i);
                    break;
                }
            }
        }

        for (int i = removeIndices.size() - 1; i >= 0; i--) {
            sheet.removeMergedRegion(removeIndices.get(i));
        }
    }

    private boolean isRegionIntersecting(CellRangeAddress first, CellRangeAddress second) {
        return first.getFirstRow() <= second.getLastRow()
                && first.getLastRow() >= second.getFirstRow()
                && first.getFirstColumn() <= second.getLastColumn()
                && first.getLastColumn() >= second.getFirstColumn();
    }

    /**
     * 调整公式中的单元格行引用
     * 例如: AVERAGE(G10,H10,I10) + rowOffset=25 → AVERAGE(G35,H35,I35)
     */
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

    /**
     * 填充表头信息
     * 
     * @param useTemplateV2 是否使用模版2（列位置不同）
     * @param projectId     项目ID
     */
    private void fillHeaderInfo(Sheet sheet, boolean useTemplateV2, String projectId) {
        GeoReportHeaderConfig headerConfig = headerConfigService.selectEffectiveConfig(projectId,
                GeoReportHeaderConfigServiceImpl.GEO_BUSINESS_TYPE);
        String entrustingOrg = headerConfig != null && headerConfig.getEntrustingOrganization() != null
                ? headerConfig.getEntrustingOrganization()
                : "";
        String projectName = headerConfig != null && headerConfig.getProjectName() != null
                ? headerConfig.getProjectName()
                : "";
        String testNumber = headerConfig != null && headerConfig.getTestNumber() != null ? headerConfig.getTestNumber()
                : "";
        String reportDate = headerConfig != null && headerConfig.getReportDate() != null ? headerConfig.getReportDate()
                : "";

        // 委托单位 - 行4, 列0 (0-indexed: 行3)
        setCellValue(sheet, 3, 0, "委托单位：" + entrustingOrg);

        // 工程名称 - 行6, 列0 (0-indexed: 行5)
        setCellValue(sheet, 5, 0, "工程名称：" + projectName);

        // 试验编号和报告日期的列位置
        int rightColumnIdx = useTemplateV2 ? 23 : 28;

        // 试验编号 - 行4
        setCellValue(sheet, 3, rightColumnIdx, "试验编号：   " + testNumber);

        // 报告日期 - 行6
        setCellValue(sheet, 5, rightColumnIdx, "报告日期：   " + reportDate);
    }

    /**
     * 填充数据行 - 模版1（36列）
     * 基于成果表模版.xlsx实际列结构
     */
    private void fillDataRow(Sheet sheet, int rowIndex, UkProjectSoilTestGeoOriginal data) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }

        // ======== 基本信息 ========
        // Col 1 (idx 0): 钻孔编号
        setCellValue(row, 0, data.getDrillHoleNo());
        // Col 2 (idx 1): 土样编号
        setCellValue(row, 1, data.getSampleNo());
        // Col 3 (idx 2): 取土深度
        setCellValue(row, 2, data.getDepth());
        // Col 4 (idx 3): 含水率 W
        setCellDecimalValue(row, 3, data.getWaterContent());
        // Col 5 (idx 4): 土粒比重 GS
        setCellDecimalValue(row, 4, data.getSpecificGravity());
        // Col 6 (idx 5): 湿密度 ρ
        setCellDecimalValue(row, 5, data.getNaturalDensity());
        // Col 7 (idx 6): 干密度 ρd
        setCellDecimalValue(row, 6, data.getDryDensity());
        // Col 8 (idx 7): 饱和度 Sr
        setCellSaturationValue(row, 7, data.getSaturation());
        // Col 9 (idx 8): 孔隙比 e0
        setCellDecimalValue(row, 8, data.getVoidRatio());
        // Col 10 (idx 9): 液限 WL
        setCellDecimalValue(row, 9, data.getLiquidLimit());
        // Col 11 (idx 10): 塑限 WP
        setCellDecimalValue(row, 10, data.getPlasticLimit());
        // Col 12 (idx 11): 塑性指数 IP
        setCellDecimalValue(row, 11, data.getPlasticityIndex());
        // Col 13 (idx 12): 液性指数 IL
        setCellDecimalValue(row, 12, data.getLiquidityIndex());

        // ======== 剪切试验 ========
        // Col 14 (idx 13): 剪切方法
        setCellValue(row, 13, data.getShearMethod());
        // Col 15 (idx 14): 凝聚力 C
        setCellDecimalValue(row, 14, data.getCohesionC());
        // Col 16 (idx 15): 内摩擦角 Φ
        setCellDecimalValue(row, 15, data.getInternalFrictionAngle());

        // ======== 固结系数 ========
        // Col 17 (idx 16): 固结系数 CV 100kPa
        setCellDecimalValue(row, 16, data.getCv100());
        // Col 18 (idx 17): 固结系数 CV 200kPa
        setCellDecimalValue(row, 17, data.getCv200());

        // ======== 压缩性 ========
        // Col 19 (idx 18): 压缩系数 a1-2
        setCellDecimalValue(row, 18, data.getCompressibilityCoeffA12());
        // Col 20 (idx 19): 压缩模量 ES1-2
        setCellDecimalValue(row, 19, data.getCompressionModulusEs12());
        // Col 21 (idx 20): 先期固结压力 Pc
        setCellDecimalValue(row, 20, data.getPreConsolidationPressure());
        // Col 22 (idx 21): 压缩指数 Cc
        setCellDecimalValue(row, 21, data.getCompressionIndexCc());
        // Col 23 (idx 22): 回弹指数 Cs
        setCellDecimalValue(row, 22, data.getSwellingIndexCs());

        // ======== 颗粒组成 ========
        // Col 24 (idx 23): 砾粒 >20mm
        setCellDecimalValue(row, 23, data.getParticleGravel());
        // Col 25 (idx 24): 粗砂 20~2mm
        setCellDecimalValue(row, 24, data.getParticleSandCoarse());
        // Col 26 (idx 25): 中砂 2~0.5mm
        setCellDecimalValue(row, 25, data.getParticleSandMedium());
        // Col 27 (idx 26): 细砂 0.5~0.25mm
        setCellDecimalValue(row, 26, data.getParticleSandFine());
        // Col 28 (idx 27): 粉粒 0.25~0.075mm
        setCellDecimalValue(row, 27, data.getParticleSilt());
        // Col 29 (idx 28): 粉粒(粘粒) <0.075mm，按0.075~0.005粉粒数据填充
        setCellDecimalValue(row, 28, data.getParticleSilt());

        // ======== 化学分析 ========
        // Col 30 (idx 29): 有机质含量
        setCellDecimalValue(row, 29, data.getOrganicContent());
        // Col 31 (idx 30): pH值
        setCellDecimalValue(row, 30, data.getPhValue());

        // ======== 工程分类 ========
        // Col 32 (idx 31): 土样分类与定名
        setCellValue(row, 31, data.getSoilClassification());

        // ======== 备注 ========
        // Col 33 (idx 32): 备注（土样描述）
        setCellValue(row, 32, data.getSoilDescription());
    }

    /**
     * 填充数据行 - 模版2（42列）
     * 基于成果表模版-2.xlsx实际列结构
     */
    private void fillDataRowV2(Sheet sheet, int rowIndex, UkProjectSoilTestGeoOriginal data) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }

        // ======== 基本信息 ========
        // Col 1 (idx 0): 钻孔编号
        setCellValue(row, 0, data.getDrillHoleNo());
        // Col 2 (idx 1): 土样编号
        setCellValue(row, 1, data.getSampleNo());
        // Col 3 (idx 2): 取土深度
        setCellValue(row, 2, data.getDepth());
        // Col 4 (idx 3): 含水率 W
        setCellDecimalValue(row, 3, data.getWaterContent());
        // Col 5 (idx 4): 土粒比重 GS
        setCellDecimalValue(row, 4, data.getSpecificGravity());
        // Col 6 (idx 5): 湿密度 ρ
        setCellDecimalValue(row, 5, data.getNaturalDensity());
        // Col 7 (idx 6): 干密度 ρd
        setCellDecimalValue(row, 6, data.getDryDensity());
        // Col 8 (idx 7): 饱和度 Sr
        setCellSaturationValue(row, 7, data.getSaturation());
        // Col 9 (idx 8): 孔隙比 e0
        setCellDecimalValue(row, 8, data.getVoidRatio());
        // Col 10 (idx 9): 液限 WL
        setCellDecimalValue(row, 9, data.getLiquidLimit());
        // Col 11 (idx 10): 塑限 WP
        setCellDecimalValue(row, 10, data.getPlasticLimit());
        // Col 12 (idx 11): 塑性指数 IP
        setCellDecimalValue(row, 11, data.getPlasticityIndex());
        // Col 13 (idx 12): 液性指数 IL
        setCellDecimalValue(row, 12, data.getLiquidityIndex());

        // ======== 剪切试验 ========
        // Col 14 (idx 13): 剪切方法
        setCellValue(row, 13, data.getShearMethod());
        // Col 15 (idx 14): 直剪凝聚力 C
        setCellDecimalValue(row, 14, data.getCohesionC());
        // Col 16 (idx 15): 直剪内摩擦角 Φ
        setCellDecimalValue(row, 15, data.getInternalFrictionAngle());

        // ======== 三轴UU ========
        // Col 17 (idx 16): 三轴UU凝聚力 Cu
        setCellDecimalValue(row, 16, data.getTriaxialUuCohesionCu());
        // Col 18 (idx 17): 三轴UU内摩擦角 Φu
        setCellDecimalValue(row, 17, data.getTriaxialUuFrictionAngle());

        // ======== 无侧限压缩 ========
        // Col 19 (idx 18): 无侧限抗压强度(原状) qu
        setCellDecimalValue(row, 18, data.getUnconfinedStrengthUndisturbed());
        // Col 20 (idx 19): 无侧限抗压强度(重塑) qu'
        setCellDecimalValue(row, 19, data.getUnconfinedStrengthRemolded());
        // Col 21 (idx 20): 灵敏度 St
        setCellDecimalValue(row, 20, data.getSensitivitySt());

        // ======== 固结系数 ========
        // Col 22 (idx 21): 固结系数 CV 100kPa
        setCellDecimalValue(row, 21, data.getCv100());
        // Col 23 (idx 22): 固结系数 CV 200kPa
        setCellDecimalValue(row, 22, data.getCv200());

        // ======== 压缩性 ========
        // Col 24 (idx 23): 压缩系数 a1-2
        setCellDecimalValue(row, 23, data.getCompressibilityCoeffA12());
        // Col 25 (idx 24): 压缩模量 ES1-2
        setCellDecimalValue(row, 24, data.getCompressionModulusEs12());
        // Col 26 (idx 25): 先期固结压力 Pc
        setCellDecimalValue(row, 25, data.getPreConsolidationPressure());
        // Col 27 (idx 26): 压缩指数 Cc
        setCellDecimalValue(row, 26, data.getCompressionIndexCc());
        // Col 28 (idx 27): 回弹指数 Cs
        setCellDecimalValue(row, 27, data.getSwellingIndexCs());

        // ======== 颗粒组成 ========
        // Col 29 (idx 28): 砾粒 >2mm
        setCellDecimalValue(row, 28, data.getParticleGravel());
        // Col 30 (idx 29): 粗砂 2~0.5mm
        setCellDecimalValue(row, 29, data.getParticleSandCoarse());
        // Col 31 (idx 30): 中砂 0.5~0.25mm
        setCellDecimalValue(row, 30, data.getParticleSandMedium());
        // Col 32 (idx 31): 细砂 0.25~0.075mm
        setCellDecimalValue(row, 31, data.getParticleSandFine());
        // Col 33 (idx 32): 粉粒(粘粒) <0.075mm，按0.075~0.005粉粒数据填充
        setCellDecimalValue(row, 32, data.getParticleSilt());

        // ======== 自然破角（休止角）========
        // Col 34 (idx 33): 自然破角(上) αc = 休止角(风干)
        setCellDecimalValue(row, 33, data.getAngleOfReposeDry());
        // Col 35 (idx 34): 自然破角(下) αm = 休止角(水下)
        setCellDecimalValue(row, 34, data.getAngleOfReposeWet());

        // ======== 渗透系数 ========
        // Col 36 (idx 35): 渗透系数 50kPa
        CellValueHelper.setCellValueWithScientificNotation(row, 35, data.getPermeabilityCoeff50kpa(), 2);

        // ======== 化学分析 ========
        // Col 37 (idx 36): 有机质含量
        setCellDecimalValue(row, 36, data.getOrganicContent());

        // ======== 工程分类 ========
        // Col 38 (idx 37): 土样分类与定名
        setCellValue(row, 37, data.getSoilClassification());

        // Col 39 (idx 38): 备注
        setCellValue(row, 38, data.getSoilDescription());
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
        }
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
            CellValueHelper.setCellValueWithDecimalPlaces(row, colIndex, value, getDecimalPlaces(row, colIndex));
        }
    }

    /**
     * 饱和度按有效数字显示，其它数值列仍按固定小数位显示。
     */
    private void setCellSaturationValue(Row row, int colIndex, BigDecimal value) {
        if (row == null || value == null) {
            return;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        cell.setCellValue(value.doubleValue());
        CellValueHelper.applySignificantDigitsFormat(value, SATURATION_SIGNIFICANT_DIGITS, RoundingMode.HALF_UP, cell);
    }

    private int getDecimalPlaces(Row row, int colIndex) {
        return isTemplateV2DataRow(row) ? getDecimalPlacesV2(colIndex) : getDecimalPlacesV1(colIndex);
    }

    private boolean isTemplateV2DataRow(Row row) {
        return row != null && row.getLastCellNum() > 38;
    }

    private int getDecimalPlacesV1(int colIndex) {
        switch (colIndex) {
            case 4: // 土粒比重
            case 5: // 湿密度
            case 6: // 干密度
            case 12: // 液性指数
            case 16: // 固结系数 CV100
            case 17: // 固结系数 CV200
            case 18: // 压缩系数 a1-2
            case 21: // 压缩指数 Cc
            case 22: // 回弹指数 Cs
                return 2;
            case 8: // 孔隙比
                return 3;
            case 20: // 先期固结压力
                return 0;
            default:
                return DEFAULT_DECIMAL_PLACES;
        }
    }

    private int getDecimalPlacesV2(int colIndex) {
        switch (colIndex) {
            case 4: // 土粒比重
            case 5: // 湿密度
            case 6: // 干密度
            case 12: // 液性指数
            case 20: // 灵敏度 St
            case 21: // 固结系数 CV100
            case 22: // 固结系数 CV200
            case 23: // 压缩系数 a1-2
            case 26: // 压缩指数 Cc
            case 27: // 回弹指数 Cs
                return 2;
            case 8: // 孔隙比
                return 3;
            case 25: // 先期固结压力
                return 0;
            default:
                return DEFAULT_DECIMAL_PLACES;
        }
    }

    /**
     * 生成文件名
     */
    private String generateFileName() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        return "土工成果表_" + timestamp + ".xlsx";
    }

    /**
     * 获取人员信息
     * 
     * @param approval 审批记录（包含人员信息，可为null）
     *                 注意：approval为null时（发起审批场景），直接返回空对象，不查询数据库
     *                 人员信息仅在审批通过时（传入approval对象）才会填充
     */
    private ReportPersonnelInfo getPersonnelInfo(String projectId, GeoResultApproval approval) {
        ReportPersonnelInfo personnelInfo = new ReportPersonnelInfo();

        // 仅当传入审批对象时才填充人员信息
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
                    personnelInfo.setFirstLeaderSign(com.utum.soiltest.util.PersonnelSignHelper
                            .resolveSignPath(leaderInfo.getFirstLeaderSign()));
                }
                if (leaderInfo.getSecondLeaderSign() != null) {
                    personnelInfo.setSecondLeaderSign(com.utum.soiltest.util.PersonnelSignHelper
                            .resolveSignPath(leaderInfo.getSecondLeaderSign()));
                }
            }
        }

        return personnelInfo;
    }

    /**
     * 从审批记录构建ReportPersonnelInfo
     * 同时查询各角色的电子签名
     */
    private ReportPersonnelInfo buildPersonnelInfoFromApproval(GeoResultApproval approval) {
        ReportPersonnelInfo info = new ReportPersonnelInfo();
        // 岩土试验(业务类型1)对应土工试验角色 soil_tester
        info.setTesterName(approval.getSoilTesterName());
        info.setCheckerName(approval.getCheckerName());
        info.setAuditorName(approval.getAuditorName());
        info.setAuthorizeName(approval.getAuthorizeName());
        info.setReviewerName(approval.getReviewerName());
        info.setApproverName(approval.getApproverName());

        // 查询各角色的电子签名
        com.utum.soiltest.domain.vo.EntrustUserSign sign;

        if (approval.getSoilTesterId() != null) {
            sign = batchMapper.getUserSign(approval.getSoilTesterId());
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
     * 填充人员信息到页脚（配置驱动）
     * 从 SIGNATURE_CONFIGS 获取各角色位置和签名偏移，消除模板间的 if-else
     */
    private void fillPersonnelInfo(XSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info, boolean useTemplateV2,
            int totalPages) {
        if (info == null)
            return;

        SignatureLayoutConfig cfg = SIGNATURE_CONFIGS.get(useTemplateV2);
        if (cfg == null) {
            log.warn("未找到模版{}的签名布局配置", useTemplateV2 ? "V2" : "V1");
            return;
        }

        // 批准使用审定人或批准人（优先approverName）
        String approverName = info.getApproverName() != null ? info.getApproverName() : info.getReviewerName();
        String approverSign = info.getApproverSign();

        // 第一页页脚（无行偏移）
        fillPagePersonnel(workbook, sheet, info, cfg, 0, approverName, approverSign);

        // 后续页面页脚
        for (int page = 1; page < totalPages; page++) {
            int pageStartRow = 36 + (page - 1) * PAGE_CYCLE_ROWS;
            int pageFooterStart = pageStartRow + ROWS_PER_PAGE;
            // 后续页面页脚相对第一页页脚的行偏移
            // 第一页页脚起始行30(0-indexed), 后续页脚起始行 = pageFooterStart
            int rowOffset = pageFooterStart - 30;
            fillPagePersonnel(workbook, sheet, info, cfg, rowOffset, approverName, approverSign);
        }
    }

    /**
     * 填充单页人员信息和签名
     */
    private void fillPagePersonnel(XSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info,
            SignatureLayoutConfig cfg, int rowOffset,
            String approverName, String approverSign) {
        // 填充姓名
        fillProjectLeaderPersonnel(workbook, sheet, info, cfg, rowOffset);
        appendCellValue(sheet, cfg.testerRow + rowOffset, cfg.testerCol, info.getTesterName());
        appendCellValue(sheet, cfg.checkerRow + rowOffset, cfg.checkerCol, info.getCheckerName());
        appendCellValue(sheet, cfg.auditorRow + rowOffset, cfg.auditorCol, info.getAuditorName());
        appendCellValue(sheet, cfg.authorizeRow + rowOffset, cfg.authorizeCol, info.getAuthorizeName());
        appendCellValue(sheet, cfg.approverRow + rowOffset, cfg.approverCol, approverName);

        // 添加签名图片（传入X和Y偏移）
        PersonnelSignHelper.addSignImageXSSF(workbook, sheet, info.getTesterSign(), cfg.testerCol,
                cfg.testerRow + rowOffset, cfg.signHeight, cfg.testerSign.x, cfg.testerSign.y);
        PersonnelSignHelper.addSignImageXSSF(workbook, sheet, info.getCheckerSign(), cfg.checkerCol,
                cfg.checkerRow + rowOffset, cfg.signHeight, cfg.checkerSign.x, cfg.checkerSign.y);
        PersonnelSignHelper.addSignImageXSSF(workbook, sheet, info.getAuditorSign(), cfg.auditorCol,
                cfg.auditorRow + rowOffset, cfg.signHeight, cfg.auditorSign.x, cfg.auditorSign.y);
        PersonnelSignHelper.addSignImageXSSF(workbook, sheet, info.getAuthorizeSign(), cfg.authorizeCol,
                cfg.authorizeRow + rowOffset, cfg.signHeight, cfg.authorizeSign.x, cfg.authorizeSign.y);
        PersonnelSignHelper.addSignImageXSSF(workbook, sheet, approverSign, cfg.approverCol,
                cfg.approverRow + rowOffset, cfg.signHeight, cfg.approverSign.x, cfg.approverSign.y);
    }

    /**
     * 项目第一、第二负责人相同时，合并为一个负责人区域；不同时恢复模板默认拆分。
     */
    private void fillProjectLeaderPersonnel(XSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info,
            SignatureLayoutConfig cfg, int rowOffset) {
        int firstRow = cfg.firstLeaderRow + rowOffset;
        int secondRow = cfg.secondLeaderRow + rowOffset;
        int labelCol = cfg.firstLeaderCol - 1;
        int leaderCol = cfg.firstLeaderCol;

        if (isSingleProjectLeaderMode(info)) {
            resetProjectLeaderMergedRegion(sheet, firstRow, secondRow, labelCol, leaderCol, true);
            setCellValue(sheet, firstRow, labelCol,
                    PROJECT_LEADER_INLINE_LABEL + firstNotBlank(info.getFirstLeaderName(), info.getSecondLeaderName()));
            setCellValue(sheet, firstRow, leaderCol, "");
            setCellValue(sheet, secondRow, leaderCol, "");
            PersonnelSignHelper.addSignImageXSSF(workbook, sheet,
                    firstNotBlank(info.getFirstLeaderSign(), info.getSecondLeaderSign()),
                    leaderCol, firstRow, cfg.signHeight, cfg.sameLeaderSign.x, cfg.sameLeaderSign.y);
            return;
        }

        resetProjectLeaderMergedRegion(sheet, firstRow, secondRow, labelCol, leaderCol, false);
        setCellValue(sheet, firstRow, labelCol, PROJECT_LEADER_TEMPLATE_LABEL);
        setCellValue(sheet, firstRow, cfg.firstLeaderCol, info.getFirstLeaderName());
        setCellValue(sheet, secondRow, cfg.secondLeaderCol, info.getSecondLeaderName());
        PersonnelSignHelper.addSignImageXSSF(workbook, sheet, info.getFirstLeaderSign(),
                cfg.firstLeaderCol, firstRow, cfg.signHeight, cfg.firstLeaderSign.x, cfg.firstLeaderSign.y);
        PersonnelSignHelper.addSignImageXSSF(workbook, sheet, info.getSecondLeaderSign(),
                cfg.secondLeaderCol, secondRow, cfg.signHeight, cfg.secondLeaderSign.x, cfg.secondLeaderSign.y);
    }

    private void resetProjectLeaderMergedRegion(Sheet sheet, int firstRow, int secondRow,
            int labelCol, int leaderCol, boolean sameLeader) {
        CellRangeAddress wholeLeaderRange = new CellRangeAddress(firstRow, secondRow, labelCol, leaderCol);
        removeOverlappingMergedRegions(sheet, Collections.singletonList(wholeLeaderRange));

        if (sameLeader) {
            sheet.addMergedRegion(wholeLeaderRange);
            return;
        }

        sheet.addMergedRegion(new CellRangeAddress(firstRow, secondRow, labelCol, labelCol));
        sheet.addMergedRegion(new CellRangeAddress(firstRow, secondRow - 1, leaderCol, leaderCol));
    }

    private boolean isSameProjectLeader(ReportPersonnelInfo info) {
        String firstLeader = normalizePersonnelName(info.getFirstLeaderName());
        String secondLeader = normalizePersonnelName(info.getSecondLeaderName());
        return !firstLeader.isEmpty() && firstLeader.equals(secondLeader);
    }

    private boolean isSingleProjectLeaderMode(ReportPersonnelInfo info) {
        return isSameProjectLeader(info) || (hasFirstLeader(info) && !hasSecondLeader(info));
    }

    private boolean hasFirstLeader(ReportPersonnelInfo info) {
        return info != null && !normalizePersonnelName(info.getFirstLeaderName()).isEmpty();
    }

    private boolean hasSecondLeader(ReportPersonnelInfo info) {
        return info != null && !normalizePersonnelName(info.getSecondLeaderName()).isEmpty();
    }

    private String normalizePersonnelName(String name) {
        return name == null ? "" : name.trim();
    }

    private String firstNotBlank(String first, String second) {
        String firstValue = normalizePersonnelName(first);
        if (!firstValue.isEmpty()) {
            return firstValue;
        }
        return normalizePersonnelName(second);
    }

    /**
     * 追加值到单元格（保留原有内容）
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
            String existingValue = "";
            if (cell.getCellType() == CellType.STRING) {
                existingValue = cell.getStringCellValue();
            }
            cell.setCellValue(existingValue + value);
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
            log.warn("土工成果表填充人员签名：文件路径为空，跳过");
            return existingFilePath;
        }

        String realPath = UtumConfig.getProfile() + existingFilePath.replace("/profile", "");
        File file = new File(realPath);
        if (!file.exists()) {
            log.warn("土工成果表填充人员签名：文件不存在: {}", realPath);
            return existingFilePath;
        }

        try {
            // 1. 打开已有 XLSX 文件
            XSSFWorkbook workbook;
            try (FileInputStream fis = new FileInputStream(realPath)) {
                workbook = new XSSFWorkbook(fis);
            }
            Sheet sheet = workbook.getSheetAt(0);

            // 2. 检测模板版本（通过第一个数据行的列数判断）
            Row dataRow = sheet.getRow(FIRST_PAGE_DATA_START_ROW);
            boolean useTemplateV2 = (dataRow != null && dataRow.getLastCellNum() > 38);

            // 3. 计算总页数：后续页从pageIndex=1开始，对应第2页行37。
            // 旧逻辑从page=2开始计算，实际跳过了第2页并把最后一页少算一页。
            SignatureLayoutConfig cfg = SIGNATURE_CONFIGS.get(useTemplateV2);
            int totalPages = detectGeneratedPageCount(sheet, cfg);

            // 4. 获取人员信息
            String projectId = approval.getProjectId();
            ReportPersonnelInfo personnelInfo = getPersonnelInfo(projectId, approval);

            // 5. 填充人员信息到每页页脚
            fillPersonnelInfo(workbook, sheet, personnelInfo, useTemplateV2, totalPages);

            // 6. 收口打印区域，避免补签名后模板残留空白行继续参与打印
            normalizePrintLayout(workbook, sheet, useTemplateV2, totalPages);

            // 7. 覆盖保存原文件
            try (FileOutputStream fos = new FileOutputStream(realPath)) {
                workbook.write(fos);
            }
            workbook.close();

            log.info("土工成果表人员签名填充完成: {}", realPath);
            return existingFilePath;

        } catch (Exception e) {
            log.error("土工成果表人员签名填充失败: {}", realPath, e);
            return existingFilePath;
        }
    }

    private int detectGeneratedPageCount(Sheet sheet, SignatureLayoutConfig cfg) {
        if (sheet == null || cfg == null) {
            return 1;
        }

        int lastRowNum = sheet.getLastRowNum();
        int maxPossiblePages = 1;
        if (lastRowNum > 35) {
            maxPossiblePages = 1 + (int) Math.ceil((lastRowNum - 35) / (double) PAGE_CYCLE_ROWS);
        }

        int totalPages = 1;
        for (int pageIndex = 1; pageIndex < maxPossiblePages; pageIndex++) {
            int pageStartRow = 36 + (pageIndex - 1) * PAGE_CYCLE_ROWS;
            int pageFooterStart = pageStartRow + ROWS_PER_PAGE;
            int rowOffset = pageFooterStart - 30;
            if (!hasPersonnelFooter(sheet, cfg, rowOffset)) {
                break;
            }
            totalPages++;
        }
        return totalPages;
    }

    private boolean hasPersonnelFooter(Sheet sheet, SignatureLayoutConfig cfg, int rowOffset) {
        return cellContains(sheet, cfg.testerRow + rowOffset, cfg.testerCol, "试验")
                || cellContains(sheet, cfg.checkerRow + rowOffset, cfg.checkerCol, "校对")
                || cellContains(sheet, cfg.auditorRow + rowOffset, cfg.auditorCol, "审核")
                || cellContains(sheet, cfg.authorizeRow + rowOffset, cfg.authorizeCol, "审定")
                || cellContains(sheet, cfg.approverRow + rowOffset, cfg.approverCol, "批准");
    }

    private boolean cellContains(Sheet sheet, int rowIndex, int colIndex, String keyword) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            return false;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            return false;
        }
        return getCellText(cell).contains(keyword);
    }

    private String getCellText(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf(cell.getNumericCellValue());
        }
        if (cell.getCellType() == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        }
        if (cell.getCellType() == CellType.FORMULA) {
            try {
                return cell.getStringCellValue();
            } catch (Exception e) {
                return cell.getCellFormula();
            }
        }
        return "";
    }

    /**
     * 添加签章图片
     * MA章放在表名左边，检验检测专用章放在表名右边
     * 使用StampImageHelper工具类，保持图片原始纵横比
     */
    private void addStampImages(XSSFWorkbook workbook, Sheet sheet, boolean useTemplateV2) {
        // 根据模板版本确定签章位置
        // MA章贴近左上角；两套模板列数不同，检验章分别贴近右上角试验编号区域。
        double maCol = 0.0;
        // 修改检验章位置：向左移，避免因图片放大导致右半部分被Excel页面边界截断
        double inspectionCol = useTemplateV2 ? 34.0 : 27.0;

        // MA章高度调小为160，检验章保持210
        // 为了修复检验章有点扁的问题，明确指定检验章宽度为208（不随原始比例自适应）
        // MA章原始比例约1.4，高度设为160，宽度设为 160 * 1.4 = 224
        StampImageHelper.addStampImagesXSSF(workbook, sheet, maCol, 0, inspectionCol, 0,
                224, 160, 208, 210);
    }
}
