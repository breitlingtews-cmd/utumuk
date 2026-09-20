package com.utum.soiltest.util;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.Locale;

/** 读取公式计算完成后的成果表单元格显示文本。 */
public final class ReportPreviewCellReader {

    private final DataFormatter formatter = new DataFormatter(Locale.CHINA);
    private final FormulaEvaluator evaluator;

    public ReportPreviewCellReader(Workbook workbook) {
        this.evaluator = workbook.getCreationHelper().createFormulaEvaluator();
    }

    public String text(Sheet sheet, int rowIndex, int columnIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            return "";
        }
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return "";
        }
        String value = formatter.formatCellValue(cell, evaluator);
        return value == null ? "" : value.trim();
    }

    public String valueAfterLabel(Sheet sheet, int rowIndex, int columnIndex, String label) {
        String value = text(sheet, rowIndex, columnIndex);
        if (value.isEmpty() || label == null || label.isEmpty()) {
            return value;
        }
        String normalizedLabel = label.replace('：', ':').replaceAll("\\s+", "");
        String normalizedValue = value.replace('：', ':');
        String compactValue = normalizedValue.replaceAll("\\s+", "");
        if (!compactValue.startsWith(normalizedLabel)) {
            return value;
        }
        int colonIndex = normalizedValue.indexOf(':');
        return colonIndex >= 0 ? normalizedValue.substring(colonIndex + 1).trim() : "";
    }
}
