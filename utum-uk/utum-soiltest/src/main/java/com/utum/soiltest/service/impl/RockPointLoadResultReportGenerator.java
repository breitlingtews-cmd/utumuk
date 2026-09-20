package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.UkTestEntrust;
import com.utum.soiltest.domain.vo.ReportPersonnelInfo;
import com.utum.soiltest.mapper.GeoResultApprovalMapper;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.mapper.UkProjectRockPointLoadOriginalMapper;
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
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 岩石点荷载成果表生成器
 * 
 * 模版结构说明：
 * - 行1(idx 0): 公司名称
 * - 行3(idx 2): 标题"岩石试验成果汇总表"
 * - 行5(idx 4): 委托单位 + 试验编号
 * - 行6(idx 5): 工程名称 + 报告日期
 * - 行8-10(idx 7-9): 多行表头
 * - 行11(idx 10)开始: 数据行
 * 
 * 数据列结构(按模版)：
 * - A(0): 试样编号
 * - B(1): 钻孔编号
 * - C(2): 取样深度
 * - D(3): 野外定名
 * - E(4): 颜色
 * - F-N(5-13): 点荷载强度IS(50)的9个单值(按同一样品分组后的多次测试值)
 * - O(14): 点荷载强度平均值IS(50)
 * - P(15): 备注
 * 
 * @author gemini
 * @date 2026-02-04
 */
@Component
public class RockPointLoadResultReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(RockPointLoadResultReportGenerator.class);

    /** 模板文件路径 */
    private static final String TEMPLATE_PATH = "template/岩石-岩石点荷载试验报告表.xls";

    /** 数据起始行 (0-indexed) - 第11行 */
    private static final int DATA_START_ROW = 10;

    /** 每页数据行数 (行11-28共18行) */
    private static final int ROWS_PER_PAGE = 18;

    /** 页脚起始行 (0-indexed) - 第29行 */
    private static final int FOOTER_START_ROW = 28;

    /** 页脚行数 (行29-34共6行) */
    private static final int FOOTER_ROWS = 6;

    /** 点荷载强度值的最大列数 (F-N共9列) */
    private static final int MAX_POINT_LOAD_VALUES = 9;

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

    /** 签名布局配置: B33第一负责人, B34第二负责人, D33试验, F33校对, I33审核, L33审定, O33批准 */
    private static final SignatureLayoutConfig SIGNATURE_CONFIG = new SignatureLayoutConfig(
            32, 1, // firstLeader: B33
            33, 1, // secondLeader: B34
            32, 3, // tester: D33
            32, 5, // checker: F33
            32, 8, // auditor: I33
            32, 11, // authorize: L33
            32, 14, // approver: O33
            30, // signHeight
            new SignOffset(70, -5), // firstLeader 签名偏移
            new SignOffset(70, 5), // secondLeader 签名偏移
            new SignOffset(70, 45), // tester 签名偏移
            new SignOffset(115, 45), // checker 签名偏移
            new SignOffset(115, 45), // auditor 签名偏移
            new SignOffset(115, 45), // authorize 签名偏移
            new SignOffset(80, 45) // approver 签名偏移
    );

    /** 只有项目负责人时，负责人姓名区域会合并两行，签名需要同步下移到合并区域中部。 */
    private static final SignOffset SINGLE_FIRST_LEADER_SIGN_OFFSET = new SignOffset(60, 45);

    @Autowired
    private UkProjectRockPointLoadOriginalMapper rockPointLoadMapper;

    @Autowired
    private UkTestEntrustMapper entrustMapper;

    @Autowired
    private UkEntrustBatchMapper batchMapper;

    @Autowired
    private GeoResultApprovalMapper approvalMapper;

    @Autowired
    private GeoReportHeaderConfigServiceImpl headerConfigService;

    /**
     * 生成岩石点荷载成果表
     * 
     * @param projectId 项目ID
     * @return 生成的文件路径
     */
    public String generateReport(String projectId) {
        return generateReport(projectId, null);
    }

    public String generateReport(String projectId, GeoResultApproval approval) {
        try {
            // 1. 按项目查询试验数据
            List<UkProjectRockPointLoadOriginal> dataList = rockPointLoadMapper
                    .selectUkProjectRockPointLoadOriginalListForReport(projectId);

            if (dataList.isEmpty()) {
                throw new RuntimeException("没有找到试验数据，项目ID: " + projectId);
            }

            // 2. 按样品编号分组数据
            List<SampleGroupData> groupedData = groupBySampleNo(dataList);

            // 3. 按钻孔编号自然排序（如 XZK7 < XZK15）
            groupedData.sort(NaturalOrderComparator.comparing((SampleGroupData g) -> g.drillHoleNo)
                    .thenComparing(NaturalOrderComparator.comparing((SampleGroupData g) -> g.sampleNo)));

            log.info("准备生成岩石点荷载成果表，项目ID: {}, 原始数据量: {}, 分组后样品数: {}",
                    projectId, dataList.size(), groupedData.size());

            // 4. 加载模板
            ClassPathResource resource = new ClassPathResource(TEMPLATE_PATH);
            HSSFWorkbook workbook;
            try (InputStream templateStream = resource.getInputStream()) {
                workbook = new HSSFWorkbook(templateStream);
            }

            Sheet sheet = workbook.getSheetAt(0);

            // 5. 获取模板的分页参数
            int dataStartRow = DATA_START_ROW;
            int rowsPerPage = ROWS_PER_PAGE;
            int footerStartRow = FOOTER_START_ROW;
            int footerRows = FOOTER_ROWS;

            // 需要复制的范围：从数据起始行到页脚结束
            int copyStartRow = dataStartRow;
            int copyEndRow = footerStartRow + footerRows - 1;
            int copyRowCount = copyEndRow - copyStartRow + 1;

            // 一页的总行数
            int templatePageRows = footerStartRow + footerRows;

            // 清理模板多余行
            int originalRows = sheet.getLastRowNum() + 1;
            if (originalRows > templatePageRows) {
                log.info("清理模板多余行: 原始{}行, 保留{}行", originalRows, templatePageRows);
                cleanupExtraRows(sheet, workbook, templatePageRows);
            }

            // 6. 计算需要的页数
            int totalPages = (int) Math.ceil(groupedData.size() / (double) rowsPerPage);
            log.info("样品数: {}, 每页行数: {}, 需要页数: {}", groupedData.size(), rowsPerPage, totalPages);

            // 7. 如果需要多页，动态复制数据区+页脚生成后续页面
            if (totalPages > 1) {
                log.info("开始复制页面，copyStartRow={}, copyEndRow={}, copyRowCount={}",
                        copyStartRow, copyEndRow, copyRowCount);

                // 在第一页末尾添加分页符
                setPageBreak(sheet, copyEndRow);

                for (int page = 1; page < totalPages; page++) {
                    int targetStartRow = copyEndRow + 1 + (page - 1) * copyRowCount;
                    log.info("复制第{}页: 从源行{}-{}复制到目标行{}-{}",
                            page + 1, copyStartRow, copyEndRow, targetStartRow, targetStartRow + copyRowCount - 1);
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
                    pageDataStart = dataStartRow;
                } else {
                    pageDataStart = copyEndRow + 1 + (page - 1) * copyRowCount;
                }
                clearExampleData(sheet, pageDataStart, rowsPerPage);
            }

            // 9. 填充表头信息
            fillHeaderInfo(sheet, projectId);

            // 10. 按页填充数据
            int dataIndex = 0;
            for (int page = 0; page < totalPages && dataIndex < groupedData.size(); page++) {
                int pageDataStart;
                if (page == 0) {
                    pageDataStart = dataStartRow;
                } else {
                    pageDataStart = copyEndRow + 1 + (page - 1) * copyRowCount;
                }

                log.info("填充第{}页数据: 起始行={}, 数据索引={}", page + 1, pageDataStart, dataIndex);

                // 填充当前页的数据
                for (int i = 0; i < rowsPerPage && dataIndex < groupedData.size(); i++, dataIndex++) {
                    fillDataRow(sheet, pageDataStart + i, groupedData.get(dataIndex));
                }
                log.info("第{}页填充完成，当前数据索引={}", page + 1, dataIndex);
            }
            log.info("所有数据填充完成！");

            markLastPageBlankLine(sheet, groupedData.size(), totalPages, dataStartRow,
                    rowsPerPage, copyEndRow, copyRowCount);

            // 11. 动态设置打印区域
            int printLastRow;
            if (totalPages == 1) {
                printLastRow = copyEndRow;
            } else {
                printLastRow = copyEndRow + (totalPages - 1) * copyRowCount;
            }

            int printLastCol = 15; // P列 (0-15)

            // 使用HSSFWorkbook特有的方法设置打印区域
            if (workbook instanceof HSSFWorkbook) {
                HSSFWorkbook hssfWorkbook = (HSSFWorkbook) workbook;
                String sheetName = sheet.getSheetName();
                String printAreaRef = String.format("'%s'!$A$1:$%s$%d",
                        sheetName, (char) ('A' + printLastCol), printLastRow + 1);

                int namedRangeIndex = hssfWorkbook.getNameIndex("Print_Area");
                if (namedRangeIndex >= 0) {
                    hssfWorkbook.removeName(namedRangeIndex);
                }
                org.apache.poi.ss.usermodel.Name printArea = hssfWorkbook.createName();
                printArea.setNameName("Print_Area");
                printArea.setSheetIndex(0);
                printArea.setRefersToFormula(printAreaRef);
                log.info("设置打印区域成功: {}", printAreaRef);

                sheet.setRepeatingRows(CellRangeAddress.valueOf("1:" + dataStartRow));
                log.info("设置打印标题行成功: 第1-{}行", dataStartRow);
            }

            // 12. 填充人员信息
            ReportPersonnelInfo personnelInfo = getPersonnelInfo(projectId, approval);
            fillPersonnelInfo((HSSFWorkbook) workbook, sheet, personnelInfo, totalPages, copyRowCount, copyEndRow);

            // 13. 保存文件
            String fileName = generateFileName();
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

            log.info("岩石点荷载成果表生成成功: {}", fullPath);

            // 返回带 /profile 前缀的URL路径供前端访问
            return "/profile" + subPath;

        } catch (Exception e) {
            log.error("生成岩石点荷载成果表失败", e);
            throw new RuntimeException("生成岩石点荷载成果表失败: " + e.getMessage(), e);
        }
    }

    /**
     * 按样品编号分组数据
     * 将同一样品的多次测试数据合并为一行
     */
    private List<SampleGroupData> groupBySampleNo(List<UkProjectRockPointLoadOriginal> dataList) {
        // 按 sampleNo 分组
        Map<String, List<UkProjectRockPointLoadOriginal>> groupedMap = dataList.stream()
                .filter(d -> d.getSampleNo() != null)
                .collect(Collectors.groupingBy(UkProjectRockPointLoadOriginal::getSampleNo,
                        LinkedHashMap::new, Collectors.toList()));

        List<SampleGroupData> result = new ArrayList<>();

        for (Map.Entry<String, List<UkProjectRockPointLoadOriginal>> entry : groupedMap.entrySet()) {
            List<UkProjectRockPointLoadOriginal> sampleData = entry.getValue();
            if (sampleData.isEmpty())
                continue;

            sampleData.sort(Comparator.comparing(
                    UkProjectRockPointLoadOriginal::getSortOrder,
                    Comparator.nullsLast(Integer::compareTo)));

            SampleGroupData group = new SampleGroupData();
            group.sampleNo = normalizeBasicInfoValue(entry.getKey());
            for (UkProjectRockPointLoadOriginal data : sampleData) {
                if (group.sampleNo == null) {
                    group.sampleNo = normalizeBasicInfoValue(data.getSampleNo());
                }
                if (group.drillHoleNo == null) {
                    group.drillHoleNo = normalizeBasicInfoValue(data.getDrillHoleNo());
                }
                if (group.sampleDepth == null) {
                    group.sampleDepth = normalizeBasicInfoValue(data.getSampleDepth());
                }
                if (group.fieldName == null) {
                    group.fieldName = normalizeBasicInfoValue(data.getFieldName());
                }
                if (group.rockColor == null) {
                    group.rockColor = normalizeBasicInfoValue(data.getRockColor());
                }
                if (group.remark == null) {
                    group.remark = normalizeCommonText(data.getRemark());
                }
            }

            // 收集所有的点荷载强度值 IS(50)
            List<BigDecimal> pointLoadValues = new ArrayList<>();
            for (UkProjectRockPointLoadOriginal data : sampleData) {
                if (data.getPointLoadIndex() != null) {
                    pointLoadValues.add(data.getPointLoadIndex());
                } else {
                    pointLoadValues.add(null);
                }
            }
            group.pointLoadValues = pointLoadValues;

            // 标记最大值和最小值（仅当有效值>=3时才剔除）
            int n = pointLoadValues.size();
            group.excluded = new boolean[n];

            // 收集非null值的索引和值
            List<Integer> validIndices = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if (pointLoadValues.get(i) != null) {
                    validIndices.add(i);
                }
            }

            List<BigDecimal> validForAvg = new ArrayList<>();
            if (validIndices.size() >= 3) {
                // 找最大值和最小值的索引（只标记第一个出现的）
                int maxIdx = validIndices.get(0), minIdx = validIndices.get(0);
                for (int idx : validIndices) {
                    if (pointLoadValues.get(idx).compareTo(pointLoadValues.get(maxIdx)) > 0)
                        maxIdx = idx;
                    if (pointLoadValues.get(idx).compareTo(pointLoadValues.get(minIdx)) < 0)
                        minIdx = idx;
                }
                // 若最大最小相同（所有值相等），不剔除任何值
                if (maxIdx != minIdx) {
                    group.excluded[maxIdx] = true;
                    group.excluded[minIdx] = true;
                }
                for (int idx : validIndices) {
                    if (!group.excluded[idx]) {
                        validForAvg.add(pointLoadValues.get(idx));
                    }
                }
            } else {
                for (int idx : validIndices) {
                    validForAvg.add(pointLoadValues.get(idx));
                }
            }

            // 计算平均值（剔除最大最小后），用于匹配模板公式结果的显示格式
            List<BigDecimal> formulaValues = validForAvg.stream()
                    .filter(v -> v.compareTo(BigDecimal.ZERO) != 0)
                    .collect(Collectors.toList());
            if (!formulaValues.isEmpty()) {
                BigDecimal sum = formulaValues.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                group.averagePointLoad = sum.divide(BigDecimal.valueOf(formulaValues.size()),
                        new MathContext(16, RoundingMode.HALF_UP));
            }

            result.add(group);
        }

        return result;
    }

    private String normalizeBasicInfoValue(String value) {
        String normalized = normalizeCommonText(value);
        if (normalized == null) {
            return null;
        }
        if ("0".equals(normalized) || "0.0".equals(normalized) || "null".equalsIgnoreCase(normalized)) {
            return null;
        }
        return normalized;
    }

    private String normalizeCommonText(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.isEmpty()
                || "--".equals(normalized)
                || "-".equals(normalized)
                || "/".equals(normalized)) {
            return null;
        }
        return normalized;
    }

    /**
     * 样品分组数据结构
     */
    private static class SampleGroupData {
        String sampleNo;
        String drillHoleNo;
        String sampleDepth;
        String fieldName;
        String rockColor;
        List<BigDecimal> pointLoadValues = new ArrayList<>();
        boolean[] excluded; // 标记哪些位置被剔除（最大/最小值）
        BigDecimal averagePointLoad;
        String remark;
    }

    /**
     * 复制行（包括样式、内容和合并单元格）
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
            if (region.getFirstRow() >= sourceStartRow && region.getLastRow() <= sourceEndRow) {
                CellRangeAddress newRegion = new CellRangeAddress(
                        region.getFirstRow() + rowOffset,
                        region.getLastRow() + rowOffset,
                        region.getFirstColumn(),
                        region.getLastColumn());
                mergedRegions.add(newRegion);
            }
        }
        for (CellRangeAddress region : mergedRegions) {
            sheet.addMergedRegion(region);
        }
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
     * 在指定行之后添加分页符
     */
    private void setPageBreak(Sheet sheet, int rowIndex) {
        sheet.setRowBreak(rowIndex);
        log.info("在行{}之后添加分页符 (0-indexed: {})", rowIndex + 1, rowIndex);
    }

    /**
     * 清理模板中的多余行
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
        for (int i = removeIndices.size() - 1; i >= 0; i--) {
            sheet.removeMergedRegion(removeIndices.get(i));
        }

        // 2. 删除多余行
        for (int i = lastRowNum; i >= keepRows; i--) {
            Row row = sheet.getRow(i);
            if (row != null) {
                sheet.removeRow(row);
            }
        }

        // 3. 清除原有的分页符
        int[] rowBreaks = sheet.getRowBreaks();
        for (int rowBreak : rowBreaks) {
            sheet.removeRowBreak(rowBreak);
        }
    }

    /**
     * 清理示例数据
     */
    private void clearExampleData(Sheet sheet, int startRow, int rows) {
        int maxCol = 16; // A-P列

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
            int rowsPerPage, int copyEndRow, int copyRowCount) {
        int lastPageDataCount = totalDataCount % rowsPerPage;
        if (lastPageDataCount == 0) {
            return;
        }

        int lastPageDataStartRow = totalPages == 1
                ? dataStartRow
                : copyEndRow + 1 + (totalPages - 2) * copyRowCount;
        int blankRowIndex = lastPageDataStartRow + lastPageDataCount;
        markBlankLine(sheet, blankRowIndex, 0, 15);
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

    /**
     * 填充表头信息
     * 根据模版结构（标签和数据区域合并在一起）：
     * - 行5(idx 4): 委托单位(A-H列合并) + 试验编号(K-P列合并，右对齐)
     * - 行6(idx 5): 工程名称(A-J列合并) + 报告日期(K-P列合并，右对齐)
     */
    private void fillHeaderInfo(Sheet sheet, String projectId) {
        GeoReportHeaderConfig headerConfig = headerConfigService.selectEffectiveConfig(projectId,
                GeoReportHeaderConfigServiceImpl.ROCK_POINT_LOAD_BUSINESS_TYPE);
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

        // 行5(idx 4): 委托单位
        appendCellValue(sheet, 4, 0, entrustingOrg);

        // 行6(idx 5): 工程名称
        appendCellValue(sheet, 5, 0, projectName);

        // 试验编号和报告日期
        appendCellValue(sheet, 4, 10, testNumber);
        appendCellValue(sheet, 5, 10, reportDate);
    }

    /**
     * 在单元格原有内容后追加数据
     */
    private void appendCellValue(Sheet sheet, int rowIndex, int colIndex, String appendValue) {
        if (appendValue == null || appendValue.isEmpty()) {
            return;
        }
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
            cell.setCellValue(appendValue);
        } else {
            // 获取原有内容并追加新数据
            String originalValue = "";
            if (cell.getCellType() == CellType.STRING) {
                originalValue = cell.getStringCellValue();
            }
            cell.setCellValue(originalValue + appendValue);
        }
    }

    /**
     * 重复字符指定次数
     */
    private String repeatChar(char c, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * 填充数据行
     * 根据模板列结构：
     * - A(0): 试样编号
     * - B(1): 钻孔编号
     * - C(2): 取样深度
     * - D(3): 野外定名
     * - E(4): 颜色
     * - F-N(5-13): 点荷载强度IS(50)的9个单值
     * - O(14): 点荷载强度平均值IS(50)
     * - P(15): 备注
     */
    private void fillDataRow(Sheet sheet, int rowIndex, SampleGroupData data) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }

        // A-E基本信息
        setCellValue(row, 0, data.sampleNo);
        setCellValue(row, 1, data.drillHoleNo);
        setCellValue(row, 2, data.sampleDepth);
        setCellValue(row, 3, formatFieldNameForWrap(data.fieldName)); // 野外定名（自动换行处理）
        setCellValue(row, 4, data.rockColor);

        // F-N(5-13): 填充点荷载强度值，位置与原始表格一一对应，最多9个
        int n = Math.min(data.pointLoadValues.size(), MAX_POINT_LOAD_VALUES);
        for (int i = 0; i < n; i++) {
            BigDecimal val = data.pointLoadValues.get(i);
            if (val == null)
                continue;
            boolean excl = data.excluded != null && i < data.excluded.length && data.excluded[i];
            Cell cell = row.getCell(5 + i);
            if (cell == null)
                cell = row.createCell(5 + i);
            if (excl) {
                // 剔除值：字符串，*前缀，保留3位有效数字
                BigDecimal rounded = val.round(new MathContext(3, RoundingMode.HALF_UP));
                // 保留末尾零，确保显示位数一致（如 0.800）
                int scale = 3 - rounded.precision() + rounded.scale();
                if (scale > rounded.scale()) {
                    rounded = rounded.setScale(scale, RoundingMode.UNNECESSARY);
                }
                cell.setCellValue("*" + rounded.toPlainString());
            } else {
                // 正常值：数值，保留3位有效数字
                CellValueHelper.setCellValueWithSignificantDigits(val, 3, RoundingMode.HALF_UP, cell);
            }
        }

        // O(14): 平均值由模板公式计算，仅按3位有效数字调整显示格式
        Cell averageCell = row.getCell(14);
        if (averageCell == null) {
            averageCell = row.createCell(14);
        }
        CellValueHelper.applySignificantDigitsFormat(data.averagePointLoad, 3, RoundingMode.HALF_UP, averageCell);

        // P(15): 备注
        setCellValue(row, 15, data.remark);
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
        if (value != null && !value.isEmpty()) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                row = sheet.createRow(rowIndex);
            }
            Cell cell = row.getCell(colIndex);
            if (cell == null) {
                cell = row.createCell(colIndex);
            }
            cell.setCellValue(value);
        }
    }

    /**
     * 设置单元格字符串值并左对齐（sheet级别）
     */
    private void setCellValueLeftAligned(Sheet sheet, int rowIndex, int colIndex, String value) {
        if (value != null && !value.isEmpty()) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                row = sheet.createRow(rowIndex);
            }
            Cell cell = row.getCell(colIndex);
            if (cell == null) {
                cell = row.createCell(colIndex);
            }
            cell.setCellValue(value);

            // 创建左对齐样式
            CellStyle style = sheet.getWorkbook().createCellStyle();
            if (cell.getCellStyle() != null) {
                style.cloneStyleFrom(cell.getCellStyle());
            }
            style.setAlignment(HorizontalAlignment.LEFT);
            cell.setCellStyle(style);
        }
    }

    /**
     * 设置单元格字符串值并右对齐（sheet级别）
     */
    private void setCellValueRightAligned(Sheet sheet, int rowIndex, int colIndex, String value) {
        if (value != null && !value.isEmpty()) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                row = sheet.createRow(rowIndex);
            }
            Cell cell = row.getCell(colIndex);
            if (cell == null) {
                cell = row.createCell(colIndex);
            }
            cell.setCellValue(value);

            // 创建右对齐样式
            CellStyle style = sheet.getWorkbook().createCellStyle();
            if (cell.getCellStyle() != null) {
                style.cloneStyleFrom(cell.getCellStyle());
            }
            style.setAlignment(HorizontalAlignment.RIGHT);
            cell.setCellStyle(style);
        }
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
            cell.setCellValue(value.doubleValue());
        }
    }

    /**
     * 生成文件名
     */
    private String generateFileName() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        return "岩石点荷载试验报告表_" + timestamp + ".xls";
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
        // 岩石点荷载(业务类型3)对应岩石试验角色 rock_tester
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
     * 填充人员信息到页脚（配置驱动）
     * 从 SIGNATURE_CONFIG 获取各角色位置和签名偏移
     */
    private void fillPersonnelInfo(HSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info,
            int totalPages, int copyRowCount, int copyEndRow) {
        if (info == null)
            return;

        SignatureLayoutConfig cfg = SIGNATURE_CONFIG;

        String approverName = info.getApproverName() != null ? info.getApproverName() : info.getReviewerName();
        String approverSign = info.getApproverSign();

        // 第一页页脚（无行偏移）
        fillPagePersonnel(workbook, sheet, info, cfg, 0, approverName, approverSign);

        // 后续页面页脚
        for (int page = 1; page < totalPages; page++) {
            int pageStartRow = copyEndRow + 1 + (page - 1) * copyRowCount;
            int rowOffset = pageStartRow - DATA_START_ROW;
            fillPagePersonnel(workbook, sheet, info, cfg, rowOffset, approverName, approverSign);
        }
    }

    /**
     * 填充单页人员信息和签名
     */
    private void fillPagePersonnel(HSSFWorkbook workbook, Sheet sheet, ReportPersonnelInfo info,
            SignatureLayoutConfig cfg, int rowOffset,
            String approverName, String approverSign) {
        boolean hasSecondLeader = hasText(info.getSecondLeaderName());
        int firstLeaderRow = cfg.firstLeaderRow + rowOffset;
        int secondLeaderRow = cfg.secondLeaderRow + rowOffset;

        resetProjectLeaderNameRegion(sheet, firstLeaderRow, secondLeaderRow, cfg.firstLeaderCol, !hasSecondLeader);

        // 填充姓名
        setCellValueOrBlank(sheet, firstLeaderRow, cfg.firstLeaderCol, info.getFirstLeaderName());
        setCellValueOrBlank(sheet, secondLeaderRow, cfg.secondLeaderCol,
                hasSecondLeader ? info.getSecondLeaderName() : "");
        appendCellValueSheet(sheet, cfg.testerRow + rowOffset, cfg.testerCol, info.getTesterName());
        appendCellValueSheet(sheet, cfg.checkerRow + rowOffset, cfg.checkerCol, info.getCheckerName());
        appendCellValueSheet(sheet, cfg.auditorRow + rowOffset, cfg.auditorCol, info.getAuditorName());
        appendCellValueSheet(sheet, cfg.authorizeRow + rowOffset, cfg.authorizeCol, info.getAuthorizeName());
        appendCellValueSheet(sheet, cfg.approverRow + rowOffset, cfg.approverCol, approverName);

        // 添加签名图片（传入X和Y偏移）
        SignOffset firstLeaderSignOffset = hasSecondLeader ? cfg.firstLeaderSign : SINGLE_FIRST_LEADER_SIGN_OFFSET;
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getFirstLeaderSign(), cfg.firstLeaderCol,
                cfg.firstLeaderRow + rowOffset, cfg.signHeight, firstLeaderSignOffset.x, firstLeaderSignOffset.y);
        if (hasSecondLeader) {
            PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getSecondLeaderSign(), cfg.secondLeaderCol,
                    cfg.secondLeaderRow + rowOffset, cfg.signHeight, cfg.secondLeaderSign.x, cfg.secondLeaderSign.y);
        }
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getTesterSign(), cfg.testerCol,
                cfg.testerRow + rowOffset, cfg.signHeight, cfg.testerSign.x, cfg.testerSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getCheckerSign(), cfg.checkerCol,
                cfg.checkerRow + rowOffset, cfg.signHeight, cfg.checkerSign.x, cfg.checkerSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getAuditorSign(), cfg.auditorCol,
                cfg.auditorRow + rowOffset, cfg.signHeight, cfg.auditorSign.x, cfg.auditorSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, info.getAuthorizeSign(), cfg.authorizeCol,
                cfg.authorizeRow + rowOffset, cfg.signHeight, cfg.authorizeSign.x, cfg.authorizeSign.y);
        PersonnelSignHelper.addSignImageHSSF(workbook, sheet, approverSign, cfg.approverCol,
                cfg.approverRow + rowOffset, cfg.signHeight, cfg.approverSign.x, cfg.approverSign.y);
    }

    /**
     * 追加值到单元格
     */
    private void appendCellValueSheet(Sheet sheet, int rowIndex, int colIndex, String value) {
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

    private void setCellValueOrBlank(Sheet sheet, int rowIndex, int colIndex, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null)
            row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex);
        if (cell == null)
            cell = row.createCell(colIndex);
        cell.setCellValue(value != null ? value : "");
    }

    private void resetProjectLeaderNameRegion(Sheet sheet, int firstRow, int secondRow, int colIndex,
            boolean singleLeader) {
        CellRangeAddress leaderNameRange = new CellRangeAddress(firstRow, secondRow, colIndex, colIndex);
        List<Integer> removeIndices = new ArrayList<>();
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            if (isRegionIntersecting(sheet.getMergedRegion(i), leaderNameRange)) {
                removeIndices.add(i);
            }
        }
        for (int i = removeIndices.size() - 1; i >= 0; i--) {
            sheet.removeMergedRegion(removeIndices.get(i));
        }
        if (singleLeader) {
            sheet.addMergedRegion(leaderNameRange);
        }
    }

    private boolean isRegionIntersecting(CellRangeAddress first, CellRangeAddress second) {
        return first.getFirstRow() <= second.getLastRow()
                && first.getLastRow() >= second.getFirstRow()
                && first.getFirstColumn() <= second.getLastColumn()
                && first.getLastColumn() >= second.getFirstColumn();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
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
            log.warn("岩石点荷载填充人员签名：文件路径为空，跳过");
            return existingFilePath;
        }

        String realPath = UtumConfig.getProfile() + existingFilePath.replace("/profile", "");
        File file = new File(realPath);
        if (!file.exists()) {
            log.warn("岩石点荷载填充人员签名：文件不存在: {}", realPath);
            return existingFilePath;
        }

        try {
            // 1. 打开已有 XLS 文件
            HSSFWorkbook workbook;
            try (FileInputStream fis = new FileInputStream(realPath)) {
                workbook = new HSSFWorkbook(fis);
            }
            Sheet sheet = workbook.getSheetAt(0);

            // 2. 计算分页参数和总页数
            int copyStartRow = DATA_START_ROW;
            int copyEndRow = FOOTER_START_ROW + FOOTER_ROWS - 1;
            int copyRowCount = copyEndRow - copyStartRow + 1;

            int lastRowNum = sheet.getLastRowNum();
            int totalPages;
            if (lastRowNum <= copyEndRow) {
                totalPages = 1;
            } else {
                totalPages = 1 + (int) Math.ceil((lastRowNum - copyEndRow) / (double) copyRowCount);
            }

            // 3. 获取人员信息
            String projectId = approval.getProjectId();
            ReportPersonnelInfo personnelInfo = getPersonnelInfo(projectId, approval);

            // 4. 填充人员信息到每页页脚
            fillPersonnelInfo(workbook, sheet, personnelInfo, totalPages, copyRowCount, copyEndRow);

            // 5. 覆盖保存原文件
            try (FileOutputStream fos = new FileOutputStream(realPath)) {
                workbook.write(fos);
            }
            workbook.close();

            log.info("岩石点荷载人员签名填充完成: {}", realPath);
            return existingFilePath;

        } catch (Exception e) {
            log.error("岩石点荷载人员签名填充失败: {}", realPath, e);
            return existingFilePath;
        }
    }

    /**
     * 添加签章图片
     * MA章放在表名左边，检验检测专用章放在表名右边
     * 使用StampImageHelper工具类，保持图片原始纵横比
     */
    private void addStampImages(HSSFWorkbook workbook, Sheet sheet) {
        // 岩石点荷载模板: MA章col=0 (C列), 检验章col=14 (M列)
        StampImageHelper.addStampImagesHSSF(workbook, sheet, 0, 0, 14, 0);
    }
}
