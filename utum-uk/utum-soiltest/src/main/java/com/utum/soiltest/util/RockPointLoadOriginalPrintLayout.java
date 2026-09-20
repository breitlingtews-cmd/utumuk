package com.utum.soiltest.util;

import org.apache.poi.hssf.usermodel.HSSFFooter;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Name;
import org.apache.poi.ss.util.CellRangeAddress;

/** 岩石点荷载原始记录：每页重复完整表头，正文按一组9个试件分页。 */
public final class RockPointLoadOriginalPrintLayout {
    public static final int HEADER_ROW_COUNT = 6;
    public static final int SPECIMENS_PER_PAGE = 9;

    private RockPointLoadOriginalPrintLayout() {
    }

    public static void apply(HSSFSheet sheet, int groupCount, boolean includeWeatheringDegree) {
        if (groupCount < 1) {
            throw new IllegalArgumentException("没有可打印的岩石点荷载记录");
        }
        int lastRow = HEADER_ROW_COUNT + groupCount * SPECIMENS_PER_PAGE - 1;
        int lastColumn = includeWeatheringDegree ? 17 : 16;
        if (lastRow > sheet.getLastRowNum()) {
            throw new IllegalArgumentException("岩石点荷载记录超出模板可打印范围");
        }

        HSSFWorkbook workbook = sheet.getWorkbook();
        int sheetIndex = workbook.getSheetIndex(sheet);
        CellRangeAddress printArea = new CellRangeAddress(0, lastRow, 0, lastColumn);
        if (!updatePrintName(sheet, "Print_Area", printArea)) {
            workbook.setPrintArea(sheetIndex, 0, lastColumn, 0, lastRow);
        }
        CellRangeAddress titles = new CellRangeAddress(0, HEADER_ROW_COUNT - 1, 0, 255);
        if (!updatePrintName(sheet, "Print_Titles", titles)) {
            sheet.setRepeatingRows(new CellRangeAddress(0, HEADER_ROW_COUNT - 1, -1, -1));
        }

        for (int rowBreak : sheet.getRowBreaks()) {
            sheet.removeRowBreak(rowBreak);
        }
        for (int columnBreak : sheet.getColumnBreaks()) {
            sheet.removeColumnBreak(columnBreak);
        }
        for (int pageEnd = HEADER_ROW_COUNT + SPECIMENS_PER_PAGE - 1;
             pageEnd < lastRow; pageEnd += SPECIMENS_PER_PAGE) {
            sheet.setRowBreak(pageEnd);
        }
        // 自适应页数会忽略手动分页，沿用模板现有缩放比例来保留每组的分页边界。
        sheet.setFitToPage(false);
        applyPageNumberFooter(sheet);
    }

    public static void applyPageNumberFooter(HSSFSheet sheet) {
        sheet.getFooter().setRight("&9第 " + HSSFFooter.page() + " 页，共 " + HSSFFooter.numPages() + " 页");
    }

    private static boolean updatePrintName(HSSFSheet sheet, String nameKey, CellRangeAddress range) {
        HSSFWorkbook workbook = sheet.getWorkbook();
        int sheetIndex = workbook.getSheetIndex(sheet);
        boolean updated = false;
        // 旧版XLS的打印名称可能无法通过getPrintArea/getRepeatingRows识别，直接更新避免重复创建。
        for (int index = 0; index < workbook.getNumberOfNames(); index++) {
            Name name = workbook.getNameAt(index);
            if (nameKey.equalsIgnoreCase(name.getNameName())
                    && (name.getSheetIndex() < 0 || name.getSheetIndex() == sheetIndex)) {
                name.setRefersToFormula(range.formatAsString(sheet.getSheetName(), true));
                updated = true;
            }
        }
        return updated;
    }
}
