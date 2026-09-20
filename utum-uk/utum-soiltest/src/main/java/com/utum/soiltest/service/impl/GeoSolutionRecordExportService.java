package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.StringUtils;
import com.utum.soiltest.domain.GeoSolutionCalibrationItem;
import com.utum.soiltest.domain.GeoSolutionCalibrationSheet;
import com.utum.soiltest.domain.GeoSolutionCalibrationTrial;
import com.utum.soiltest.domain.GeoSolutionPreparation;
import com.utum.soiltest.service.IGeoSolutionRecordService;
import com.utum.soiltest.util.StandardSolutionCalibrationCalculator;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class GeoSolutionRecordExportService {
    private static final String CALIBRATION_TEMPLATE = "template/标准溶液标定记录表.xls";
    private static final String PREPARATION_TEMPLATE = "template/溶液配制记录表.xls";
    private static final int CALIBRATION_GROUPS_PER_SHEET = 4;
    private static final int CALIBRATION_DATA_START_ROW = 5;
    private static final int CALIBRATION_STYLE_START_ROW = 11;
    private static final int PREPARATION_STYLE_START_ROW = 4;
    private static final String UNIT_G_L = "G_L";
    private static final String UNIT_NONE = "NONE";
    private static final Set<String> SUBSCRIPT_FORMULAS = new HashSet<>(Arrays.asList(
            "AgNO3", "CaCO3", "Na2CO3"));

    @Autowired
    private IGeoSolutionRecordService recordService;

    public String exportCalibration(String sheetId, String projectId) {
        GeoSolutionCalibrationSheet record = recordService.selectSheetById(sheetId, projectId);
        String fileName = safeName(record.getRecordName()) + "_" + DateUtils.dateTimenow() + ".xls";
        return exportCalibrationWorkbook(Collections.singletonList(record), fileName);
    }

    public String exportCalibrations(GeoSolutionCalibrationSheet query) {
        List<GeoSolutionCalibrationSheet> records = recordService.selectSheetExportList(query);
        String start = formatDate(query == null ? null : query.getStartDate(), "yyyyMMdd");
        String end = formatDate(query == null ? null : query.getEndDate(), "yyyyMMdd");
        String range = start.isEmpty() && end.isEmpty() ? "全部"
                : (start.isEmpty() ? "不限" : start) + "-" + (end.isEmpty() ? "不限" : end);
        String fileName = "标准溶液标定记录_" + safeName(range) + "_" + DateUtils.dateTimenow() + ".xls";
        return exportCalibrationWorkbook(records, fileName);
    }

    private String exportCalibrationWorkbook(List<GeoSolutionCalibrationSheet> records, String fileName) {
        List<CalibrationGroup> groups = new ArrayList<>();
        for (GeoSolutionCalibrationSheet record : records) {
            if (record.getItems() == null) {
                continue;
            }
            for (GeoSolutionCalibrationItem item : record.getItems()) {
                groups.add(new CalibrationGroup(record, item));
            }
        }
        if (groups.isEmpty()) {
            throw new ServiceException("没有符合条件的标定记录可导出");
        }

        try (HSSFWorkbook workbook = openTemplate(CALIBRATION_TEMPLATE)) {
            while (workbook.getNumberOfSheets() > 1) {
                workbook.removeSheetAt(workbook.getNumberOfSheets() - 1);
            }
            String templatePrintArea = printAreaRange(workbook.getPrintArea(0));
            int sheetCount = (groups.size() + CALIBRATION_GROUPS_PER_SHEET - 1)
                    / CALIBRATION_GROUPS_PER_SHEET;
            for (int sheetIndex = 1; sheetIndex < sheetCount; sheetIndex++) {
                workbook.cloneSheet(0);
                workbook.setSheetName(sheetIndex, "标定记录" + (sheetIndex + 1));
                if (StringUtils.isNotBlank(templatePrintArea)) {
                    workbook.setPrintArea(sheetIndex, templatePrintArea);
                }
            }

            Map<String, HSSFCellStyle> significantStyles = new HashMap<>();
            Map<String, HSSFCellStyle> fixedDecimalStyles = new HashMap<>();
            Map<Short, HSSFFont> subscriptFonts = new HashMap<>();
            for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {
                HSSFSheet sheet = workbook.getSheetAt(sheetIndex);
                clearCalibrationData(sheet);
                int firstGroup = sheetIndex * CALIBRATION_GROUPS_PER_SHEET;
                int groupsOnSheet = Math.min(CALIBRATION_GROUPS_PER_SHEET, groups.size() - firstGroup);
                for (int groupOffset = 0; groupOffset < groupsOnSheet; groupOffset++) {
                    CalibrationGroup group = groups.get(firstGroup + groupOffset);
                    GeoSolutionCalibrationSheet record = group.record;
                    GeoSolutionCalibrationItem item = group.item;
                    StandardSolutionCalibrationCalculator.calculate(item);
                    int groupStartRow = CALIBRATION_DATA_START_ROW + groupOffset * 3;
                    for (int trialIndex = 0; trialIndex < 3; trialIndex++) {
                        HSSFRow row = getOrCreateRow(sheet, groupStartRow + trialIndex);
                        GeoSolutionCalibrationTrial trial = item.getTrials() != null
                                && item.getTrials().size() > trialIndex ? item.getTrials().get(trialIndex) : null;
                        if (trialIndex == 0) {
                            setText(row, 0, formatDate(record.getCalibrationDate(), "yyyy.MM.dd"));
                            setSignificantDecimal(row, 7, item.getAverageResult(), significantStyles);
                            setText(row, 8, record.getOperatorName());
                            setText(row, 9, record.getRemark());
                        }
                        setChemicalFormula(row, 1, item.getSolutionName(), subscriptFonts);
                        setDecimal(row, 2, item.getNominalConcentration());
                        setChemicalFormula(row, 3, item.getReferenceSolutionName(), subscriptFonts);
                        setDecimal(row, 4, item.getReferenceConcentration());
                        setFixedDecimal(row, 5, trial == null ? null : trial.getStandardVolume(),
                                fixedDecimalStyles);
                        setFixedDecimal(row, 6, item.getReferenceVolume(), fixedDecimalStyles);
                    }
                }
            }
            return saveWorkbook(workbook, fileName);
        } catch (IOException e) {
            throw new ServiceException("标准溶液标定记录导出失败: " + e.getMessage());
        }
    }

    public String exportPreparation(GeoSolutionPreparation query, String projectId) {
        List<GeoSolutionPreparation> records = recordService.selectPreparationExportList(query);
        try (HSSFWorkbook workbook = openTemplate(PREPARATION_TEMPLATE)) {
            HSSFSheet sheet = workbook.getSheetAt(0);
            int dataStartRow = 4;
            prepareRows(sheet, dataStartRow, records.size(), 7, 1, PREPARATION_STYLE_START_ROW);
            Map<String, HSSFCellStyle> concentrationTextStyles = new HashMap<>();
            for (int i = 0; i < records.size(); i++) {
                GeoSolutionPreparation record = records.get(i);
                HSSFRow row = getOrCreateRow(sheet, dataStartRow + i);
                setText(row, 0, formatDate(record.getPreparationDate(), "yyyy.MM.dd"));
                setText(row, 1, record.getSolutionName());
                setPreparationConcentration(row, 2, record.getPreparedConcentration(),
                        record.getConcentrationUnit(), true, concentrationTextStyles);
                setText(row, 3, "1".equals(record.getStandardized()) ? "☑是       □否" : "□是       ☑否");
                setPreparationConcentration(row, 4, record.getStandardizedConcentration(),
                        record.getConcentrationUnit(), false, concentrationTextStyles);
                setText(row, 5, record.getOperatorName());
                setText(row, 6, record.getRemark());
            }
            workbook.setPrintArea(0, 0, 6, 0, Math.max(dataStartRow + records.size() - 1, 17));
            String start = formatDate(query == null ? null : query.getStartDate(), "yyyyMMdd");
            String end = formatDate(query == null ? null : query.getEndDate(), "yyyyMMdd");
            String range = start.isEmpty() && end.isEmpty() ? "全部"
                    : (start.isEmpty() ? "不限" : start) + "-" + (end.isEmpty() ? "不限" : end);
            String fileName = "溶液配制记录_" + safeName(range) + "_" + DateUtils.dateTimenow() + ".xls";
            return saveWorkbook(workbook, fileName);
        } catch (IOException e) {
            throw new ServiceException("溶液配制记录导出失败: " + e.getMessage());
        }
    }

    private HSSFWorkbook openTemplate(String path) throws IOException {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream inputStream = resource.getInputStream()) {
            return new HSSFWorkbook(inputStream);
        }
    }

    private void prepareRows(HSSFSheet sheet, int startRow, int requiredRows, int columnCount, int styleCycle,
                             int styleStartRow) {
        HSSFCell[][] styleCells = new HSSFCell[styleCycle][columnCount];
        short[] rowHeights = new short[styleCycle];
        for (int styleOffset = 0; styleOffset < styleCycle; styleOffset++) {
            HSSFRow styleRow = sheet.getRow(styleStartRow + styleOffset);
            rowHeights[styleOffset] = styleRow == null ? sheet.getDefaultRowHeight() : styleRow.getHeight();
            for (int column = 0; column < columnCount; column++) {
                styleCells[styleOffset][column] = styleRow == null ? null : styleRow.getCell(column);
            }
        }
        for (int i = sheet.getNumMergedRegions() - 1; i >= 0; i--) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            if (region.getLastRow() >= startRow) {
                sheet.removeMergedRegion(i);
            }
        }
        for (int offset = 0; offset < requiredRows; offset++) {
            int rowIndex = startRow + offset;
            HSSFRow row = getOrCreateRow(sheet, rowIndex);
            int styleOffset = offset % styleCycle;
            row.setHeight(rowHeights[styleOffset]);
            for (int column = 0; column < columnCount; column++) {
                HSSFCell sourceCell = styleCells[styleOffset][column];
                HSSFCell cell = getOrCreateCell(row, column);
                if (sourceCell != null && sourceCell.getCellStyle() != null) {
                    cell.setCellStyle(sourceCell.getCellStyle());
                }
                cell.setCellValue("");
            }
        }
        for (int rowIndex = sheet.getLastRowNum(); rowIndex >= startRow + requiredRows; rowIndex--) {
            HSSFRow trailingRow = sheet.getRow(rowIndex);
            if (trailingRow != null) {
                sheet.removeRow(trailingRow);
            }
        }
    }

    private void clearCalibrationData(HSSFSheet sheet) {
        int rowCount = CALIBRATION_GROUPS_PER_SHEET * 3;
        int columnCount = 10;
        int styleCycle = 3;
        HSSFCellStyle[][] visibleStyles = new HSSFCellStyle[styleCycle][columnCount];
        short[] rowHeights = new short[styleCycle];
        for (int styleOffset = 0; styleOffset < styleCycle; styleOffset++) {
            HSSFRow styleRow = getOrCreateRow(sheet, CALIBRATION_STYLE_START_ROW + styleOffset);
            rowHeights[styleOffset] = styleRow.getHeight();
            for (int column = 0; column < columnCount; column++) {
                visibleStyles[styleOffset][column] = getOrCreateCell(styleRow, column).getCellStyle();
            }
        }
        for (int rowOffset = 0; rowOffset < rowCount; rowOffset++) {
            HSSFRow row = getOrCreateRow(sheet, CALIBRATION_DATA_START_ROW + rowOffset);
            int styleOffset = rowOffset % styleCycle;
            row.setHeight(rowHeights[styleOffset]);
            for (int column = 0; column < columnCount; column++) {
                HSSFCell cell = getOrCreateCell(row, column);
                cell.setCellStyle(visibleStyles[styleOffset][column]);
                cell.setCellValue("");
            }
        }
    }

    private HSSFRow getOrCreateRow(HSSFSheet sheet, int rowIndex) {
        HSSFRow row = sheet.getRow(rowIndex);
        return row == null ? sheet.createRow(rowIndex) : row;
    }

    private HSSFCell getOrCreateCell(HSSFRow row, int column) {
        HSSFCell cell = row.getCell(column);
        return cell == null ? row.createCell(column) : cell;
    }

    private void setText(HSSFRow row, int column, String value) {
        getOrCreateCell(row, column).setCellValue(value == null ? "" : value);
    }

    private void setChemicalFormula(HSSFRow row, int column, String value,
                                    Map<Short, HSSFFont> subscriptFonts) {
        HSSFCell cell = getOrCreateCell(row, column);
        if (value == null || !SUBSCRIPT_FORMULAS.contains(value)) {
            cell.setCellValue(value == null ? "" : value);
            return;
        }

        HSSFWorkbook workbook = row.getSheet().getWorkbook();
        short baseFontIndex = cell.getCellStyle().getFontIndex();
        HSSFFont baseFont = workbook.getFontAt(baseFontIndex);
        HSSFFont subscriptFont = subscriptFonts.computeIfAbsent(baseFontIndex,
                key -> createSubscriptFont(workbook, baseFont));
        HSSFRichTextString richText = new HSSFRichTextString(value);
        richText.applyFont(baseFont);
        for (int index = 0; index < value.length(); index++) {
            if (Character.isDigit(value.charAt(index))) {
                richText.applyFont(index, index + 1, subscriptFont);
            }
        }
        cell.setCellValue(richText);
    }

    private void setPreparationConcentration(HSSFRow row, int column, String value, String unit,
                                             boolean prepared, Map<String, HSSFCellStyle> styleCache) {
        HSSFCell cell = getOrCreateCell(row, column);
        if (UNIT_NONE.equals(unit)) {
            cell.setCellValue(prepared ? "——" : "");
            return;
        }
        if (StringUtils.isBlank(value)) {
            cell.setCellValue("");
            return;
        }

        String unitText = UNIT_G_L.equals(unit) ? "g/L" : "mol/L";
        cell.setCellValue(value + " " + unitText);
        String styleKey = String.valueOf(cell.getCellStyle().getIndex());
        HSSFCellStyle style = styleCache.computeIfAbsent(styleKey, key -> {
            HSSFCellStyle textStyle = row.getSheet().getWorkbook().createCellStyle();
            textStyle.cloneStyleFrom(cell.getCellStyle());
            textStyle.setShrinkToFit(true);
            return textStyle;
        });
        cell.setCellStyle(style);
    }

    private HSSFFont createSubscriptFont(HSSFWorkbook workbook, HSSFFont baseFont) {
        HSSFFont font = workbook.createFont();
        font.setFontName(baseFont.getFontName());
        font.setFontHeight(baseFont.getFontHeight());
        font.setBold(baseFont.getBold());
        font.setItalic(baseFont.getItalic());
        font.setStrikeout(baseFont.getStrikeout());
        font.setColor(baseFont.getColor());
        font.setUnderline(baseFont.getUnderline());
        font.setCharSet(baseFont.getCharSet());
        font.setTypeOffset(Font.SS_SUB);
        return font;
    }

    private void setDecimal(HSSFRow row, int column, BigDecimal value) {
        HSSFCell cell = getOrCreateCell(row, column);
        if (value == null) {
            cell.setCellValue("");
        } else {
            cell.setCellValue(value.doubleValue());
        }
    }

    private void setSignificantDecimal(HSSFRow row, int column, BigDecimal value,
                                       Map<String, HSSFCellStyle> styleCache) {
        HSSFCell cell = getOrCreateCell(row, column);
        if (value == null) {
            cell.setCellValue("");
            return;
        }

        BigDecimal rounded = StandardSolutionCalibrationCalculator.roundSignificant(value);
        cell.setCellValue(rounded.doubleValue());

        int scale = Math.max(0, rounded.scale());
        String format = decimalFormat(scale);
        String styleKey = cell.getCellStyle().getIndex() + ":" + format;
        HSSFCellStyle significantStyle = styleCache.computeIfAbsent(styleKey, key -> {
            HSSFCellStyle style = row.getSheet().getWorkbook().createCellStyle();
            style.cloneStyleFrom(cell.getCellStyle());
            style.setDataFormat(row.getSheet().getWorkbook().createDataFormat().getFormat(format));
            return style;
        });
        cell.setCellStyle(significantStyle);
    }

    private void setFixedDecimal(HSSFRow row, int column, BigDecimal value,
                                 Map<String, HSSFCellStyle> styleCache) {
        HSSFCell cell = getOrCreateCell(row, column);
        if (value == null) {
            cell.setCellValue("");
            return;
        }
        cell.setCellValue(value.doubleValue());
        String format = "0.00";
        String styleKey = cell.getCellStyle().getIndex() + ":" + format;
        HSSFCellStyle style = styleCache.computeIfAbsent(styleKey, key -> {
            HSSFCellStyle fixedStyle = row.getSheet().getWorkbook().createCellStyle();
            fixedStyle.cloneStyleFrom(cell.getCellStyle());
            fixedStyle.setDataFormat(row.getSheet().getWorkbook().createDataFormat().getFormat(format));
            return fixedStyle;
        });
        cell.setCellStyle(style);
    }

    private String printAreaRange(String printArea) {
        if (printArea == null) {
            return null;
        }
        int separator = printArea.indexOf('!');
        return separator >= 0 ? printArea.substring(separator + 1) : printArea;
    }

    private String decimalFormat(int scale) {
        if (scale <= 0) {
            return "0";
        }
        StringBuilder format = new StringBuilder("0.");
        for (int i = 0; i < scale; i++) {
            format.append('0');
        }
        return format.toString();
    }

    private String saveWorkbook(HSSFWorkbook workbook, String fileName) throws IOException {
        File directory = new File(UtumConfig.getProfile(), "solution-records");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("无法创建导出目录");
        }
        File outputFile = new File(directory, fileName);
        try (FileOutputStream outputStream = new FileOutputStream(outputFile)) {
            workbook.write(outputStream);
        }
        return "/profile/solution-records/" + fileName;
    }

    private String formatDate(Date date, String pattern) {
        return date == null ? "" : DateUtils.parseDateToStr(pattern, date);
    }

    private String safeName(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "全部";
        }
        String safe = value.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        return safe.length() > 80 ? safe.substring(0, 80) : safe;
    }

    private static final class CalibrationGroup {
        private final GeoSolutionCalibrationSheet record;
        private final GeoSolutionCalibrationItem item;

        private CalibrationGroup(GeoSolutionCalibrationSheet record, GeoSolutionCalibrationItem item) {
            this.record = record;
            this.item = item;
        }
    }

}
