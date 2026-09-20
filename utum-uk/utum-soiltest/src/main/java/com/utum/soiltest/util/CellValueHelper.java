package com.utum.soiltest.util;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * 单元格数值格式工具类
 * <p>
 * 用于在生成成果表时，根据有效数字个数设置单元格的显示格式。
 * <b>不修改原始数值</b>，仅通过设置单元格的 DataFormat 来控制显示的小数位数，
 * 使显示结果与有效数字对齐。
 * </p>
 *
 * <h3>有效数字示例</h3>
 * <ul>
 *   <li>2.880614 保留3位有效数字 → 显示 2.88（格式 "0.00"，2位小数）</li>
 *   <li>0.003456 保留3位有效数字 → 显示 0.00346（格式 "0.00000"，5位小数）</li>
 *   <li>12.345   保留4位有效数字 → 显示 12.35（格式 "0.00"，2位小数）</li>
 *   <li>123.456  保留3位有效数字 → 显示 123（格式 "0"，0位小数）</li>
 * </ul>
 */
public class CellValueHelper {

    private CellValueHelper() {
        // 工具类，禁止实例化
    }

    /**
     * 设置单元格的数值和格式，按有效数字个数控制显示小数位数。
     * <p>
     * 原始数值写入单元格不做修改，仅设置单元格格式使其按有效数字位数显示。
     * </p>
     *
     * @param value             原始数值数据
     * @param significantDigits 有效数字个数（必须 >= 1）
     * @param roundingMode      四舍五入方式（由 Excel 格式自动处理显示舍入，此参数预留扩展）
     * @param cell              POI Cell 单元格实例
     */
    public static void setCellValueWithSignificantDigits(BigDecimal value, int significantDigits,
                                                          RoundingMode roundingMode, Cell cell) {
        if (value == null || cell == null || significantDigits < 1) {
            return;
        }

        // 1. 写入原始数值，不做任何修改
        cell.setCellValue(value.doubleValue());

        // 2. 计算需要的小数位数
        int decimalPlaces = calcDecimalPlaces(value, significantDigits);

        // 3. 设置单元格数字格式
        applyCellFormat(cell, decimalPlaces);
    }

    /**
     * 设置单元格的数值和格式（double 类型重载）。
     *
     * @param value             原始数值数据
     * @param significantDigits 有效数字个数（必须 >= 1）
     * @param roundingMode      四舍五入方式（预留扩展）
     * @param cell              POI Cell 单元格实例
     */
    public static void setCellValueWithSignificantDigits(double value, int significantDigits,
                                                          RoundingMode roundingMode, Cell cell) {
        setCellValueWithSignificantDigits(BigDecimal.valueOf(value), significantDigits, roundingMode, cell);
    }

    /**
     * 根据数值和有效数字个数，计算需要显示的小数位数。
     * <p>
     * 计算公式：decimalPlaces = significantDigits - floor(log10(|value|)) - 1
     * </p>
     *
     * <h3>示例</h3>
     * <pre>
     *   calcDecimalPlaces(2.880614, 3) → 2    （整数部分1位，需要2位小数）
     *   calcDecimalPlaces(0.003456, 3) → 5    （前导零不计，需要5位小数）
     *   calcDecimalPlaces(12.345,   4) → 2    （整数部分2位，需要2位小数）
     *   calcDecimalPlaces(123.456,  3) → 0    （整数部分3位，需要0位小数）
     *   calcDecimalPlaces(1234.5,   3) → 0    （整数部分超过有效位数，最少0位）
     * </pre>
     *
     * @param value             数值
     * @param significantDigits 有效数字个数
     * @return 需要的小数位数，最小为 0
     */
    public static int calcDecimalPlaces(BigDecimal value, int significantDigits) {
        if (value == null || value.compareTo(BigDecimal.ZERO) == 0) {
            // 零值默认返回 significantDigits - 1 位小数
            return Math.max(significantDigits - 1, 0);
        }

        double absValue = value.abs().doubleValue();
        // 整数部分的位数 = floor(log10(|value|)) + 1
        int integerDigitCount = (int) Math.floor(Math.log10(absValue)) + 1;
        int decimalPlaces = significantDigits - integerDigitCount;

        return Math.max(decimalPlaces, 0);
    }

    /**
     * 通过 Sheet、行索引和列索引设置单元格有效数字格式。
     * <p>
     * 如果指定位置没有行或单元格，会自动创建。
     * </p>
     *
     * @param sheet             工作表实例
     * @param rowIndex          行索引（0-based）
     * @param colIndex          列索引（0-based）
     * @param value             原始数值数据
     * @param significantDigits 有效数字个数
     * @param roundingMode      四舍五入方式
     */
    public static void setCellValueWithSignificantDigits(Sheet sheet, int rowIndex, int colIndex,
                                                          BigDecimal value, int significantDigits,
                                                          RoundingMode roundingMode) {
        if (sheet == null || value == null || significantDigits < 1) {
            return;
        }
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        setCellValueWithSignificantDigits(value, significantDigits, roundingMode, cell);
    }

    /**
     * 通过 Row 和列索引设置单元格有效数字格式。
     *
     * @param row               行实例
     * @param colIndex          列索引（0-based）
     * @param value             原始数值数据
     * @param significantDigits 有效数字个数
     * @param roundingMode      四舍五入方式
     */
    public static void setCellValueWithSignificantDigits(Row row, int colIndex, BigDecimal value,
                                                          int significantDigits, RoundingMode roundingMode) {
        if (row == null || value == null || significantDigits < 1) {
            return;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        setCellValueWithSignificantDigits(value, significantDigits, roundingMode, cell);
    }

    /**
     * 仅设置单元格格式，按有效数字个数控制显示小数位数。
     * <p>
     * 不修改单元格的原始值或公式，适用于公式单元格的显示格式控制。
     * </p>
     *
     * @param value             用于计算显示小数位数的数值
     * @param significantDigits 有效数字个数（必须 >= 1）
     * @param cell              POI Cell 单元格实例
     */
    public static void applySignificantDigitsFormat(BigDecimal value, int significantDigits, Cell cell) {
        applySignificantDigitsFormat(value, significantDigits, RoundingMode.HALF_UP, cell);
    }

    /**
     * 仅设置单元格格式，按有效数字个数控制显示小数位数。
     * <p>
     * 不修改单元格的原始值或公式，适用于公式单元格的显示格式控制。
     * </p>
     *
     * @param value             用于计算显示小数位数的数值
     * @param significantDigits 有效数字个数（必须 >= 1）
     * @param roundingMode      四舍五入方式
     * @param cell              POI Cell 单元格实例
     */
    public static void applySignificantDigitsFormat(BigDecimal value, int significantDigits,
                                                     RoundingMode roundingMode, Cell cell) {
        if (value == null || cell == null || significantDigits < 1) {
            return;
        }
        BigDecimal rounded = value.round(new MathContext(significantDigits, roundingMode));
        applyCellFormat(cell, calcDecimalPlaces(rounded, significantDigits));
    }

    /**
     * 设置单元格的数值和格式，按固定小数位数控制显示。
     * <p>
     * 原始数值写入单元格不做修改，仅设置单元格格式使其按指定小数位显示。
     * </p>
     *
     * @param value         原始数值数据
     * @param decimalPlaces 小数位数，最小为0
     * @param cell          POI Cell 单元格实例
     */
    public static void setCellValueWithDecimalPlaces(BigDecimal value, int decimalPlaces, Cell cell) {
        if (value == null || cell == null) {
            return;
        }
        cell.setCellValue(value.doubleValue());
        applyCellFormat(cell, Math.max(decimalPlaces, 0));
    }

    /**
     * 设置单元格的数值和格式（double 类型重载），按固定小数位数控制显示。
     *
     * @param value         原始数值数据
     * @param decimalPlaces 小数位数，最小为0
     * @param cell          POI Cell 单元格实例
     */
    public static void setCellValueWithDecimalPlaces(double value, int decimalPlaces, Cell cell) {
        setCellValueWithDecimalPlaces(BigDecimal.valueOf(value), decimalPlaces, cell);
    }

    /**
     * 通过 Sheet、行索引和列索引设置单元格固定小数位格式。
     *
     * @param sheet         工作表实例
     * @param rowIndex      行索引（0-based）
     * @param colIndex      列索引（0-based）
     * @param value         原始数值数据
     * @param decimalPlaces 小数位数，最小为0
     */
    public static void setCellValueWithDecimalPlaces(Sheet sheet, int rowIndex, int colIndex,
                                                      BigDecimal value, int decimalPlaces) {
        if (sheet == null || value == null) {
            return;
        }
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        setCellValueWithDecimalPlaces(value, decimalPlaces, cell);
    }

    /**
     * 通过 Row 和列索引设置单元格固定小数位格式。
     *
     * @param row           行实例
     * @param colIndex      列索引（0-based）
     * @param value         原始数值数据
     * @param decimalPlaces 小数位数，最小为0
     */
    public static void setCellValueWithDecimalPlaces(Row row, int colIndex, BigDecimal value,
                                                      int decimalPlaces) {
        if (row == null || value == null) {
            return;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        setCellValueWithDecimalPlaces(value, decimalPlaces, cell);
    }

    /**
     * 设置单元格的数值和科学计数法格式。
     * <p>
     * 原始数值写入单元格不做修改，仅设置单元格格式使其按科学计数法显示。
     * 例如 decimalPlaces=2 时，显示格式为 {@code 0.00E+00}。
     * </p>
     *
     * @param value         原始数值数据
     * @param decimalPlaces 科学计数法尾数小数位数，最小为0
     * @param cell          POI Cell 单元格实例
     */
    public static void setCellValueWithScientificNotation(BigDecimal value, int decimalPlaces, Cell cell) {
        if (value == null || cell == null) {
            return;
        }
        cell.setCellValue(value.doubleValue());
        applyCellFormat(cell, buildScientificFormatPattern(decimalPlaces));
    }

    /**
     * 通过 Row 和列索引设置单元格科学计数法格式。
     *
     * @param row           行实例
     * @param colIndex      列索引（0-based）
     * @param value         原始数值数据
     * @param decimalPlaces 科学计数法尾数小数位数，最小为0
     */
    public static void setCellValueWithScientificNotation(Row row, int colIndex, BigDecimal value,
                                                           int decimalPlaces) {
        if (row == null || value == null) {
            return;
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        setCellValueWithScientificNotation(value, decimalPlaces, cell);
    }

    /**
     * 通过 Sheet、行索引和列索引设置单元格科学计数法格式。
     *
     * @param sheet         工作表实例
     * @param rowIndex      行索引（0-based）
     * @param colIndex      列索引（0-based）
     * @param value         原始数值数据
     * @param decimalPlaces 科学计数法尾数小数位数，最小为0
     */
    public static void setCellValueWithScientificNotation(Sheet sheet, int rowIndex, int colIndex,
                                                           BigDecimal value, int decimalPlaces) {
        if (sheet == null || value == null) {
            return;
        }
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        setCellValueWithScientificNotation(row, colIndex, value, decimalPlaces);
    }

    /**
     * 设置单元格数值，当值过小（大于0但小于最小值）时，用最小值替代写入。
     * <p>
     * 不修改单元格的默认格式，仅控制写入的数值。
     * 适用于 mmol/kg、% 等列，防止数值过小被显示为 0。
     * </p>
     *
     * @param sheet    工作表实例
     * @param rowIndex 行索引（0-based）
     * @param colIndex 列索引（0-based）
     * @param value    原始数值
     * @param minValue 最小值，例如 new BigDecimal("0.001")
     */
    public static void setCellDecimalValueWithMinimum(Sheet sheet, int rowIndex, int colIndex,
                                                       BigDecimal value, BigDecimal minValue) {
        if (value == null || sheet == null) {
            return;
        }
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        setCellDecimalValueWithMinimum(value, minValue, cell);
    }

    /**
     * 设置单元格数值，当值过小（大于0但小于最小值）时，用最小值替代写入。
     * <p>
     * 不修改单元格的默认格式。
     * </p>
     *
     * @param value    原始数值
     * @param minValue 最小值，例如 new BigDecimal("0.001")
     * @param cell     单元格实例
     */
    public static void setCellDecimalValueWithMinimum(BigDecimal value, BigDecimal minValue, Cell cell) {
        if (value == null || cell == null) {
            return;
        }
        // 当值大于0但小于最小值时，用最小值替代
        if (value.compareTo(BigDecimal.ZERO) > 0 && minValue != null && value.compareTo(minValue) < 0) {
            cell.setCellValue(minValue.doubleValue());
        } else {
            cell.setCellValue(value.doubleValue());
        }
    }

    /**
     * 根据小数位数生成 Excel 数字格式字符串。
     * <p>
     * 例如：decimalPlaces=2 → "0.00"，decimalPlaces=0 → "0"
     * </p>
     *
     * @param decimalPlaces 小数位数
     * @return 格式字符串
     */
    public static String buildFormatPattern(int decimalPlaces) {
        if (decimalPlaces <= 0) {
            return "0";
        }
        StringBuilder sb = new StringBuilder("0.");
        for (int i = 0; i < decimalPlaces; i++) {
            sb.append('0');
        }
        return sb.toString();
    }

    /**
     * 根据尾数小数位数生成 Excel 科学计数法格式字符串。
     * <p>
     * 例如：decimalPlaces=2 → "0.00E+00"，decimalPlaces=0 → "0E+00"
     * </p>
     *
     * @param decimalPlaces 尾数小数位数
     * @return 科学计数法格式字符串
     */
    public static String buildScientificFormatPattern(int decimalPlaces) {
        if (decimalPlaces <= 0) {
            return "0E+00";
        }
        StringBuilder sb = new StringBuilder("0.");
        for (int i = 0; i < decimalPlaces; i++) {
            sb.append('0');
        }
        sb.append("E+00");
        return sb.toString();
    }

    /**
     * 为单元格应用数字格式，保留现有样式的其他设置不变。
     *
     * @param cell          单元格
     * @param decimalPlaces 小数位数
     */
    private static void applyCellFormat(Cell cell, int decimalPlaces) {
        applyCellFormat(cell, buildFormatPattern(decimalPlaces));
    }

    /**
     * 为单元格应用指定数字格式，保留现有样式的其他设置不变。
     *
     * @param cell    单元格
     * @param pattern Excel数字格式字符串
     */
    private static void applyCellFormat(Cell cell, String pattern) {
        Workbook workbook = cell.getSheet().getWorkbook();
        DataFormat dataFormat = workbook.createDataFormat();

        // 克隆现有样式，仅修改数字格式
        CellStyle newStyle = workbook.createCellStyle();
        if (cell.getCellStyle() != null) {
            newStyle.cloneStyleFrom(cell.getCellStyle());
        }
        newStyle.setDataFormat(dataFormat.getFormat(pattern));
        newStyle.setShrinkToFit(true);
        cell.setCellStyle(newStyle);
    }
}
