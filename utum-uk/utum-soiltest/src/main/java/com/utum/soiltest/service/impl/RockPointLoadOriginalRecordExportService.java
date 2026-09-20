package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.mapper.UkProjectRockPointLoadOriginalMapper;
import com.utum.soiltest.util.CellValueHelper;
import com.utum.soiltest.util.RockPointLoadOriginalPrintLayout;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** 岩石点荷载原始记录表导出。 */
@Service
public class RockPointLoadOriginalRecordExportService {
    private static final String TEMPLATE = "template/岩石点荷载试验原始记录表.xls";
    private static final String WEATHERING_TEMPLATE = "template/岩石点荷载试验原始记录表-含风化程度.xls";
    private static final int DATA_START_ROW = RockPointLoadOriginalPrintLayout.HEADER_ROW_COUNT;
    private static final int POINT_COUNT = RockPointLoadOriginalPrintLayout.SPECIMENS_PER_PAGE;
    private static final int SIGNIFICANT_DIGITS = 3;

    @Autowired
    private UkProjectRockPointLoadOriginalMapper mapper;

    @Autowired
    private GeoReportHeaderConfigServiceImpl headerConfigService;

    @Autowired
    private ExcelPdfConvertService excelPdfConvertService;

    public String exportGroup(String projectId, String sampleNo, boolean includeWeatheringDegree,
                              String executionStandard, Boolean instrumentChecked, String username,
                              String format) {
        List<UkProjectRockPointLoadOriginal> points =
                mapper.selectByProjectAndSampleNo(projectId, sampleNo);
        if (points == null || points.isEmpty()) {
            throw new ServiceException("没有找到可导出的岩石点荷载记录");
        }
        return export(projectId, java.util.Collections.singletonList(sampleNo),
                "岩石点荷载原始记录_" + safeName(points.get(0).getSampleNo()),
                includeWeatheringDegree, executionStandard, instrumentChecked, username, format);
    }

    public String exportProject(String projectId, boolean includeWeatheringDegree,
                                String executionStandard, Boolean instrumentChecked, String username,
                                String format) {
        List<String> sampleNos = mapper.selectSampleNosByProjectId(projectId);
        if (sampleNos == null || sampleNos.isEmpty()) {
            throw new ServiceException("当前项目没有可导出的岩石点荷载记录");
        }
        return export(projectId, sampleNos, "岩石点荷载原始记录_" + safeName(projectId),
                includeWeatheringDegree, executionStandard, instrumentChecked, username, format);
    }

    private String export(String projectId, List<String> sampleNos, String filePrefix,
                          boolean includeWeatheringDegree, String executionStandard,
                          Boolean instrumentChecked, String username, String format) {
        String exportFormat = format == null || format.trim().isEmpty()
                ? "excel" : format.trim().toLowerCase(Locale.ROOT);
        if (!"excel".equals(exportFormat) && !"pdf".equals(exportFormat)) {
            throw new ServiceException("导出格式只支持Excel或PDF");
        }
        try (HSSFWorkbook workbook = openTemplate(includeWeatheringDegree)) {
            retainOriginalSheet(workbook);
            HSSFSheet sheet = workbook.getSheetAt(0);
            clearTemplateInputData(sheet, includeWeatheringDegree);
            GeoReportHeaderConfig header = headerConfigService.resolveRockPointLoadExportConfig(
                    projectId, executionStandard, instrumentChecked);
            fillHeader(sheet, header, includeWeatheringDegree);

            int startRow = DATA_START_ROW;
            Map<String, HSSFCellStyle> significantStyles = new HashMap<>();
            for (String sampleNo : sampleNos) {
                List<UkProjectRockPointLoadOriginal> points =
                        mapper.selectByProjectAndSampleNo(projectId, sampleNo);
                if (points == null || points.isEmpty()) {
                    continue;
                }
                requireTemplateCapacity(sheet, startRow);
                fillSample(sheet, startRow, points, includeWeatheringDegree, significantStyles);
                startRow += POINT_COUNT;
            }

            if (startRow == DATA_START_ROW) {
                throw new ServiceException("没有找到可导出的岩石点荷载记录");
            }
            RockPointLoadOriginalPrintLayout.apply(
                    sheet, (startRow - DATA_START_ROW) / POINT_COUNT, includeWeatheringDegree);
            workbook.getCreationHelper().createFormulaEvaluator().evaluateAll();
            workbook.setActiveSheet(0);
            String filePath = saveWorkbook(workbook, filePrefix + "_" + DateUtils.dateTimenow()
                    + "_" + UUID.randomUUID().toString().replace("-", "") + ".xls");
            if ("pdf".equals(exportFormat)) {
                try {
                    filePath = excelPdfConvertService.convertProfileOriginalExcelToPdf(filePath);
                } catch (RuntimeException e) {
                    throw new ServiceException("岩石点荷载原始记录PDF导出失败: " + e.getMessage());
                }
            }
            if (executionStandard != null || instrumentChecked != null) {
                headerConfigService.saveRockPointLoadExportOptions(projectId,
                        header.getExecutionStandard(), header.getInstrumentChecked(), username);
            }
            return filePath;
        } catch (IOException e) {
            throw new ServiceException("岩石点荷载原始记录导出失败: " + e.getMessage());
        }
    }

    /** 一组试样的不可变归档源文件，由校核服务按选定顺序转换、合并。 */
    public void writeApprovalSnapshot(List<UkProjectRockPointLoadOriginal> points, GeoReportHeaderConfig header,
                                      boolean includeWeatheringDegree, File target) throws IOException {
        if (points == null || points.isEmpty() || points.size() > POINT_COUNT) {
            throw new ServiceException("点荷载试件数量应为1至9个，请检查试样分组");
        }
        try (HSSFWorkbook workbook = openTemplate(includeWeatheringDegree)) {
            retainOriginalSheet(workbook);
            HSSFSheet sheet = workbook.getSheetAt(0);
            clearTemplateInputData(sheet, includeWeatheringDegree);
            fillHeader(sheet, header, includeWeatheringDegree);
            fillSample(sheet, DATA_START_ROW, points, includeWeatheringDegree, new HashMap<>());
            RockPointLoadOriginalPrintLayout.apply(sheet, 1, includeWeatheringDegree);
            sheet.getFooter().setLeft("&9试验者：");
            sheet.getFooter().setCenter("&9校核者：");
            workbook.getCreationHelper().createFormulaEvaluator().evaluateAll();
            try (FileOutputStream output = new FileOutputStream(target)) { workbook.write(output); }
        }
    }

    private void fillHeader(HSSFSheet sheet, GeoReportHeaderConfig header,
                            boolean includeWeatheringDegree) {
        appendText(sheet, 2, 0, header == null ? null : header.getTestNumber());
        appendText(sheet, 2, includeWeatheringDegree ? 13 : 12, first(
                header == null ? null : header.getTestDate(),
                header == null ? null : header.getReportDate(),
                new SimpleDateFormat("yyyy.MM.dd").format(new Date())));
        fillExecutionStandard(sheet, header == null ? null : header.getExecutionStandard());
        boolean instrumentChecked = header == null || !Boolean.FALSE.equals(header.getInstrumentChecked());
        setText(sheet, 3, includeWeatheringDegree ? 13 : 12,
                "仪器设备：" + checkbox(instrumentChecked) + "点荷载试验仪(DHY-2型/KSY-Y12)");
    }

    private void fillExecutionStandard(HSSFSheet sheet, String executionStandard) {
        String standard = value(executionStandard);
        setText(sheet, 3, 0, "执行标准："
                + checkbox(GeoReportHeaderConfigServiceImpl.ROCK_POINT_LOAD_STANDARD_GB_T_50266_2013.equals(standard))
                + "GB/T50266-2013  "
                + checkbox(GeoReportHeaderConfigServiceImpl.ROCK_POINT_LOAD_STANDARD_JTG_E41_2005.equals(standard))
                + "JTG E41-2005 "
                + checkbox(GeoReportHeaderConfigServiceImpl.ROCK_POINT_LOAD_STANDARD_TB_10115_2014.equals(standard))
                + "TB10115-2014 "
                + checkbox(GeoReportHeaderConfigServiceImpl.ROCK_POINT_LOAD_STANDARD_SL_T_264_2020.equals(standard))
                + "SL/T264—2020 "
                + checkbox(GeoReportHeaderConfigServiceImpl.ROCK_POINT_LOAD_STANDARD_OTHER.equals(standard))
                + "其它");
    }

    private String checkbox(boolean checked) {
        return checked ? "☑" : "□";
    }

    private void fillSample(HSSFSheet sheet, int startRow,
                            List<UkProjectRockPointLoadOriginal> points,
                            boolean includeWeatheringDegree,
                            Map<String, HSSFCellStyle> significantStyles) {
        UkProjectRockPointLoadOriginal first = points.get(0);
        int offset = includeWeatheringDegree ? 1 : 0;
        int count = Math.min(points.size(), POINT_COUNT);
        for (int index = 0; index < count; index++) {
            UkProjectRockPointLoadOriginal point = points.get(index);
            int row = startRow + index;
            if (index == 0) {
                setText(sheet, row, 0, first.getSampleNo());
                setText(sheet, row, 1, first.getDrillHoleNo());
                setText(sheet, row, 2, first.getSampleDepth());
                setText(sheet, row, 3, first.getFieldName());
                setText(sheet, row, 4, first.getRockColor());
                if (includeWeatheringDegree) {
                    setText(sheet, row, 5, first.getWeatheringDegree());
                }
                setText(sheet, row, 5 + offset, first.getTestType());
                setText(sheet, row, 6 + offset, first.getTestState());
            }
            setSignificantDecimal(sheet, row, 7 + offset, point.getLoadingPointHeight(), significantStyles);
            setSignificantDecimal(sheet, row, 8 + offset, point.getSampleLength(), significantStyles);
            setSignificantDecimal(sheet, row, 9 + offset, point.getSampleWidth(), significantStyles);
            setSignificantDecimal(sheet, row, 10 + offset, point.getFailureHeight(), significantStyles);
            setSignificantDecimal(sheet, row, 11 + offset, point.getFailureWidth(), significantStyles);
            setSignificantDecimal(sheet, row, 12 + offset, point.getDe(), significantStyles);
            setSignificantDecimal(sheet, row, 13 + offset, point.getFailureLoad(), significantStyles);
            setSignificantDecimal(sheet, row, 14 + offset, point.getUncorrectedStrength(), significantStyles);
            setSignificantDecimal(sheet, row, 15 + offset, point.getPointLoadIndex(), significantStyles);
            setText(sheet, row, 16 + offset, point.getRemark());
        }
    }

    private HSSFWorkbook openTemplate(boolean includeWeatheringDegree) throws IOException {
        ClassPathResource resource = new ClassPathResource(
                includeWeatheringDegree ? WEATHERING_TEMPLATE : TEMPLATE);
        try (InputStream inputStream = resource.getInputStream()) {
            return new HSSFWorkbook(inputStream);
        }
    }

    private void retainOriginalSheet(HSSFWorkbook workbook) {
        if (workbook.getNumberOfSheets() == 0) {
            throw new ServiceException("岩石点荷载原始记录模板缺少工作表");
        }
        for (int index = workbook.getNumberOfSheets() - 1; index >= 1; index--) {
            workbook.removeSheetAt(index);
        }
    }

    private void clearTemplateInputData(HSSFSheet sheet, boolean includeWeatheringDegree) {
        int lastInputColumn = includeWeatheringDegree ? 17 : 16;
        for (int rowIndex = DATA_START_ROW; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            HSSFRow row = sheet.getRow(rowIndex);
            if (row == null) {
                continue;
            }
            for (int column = 0; column <= lastInputColumn; column++) {
                HSSFCell cell = row.getCell(column);
                if (cell != null && cell.getCellType() != CellType.FORMULA) {
                    cell.setBlank();
                }
            }
        }
    }

    private void requireTemplateCapacity(HSSFSheet sheet, int startRow) {
        if (startRow + POINT_COUNT - 1 > sheet.getLastRowNum()) {
            throw new ServiceException("岩石点荷载原始记录数量超过模板可填充范围");
        }
    }

    private String saveWorkbook(HSSFWorkbook workbook, String fileName) throws IOException {
        File directory = new File(UtumConfig.getProfile(), "soiltest/original-record");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("无法创建原始记录导出目录");
        }
        File outputFile = new File(directory, fileName);
        try (FileOutputStream outputStream = new FileOutputStream(outputFile)) {
            workbook.write(outputStream);
        }
        return "/profile/soiltest/original-record/" + fileName;
    }

    private void setText(HSSFSheet sheet, int row, int column, String value) {
        HSSFCell cell = cell(sheet, row, column);
        cell.setCellType(CellType.STRING);
        cell.setCellValue(value(value));
    }

    private void appendText(HSSFSheet sheet, int row, int column, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        HSSFCell cell = cell(sheet, row, column);
        String current = cell.getCellType() == CellType.STRING ? cell.getStringCellValue() : "";
        cell.setCellType(CellType.STRING);
        cell.setCellValue(current.replaceFirst("\\s+$", "") + value.trim());
    }

    private void setSignificantDecimal(HSSFSheet sheet, int row, int column, BigDecimal value,
                                       Map<String, HSSFCellStyle> styleCache) {
        HSSFCell cell = cell(sheet, row, column);
        if (value == null) {
            cell.setBlank();
            return;
        }
        cell.setCellValue(value.doubleValue());

        BigDecimal rounded = value.round(new MathContext(SIGNIFICANT_DIGITS, RoundingMode.HALF_UP));
        int decimalPlaces = CellValueHelper.calcDecimalPlaces(rounded, SIGNIFICANT_DIGITS);
        String format = CellValueHelper.buildFormatPattern(decimalPlaces);
        short baseStyleIndex = cell.getCellStyle().getIndex();
        String styleKey = baseStyleIndex + "|" + format;
        HSSFCellStyle style = styleCache.computeIfAbsent(styleKey, key -> {
            HSSFCellStyle created = sheet.getWorkbook().createCellStyle();
            created.cloneStyleFrom(cell.getCellStyle());
            created.setDataFormat(sheet.getWorkbook().createDataFormat().getFormat(format));
            created.setShrinkToFit(true);
            return created;
        });
        cell.setCellStyle(style);
    }

    private HSSFCell cell(HSSFSheet sheet, int rowIndex, int columnIndex) {
        HSSFRow row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        HSSFCell cell = row.getCell(columnIndex);
        return cell == null ? row.createCell(columnIndex) : cell;
    }

    private String safeName(String value) {
        String safe = value(value).replaceAll("[\\\\/:*?\"<>|\\[\\]]", "_").trim();
        return safe.isEmpty() ? "项目" : safe;
    }

    private String first(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return "";
    }

    private String value(String value) {
        return value == null ? "" : value;
    }
}
