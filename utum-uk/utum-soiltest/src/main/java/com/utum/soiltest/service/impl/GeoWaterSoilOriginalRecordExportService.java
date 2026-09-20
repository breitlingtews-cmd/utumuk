package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.mapper.GeoSoilSolubleSaltProcessMapper;
import com.utum.soiltest.mapper.GeoWaterCorrosionProcessMapper;
import com.utum.soiltest.mapper.ZkEntrustSampingMapper;
import com.utum.soiltest.util.WaterCorrosionAlkalinityCalculator;
import com.utum.soiltest.util.WaterSoilDilutionFactorHelper;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Name;
import org.apache.poi.ss.usermodel.SheetVisibility;
import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.util.AreaReference;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeoWaterSoilOriginalRecordExportService {
    private static final String WATER_TEMPLATE = "template/水腐蚀性试验原始记录表.xls";
    private static final String SOIL_TEMPLATE = "template/土的易溶盐试验原始记录表.xls";
    private static final BigDecimal SAMPLE_FACTOR = BigDecimal.valueOf(20);
    private static final int WATER_PRINT_LAST_COLUMN = 12;
    private static final int WATER_PRINT_LAST_ROW = 22;
    private static final int SOIL_PRINT_LAST_COLUMN = 10;
    private static final int SOIL_PRINT_LAST_ROW = 19;

    @Autowired
    private GeoWaterCorrosionProcessMapper waterMapper;

    @Autowired
    private GeoSoilSolubleSaltProcessMapper soilMapper;

    @Autowired
    private ZkEntrustSampingMapper samplingMapper;

    @Autowired
    private GeoReportHeaderConfigServiceImpl headerConfigService;

    public String exportWaterProject(String projectId) {
        List<Map<String, Object>> samples = waterMapper.selectSampleListByProjectId(projectId);
        if (samples == null || samples.isEmpty()) {
            throw new ServiceException("当前项目没有可导出的水腐蚀过程数据");
        }
        try (HSSFWorkbook workbook = openTemplate(WATER_TEMPLATE)) {
            keepOriginalRecordTemplate(workbook);
            Map<String, HSSFCellStyle> styleCache = new HashMap<>();
            int sheetIndex = 0;
            for (Map<String, Object> sample : samples) {
                String sampleId = text(sample.get("sample_id"));
                GeoWaterCorrosionProcess data = waterMapper.selectBySamplingId(sampleId);
                ZkEntrustSamping sampling = loadSampling(sampleId);
                if (data == null || sampling == null) {
                    continue;
                }
                HSSFSheet sheet = cloneTemplateSheet(workbook);
                int outputSheetIndex = sheetIndex + 1;
                workbook.setSheetName(outputSheetIndex, uniqueSheetName(workbook, outputSheetIndex,
                        "S-" + value(sampling.getZkCode()) + "-" + value(sampling.getSampingCode())));
                fillWaterSheet(sheet, sampling, data, styleCache);
                sheetIndex++;
            }
            requireFilledSheet(sheetIndex, "水腐蚀");
            workbook.removeSheetAt(0);
            applyPrintArea(workbook, WATER_PRINT_LAST_COLUMN, WATER_PRINT_LAST_ROW);
            workbook.setActiveSheet(0);
            return saveWorkbook(workbook, "水腐蚀性原始记录_" + safeName(projectId) + "_"
                    + DateUtils.dateTimenow() + ".xls");
        } catch (IOException e) {
            throw new ServiceException("水腐蚀性原始记录导出失败: " + e.getMessage());
        }
    }

    public String exportWaterSample(String projectId, String samplingId) {
        GeoWaterCorrosionProcess data = waterMapper.selectBySamplingId(samplingId);
        ZkEntrustSamping sampling = loadSampling(samplingId);
        if (data == null || sampling == null) {
            throw new ServiceException("当前取样没有可导出的水腐蚀过程数据");
        }
        requireCurrentProject(projectId, data.getProjectId());
        try (HSSFWorkbook workbook = openTemplate(WATER_TEMPLATE)) {
            keepOriginalRecordTemplate(workbook);
            Map<String, HSSFCellStyle> styleCache = new HashMap<>();
            HSSFSheet sheet = cloneTemplateSheet(workbook);
            workbook.setSheetName(1, uniqueSheetName(workbook, 1,
                    "S-" + value(sampling.getZkCode()) + "-" + value(sampling.getSampingCode())));
            fillWaterSheet(sheet, sampling, data, styleCache);
            workbook.removeSheetAt(0);
            applyPrintArea(workbook, WATER_PRINT_LAST_COLUMN, WATER_PRINT_LAST_ROW);
            workbook.setActiveSheet(0);
            return saveWorkbook(workbook, "水腐蚀性原始记录_" + safeName(sampling.getSampingCode()) + "_"
                    + DateUtils.dateTimenow() + ".xls");
        } catch (IOException e) {
            throw new ServiceException("水腐蚀性原始记录导出失败: " + e.getMessage());
        }
    }

    public String exportSoilProject(String projectId) {
        List<Map<String, Object>> samples = soilMapper.selectSampleListByProjectId(projectId);
        if (samples == null || samples.isEmpty()) {
            throw new ServiceException("当前项目没有可导出的土易溶盐过程数据");
        }
        try (HSSFWorkbook workbook = openTemplate(SOIL_TEMPLATE)) {
            keepOriginalRecordTemplate(workbook);
            Map<String, HSSFCellStyle> styleCache = new HashMap<>();
            int sheetIndex = 0;
            for (Map<String, Object> sample : samples) {
                String sampleId = text(sample.get("sample_id"));
                GeoSoilSolubleSaltProcess data = soilMapper.selectBySamplingId(sampleId);
                ZkEntrustSamping sampling = loadSampling(sampleId);
                if (data == null || sampling == null) {
                    continue;
                }
                HSSFSheet sheet = cloneTemplateSheet(workbook);
                int outputSheetIndex = sheetIndex + 1;
                workbook.setSheetName(outputSheetIndex, uniqueSheetName(workbook, outputSheetIndex,
                        "Z-" + value(sampling.getZkCode()) + "-" + value(sampling.getSampingCode())));
                fillSoilSheet(sheet, sampling, data, styleCache);
                sheetIndex++;
            }
            requireFilledSheet(sheetIndex, "土易溶盐");
            workbook.removeSheetAt(0);
            applyPrintArea(workbook, SOIL_PRINT_LAST_COLUMN, SOIL_PRINT_LAST_ROW);
            workbook.setActiveSheet(0);
            return saveWorkbook(workbook, "土的易溶盐原始记录_" + safeName(projectId) + "_"
                    + DateUtils.dateTimenow() + ".xls");
        } catch (IOException e) {
            throw new ServiceException("土的易溶盐原始记录导出失败: " + e.getMessage());
        }
    }

    public String exportSoilSample(String projectId, String samplingId) {
        GeoSoilSolubleSaltProcess data = soilMapper.selectBySamplingId(samplingId);
        ZkEntrustSamping sampling = loadSampling(samplingId);
        if (data == null || sampling == null) {
            throw new ServiceException("当前取样没有可导出的土易溶盐过程数据");
        }
        requireCurrentProject(projectId, data.getProjectId());
        try (HSSFWorkbook workbook = openTemplate(SOIL_TEMPLATE)) {
            keepOriginalRecordTemplate(workbook);
            Map<String, HSSFCellStyle> styleCache = new HashMap<>();
            HSSFSheet sheet = cloneTemplateSheet(workbook);
            workbook.setSheetName(1, uniqueSheetName(workbook, 1,
                    "Z-" + value(sampling.getZkCode()) + "-" + value(sampling.getSampingCode())));
            fillSoilSheet(sheet, sampling, data, styleCache);
            workbook.removeSheetAt(0);
            applyPrintArea(workbook, SOIL_PRINT_LAST_COLUMN, SOIL_PRINT_LAST_ROW);
            workbook.setActiveSheet(0);
            return saveWorkbook(workbook, "土的易溶盐原始记录_" + safeName(sampling.getSampingCode()) + "_"
                    + DateUtils.dateTimenow() + ".xls");
        } catch (IOException e) {
            throw new ServiceException("土易溶盐原始记录导出失败: " + e.getMessage());
        }
    }

    private void fillWaterSheet(HSSFSheet sheet, ZkEntrustSamping sampling, GeoWaterCorrosionProcess data,
                                Map<String, HSSFCellStyle> styleCache) {
        GeoReportHeaderConfig header = headerConfigService.selectEffectiveSampleConfig(
                data.getSampleId(), GeoReportHeaderConfigServiceImpl.WATER_CORROSION_BUSINESS_TYPE);
        fillWaterSheet(sheet, sampling, data, header, styleCache);
    }

    private void fillWaterSheet(HSSFSheet sheet, ZkEntrustSamping sampling, GeoWaterCorrosionProcess data,
                                GeoReportHeaderConfig header, Map<String, HSSFCellStyle> styleCache) {
        clearWaterDynamicValues(sheet);
        WaterCorrosionAlkalinityCalculator.fillCalculatedFields(data);

        setText(sheet, 2, 6, "送样日期:");
        setText(sheet, 2, 2, header.getProjectName());
        setText(sheet, 2, 8, header.getSubmitDate());
        setText(sheet, 3, 2, header.getTestNumber());
        setText(sheet, 3, 8, header.getTestDate());
        setText(sheet, 4, 2, first(header.getSampleNumber(), data.getSampleNo(), sampling.getSampingCode()));
        fillWaterExecutionStandard(sheet, header.getExecutionStandard());
        setText(sheet, 4, 11, "水样来源:");
        appendText(sheet, 4, 11, header.getSampleSource());
        setText(sheet, 5, 2, first(header.getBoreholeCode(), sampling.getZkCode()));
        setText(sheet, 5, 11, "水样深度:");
        appendText(sheet, 5, 11, first(header.getSampleDepth(), sampling.getSampingDepth()));

        setDecimal(sheet, 8, 2, data.getPhValue());
        setText(sheet, 8, 8, "温度℃：" + decimalText(data.getPhTemperature()));

        setDilution(sheet, 9, data.getHco3PhenolDilutionFactor());
        setDilution(sheet, 10, data.getHco3MethylDilutionFactor());
        setDilution(sheet, 11, data.getCo2FreeDilutionFactor());
        setDilution(sheet, 12, data.getClDilutionFactor());
        setDilution(sheet, 13, data.getTotalAlkaliDilutionFactor());
        setDilution(sheet, 14, data.getCaDilutionFactor());
        setDilution(sheet, 15, data.getMgDilutionFactor());
        setDilution(sheet, 16, data.getSo4DilutionFactor());
        setDilution(sheet, 17, data.getCo2CorrDilutionFactor());
        setDilution(sheet, 18, data.getOhDilutionFactor());
        setDilution(sheet, 19, data.getCo3DilutionFactor());
        setDilution(sheet, 21, data.getNh4DilutionFactor());

        fillWaterRow(sheet, 9, data.getHco3PhenolInitA(), data.getHco3PhenolFinalA(),
                data.getHco3PhenolInitB(), data.getHco3PhenolFinalB(),
                data.getHco3PhenolBlankInit(), data.getHco3PhenolBlankFinal(),
                waterMolar(data, "hco3Phenol"), data.getHco3PhenolMolar(), data.getHco3PhenolEquiv(), "61.02");
        fillWaterRow(sheet, 10, data.getHco3MethylInitA(), data.getHco3MethylFinalA(),
                data.getHco3MethylInitB(), data.getHco3MethylFinalB(),
                data.getHco3MethylBlankInit(), data.getHco3MethylBlankFinal(),
                waterMolar(data, "hco3Methyl"), data.getHco3MethylMolar(), data.getHco3MethylEquiv(), "61.02");
        fillWaterRow(sheet, 11, data.getCo2FreeInitA(), data.getCo2FreeFinalA(),
                data.getCo2FreeInitB(), data.getCo2FreeFinalB(),
                data.getCo2FreeBlankInit(), data.getCo2FreeBlankFinal(),
                waterMolar(data, "co2Free"), data.getCo2FreeMolar(), data.getCo2FreeEquiv(), "44");
        fillWaterRow(sheet, 12, data.getClInitA(), data.getClFinalA(), data.getClInitB(), data.getClFinalB(),
                data.getClBlankInit(), data.getClBlankFinal(), waterMolar(data, "cl"),
                data.getClMolar(), data.getClEquiv(), "35.46");
        fillWaterRow(sheet, 13, data.getTotalAlkaliInitA(), data.getTotalAlkaliFinalA(),
                data.getTotalAlkaliInitB(), data.getTotalAlkaliFinalB(),
                data.getTotalAlkaliBlankInit(), data.getTotalAlkaliBlankFinal(),
                waterMolar(data, "totalAlkali"), data.getTotalAlkaliMolar(), data.getTotalAlkaliEquiv(), "50.05");
        fillWaterRow(sheet, 14, data.getCaInitA(), data.getCaFinalA(), data.getCaInitB(), data.getCaFinalB(),
                data.getCaBlankInit(), data.getCaBlankFinal(), waterMolar(data, "ca"),
                data.getCaMolar(), data.getCaEquiv(), "40.08/2");
        fillWaterRow(sheet, 15, null, null, null, null, null, null, waterMolar(data, "mg"),
                data.getMgMolar(), data.getMgEquiv(), "24.31/2");
        fillWaterRow(sheet, 16, data.getSo4InitA(), data.getSo4FinalA(), data.getSo4InitB(), data.getSo4FinalB(),
                data.getSo4BlankInit(), data.getSo4BlankFinal(), waterMolar(data, "so4"),
                data.getSo4Molar(), data.getSo4Equiv(), "96.06/2");
        fillWaterRow(sheet, 17, data.getCo2CorrInitA(), data.getCo2CorrFinalA(),
                data.getCo2CorrInitB(), data.getCo2CorrFinalB(), data.getCo2CorrBlankInit(),
                data.getCo2CorrBlankFinal(), waterMolar(data, "co2Corr"),
                data.getCo2CorrMolar(), data.getCo2CorrEquiv(), "22");
        fillWaterRow(sheet, 18, null, null, null, null, null, null, waterMolar(data, "oh"),
                data.getOhMolar(), data.getOhEquiv(), "17");
        fillWaterRow(sheet, 19, null, null, null, null, null, null, waterMolar(data, "co3"),
                data.getCo3Molar(), data.getCo3Equiv(), "30");
        setDecimal(sheet, 21, 3, data.getNh4Absorbance());
        setDecimal(sheet, 21, 5, waterNh4Content(data));
        // 模板中 NH4+ 空白两列已经合并，只在合并区域左上角写入空白终读数。
        setDecimal(sheet, 21, 6, data.getNh4BlankFinal());
        setDecimal(sheet, 21, 9, waterMolar(data, "nh4"));
        setText(sheet, 21, 10, "18.04");
        setDecimal(sheet, 21, 11, data.getNh4Molar());
        setText(sheet, 21, 12, first(data.getNh4Equiv(), "18.04"));

        appendText(sheet, 22, 1, data.getTesterName());
        appendText(sheet, 22, 8, data.getReviewerName());
        applyWaterExportStyles(sheet, styleCache);
        fitHeaderRows(sheet);
    }

    private void fillWaterExecutionStandard(HSSFSheet sheet, String executionStandard) {
        boolean useTbStandard = GeoReportHeaderConfigServiceImpl.WATER_STANDARD_TB_10104_2003
                .equals(executionStandard);
        setText(sheet, 4, 8, (useTbStandard ? "□" : "☑") + " NB/T 35052-2015");
        setText(sheet, 5, 8, (useTbStandard ? "☑" : "□") + " TB 10104-2003");
    }

    private void applyWaterExportStyles(HSSFSheet sheet, Map<String, HSSFCellStyle> styleCache) {
        for (int row = 2; row <= 5; row++) {
            applyCellStyle(sheet, row, 2, null, HorizontalAlignment.LEFT, styleCache);
        }

        applyCellStyle(sheet, 8, 2, "0.00", null, styleCache);
        for (int row = 9; row <= 19; row++) {
            for (int column = 2; column <= 7; column++) {
                applyCellStyle(sheet, row, column, "0.00", null, styleCache);
            }
        }

        int[] nh4Columns = {3, 5, 6};
        for (int column : nh4Columns) {
            applyCellStyle(sheet, 21, column, "0.000", null, styleCache);
        }
    }

    private void applyCellStyle(HSSFSheet sheet, int rowIndex, int columnIndex, String dataFormat,
                                HorizontalAlignment alignment, Map<String, HSSFCellStyle> styleCache) {
        applyCellStyle(sheet, rowIndex, columnIndex, dataFormat, alignment, null, styleCache);
    }

    private void applyCellStyle(HSSFSheet sheet, int rowIndex, int columnIndex, String dataFormat,
                                HorizontalAlignment alignment, Boolean wrapText,
                                Map<String, HSSFCellStyle> styleCache) {
        HSSFCell targetCell = cell(sheet, rowIndex, columnIndex);
        HSSFCellStyle originalStyle = targetCell.getCellStyle();
        String key = originalStyle.getIndex() + "|" + value(dataFormat) + "|"
                + (alignment == null ? "" : alignment.name()) + "|"
                + (wrapText == null ? "" : wrapText);
        HSSFCellStyle targetStyle = styleCache.get(key);
        if (targetStyle == null) {
            targetStyle = sheet.getWorkbook().createCellStyle();
            targetStyle.cloneStyleFrom(originalStyle);
            if (dataFormat != null) {
                targetStyle.setDataFormat(sheet.getWorkbook().createDataFormat().getFormat(dataFormat));
            }
            if (alignment != null) {
                targetStyle.setAlignment(alignment);
            }
            if (wrapText != null) {
                targetStyle.setWrapText(wrapText);
            }
            styleCache.put(key, targetStyle);
        }
        targetCell.setCellStyle(targetStyle);
    }

    private void fillSoilSheet(HSSFSheet sheet, ZkEntrustSamping sampling, GeoSoilSolubleSaltProcess data,
                               Map<String, HSSFCellStyle> styleCache) {
        GeoReportHeaderConfig header = headerConfigService.selectEffectiveSampleConfig(
                data.getSampleId(), GeoReportHeaderConfigServiceImpl.SOIL_SOLUBLE_SALT_BUSINESS_TYPE);
        fillSoilSheet(sheet, sampling, data, header, styleCache);
    }

    private void fillSoilSheet(HSSFSheet sheet, ZkEntrustSamping sampling, GeoSoilSolubleSaltProcess data,
                               GeoReportHeaderConfig header, Map<String, HSSFCellStyle> styleCache) {
        clearSoilDynamicValues(sheet);

        setText(sheet, 2, 1, header.getProjectName());
        setText(sheet, 2, 6, first(header.getSubmitDate(), formatSamplingDate(sampling)));
        setText(sheet, 3, 6, header.getTestDate());
        setText(sheet, 4, 1, header.getTestNumber());
        setText(sheet, 4, 6, first(header.getSampleNumber(), data.getSampleNo(), sampling.getSampingCode()));
        fillSoilExecutionStandard(sheet, header.getExecutionStandard());
        setText(sheet, 5, 1, first(header.getBoreholeCode(), sampling.getZkCode()));
        setText(sheet, 5, 6, first(header.getSampleDepth(), sampling.getSampingDepth()));
        String waterContent = fixedDecimalText(data.getWaterContent(), 1);
        setText(sheet, 5, 8, "风干试样含水率ω=" + (waterContent.isEmpty() ? "   " : waterContent) + "%");

        setDecimal(sheet, 8, 2, data.getPhValue());
        setText(sheet, 8, 8, "温度℃：" + decimalText(data.getPhTemperature()));

        setDilution(sheet, 9, data.getHco3PhenolDilutionFactor());
        setDilution(sheet, 10, data.getHco3MethylDilutionFactor());
        setDilution(sheet, 12, data.getClDilutionFactor());
        setDilution(sheet, 13, data.getTotalAlkaliDilutionFactor());
        setDilution(sheet, 14, data.getCaDilutionFactor());
        setDilution(sheet, 15, data.getMgDilutionFactor());
        setDilution(sheet, 16, data.getSo4DilutionFactor());

        fillSoilRow(sheet, 9, data.getHco3PhenolInitA(), data.getHco3PhenolFinalA(),
                data.getHco3PhenolInitB(), data.getHco3PhenolFinalB(),
                data.getHco3PhenolBlankInit(), data.getHco3PhenolBlankFinal(),
                data.getHco3PhenolMolar(), data.getHco3PhenolEquiv(), "61.02");
        fillSoilRow(sheet, 10, data.getHco3MethylInitA(), data.getHco3MethylFinalA(),
                data.getHco3MethylInitB(), data.getHco3MethylFinalB(),
                data.getHco3MethylBlankInit(), data.getHco3MethylBlankFinal(),
                data.getHco3MethylMolar(), data.getHco3MethylEquiv(), "61.02");
        fillSoilRow(sheet, 11, null, null, null, null, null, null,
                data.getCo2FreeMolar(), data.getCo2FreeEquiv(), "44");
        fillSoilRow(sheet, 12, data.getClInitA(), data.getClFinalA(), data.getClInitB(), data.getClFinalB(),
                data.getClBlankInit(), data.getClBlankFinal(), data.getClMolar(), data.getClEquiv(), "35.46");
        fillSoilRow(sheet, 13, data.getTotalAlkaliInitA(), data.getTotalAlkaliFinalA(),
                data.getTotalAlkaliInitB(), data.getTotalAlkaliFinalB(),
                data.getTotalAlkaliBlankInit(), data.getTotalAlkaliBlankFinal(),
                data.getTotalAlkaliMolar(), data.getTotalAlkaliEquiv(), "50.05");
        fillSoilRow(sheet, 14, data.getCaInitA(), data.getCaFinalA(), data.getCaInitB(), data.getCaFinalB(),
                data.getCaBlankInit(), data.getCaBlankFinal(), data.getCaMolar(), data.getCaEquiv(), "40.08");
        fillSoilRow(sheet, 15, null, null, null, null, null, null,
                data.getMgMolar(), data.getMgEquiv(), "24.31");
        fillSoilRow(sheet, 16, data.getSo4InitA(), data.getSo4FinalA(), data.getSo4InitB(), data.getSo4FinalB(),
                data.getSo4BlankInit(), data.getSo4BlankFinal(), data.getSo4Molar(), data.getSo4Equiv(), "96.06");

        appendText(sheet, 19, 1, data.getTesterName());
        appendText(sheet, 19, 7, data.getReviewerName());
        applySoilExportStyles(sheet, styleCache);
        fitHeaderRows(sheet);
    }

    private void fillSoilExecutionStandard(HSSFSheet sheet, String executionStandard) {
        boolean useJtg = GeoReportHeaderConfigServiceImpl.SOIL_STANDARD_JTG_3430_2020
                .equals(executionStandard);
        boolean useTb = GeoReportHeaderConfigServiceImpl.SOIL_STANDARD_TB_10102_2010
                .equals(executionStandard);
        setText(sheet, 3, 8,
                (useJtg || useTb ? "□" : "☑") + " GB/T 50123-2019\n"
                        + (useJtg ? "☑" : "□") + " JTG 3430-2020\n"
                        + (useTb ? "☑" : "□") + " TB 10102-2010");
    }

    private void applySoilExportStyles(HSSFSheet sheet, Map<String, HSSFCellStyle> styleCache) {
        applyCellStyle(sheet, 5, 8, null, null, false, styleCache);
        applyCellStyle(sheet, 8, 2, "0.00", null, styleCache);

        int[] inputColumns = {2, 3, 4, 5, 6, 7, 9};
        for (int row = 9; row <= 16; row++) {
            for (int column : inputColumns) {
                applyCellStyle(sheet, row, column, "0.00", null, styleCache);
            }
        }
    }

    // Excel 不会自动撑高合并单元格，按可见列宽调整表头，数据区及打印参数保持不变。
    private void fitHeaderRows(HSSFSheet sheet) {
        List<CellRangeAddress> mergedRegions = sheet.getMergedRegions();
        for (int rowIndex = 2; rowIndex <= 5; rowIndex++) {
            HSSFRow row = sheet.getRow(rowIndex);
            if (row == null) continue;
            for (int column = 0; column < row.getLastCellNum(); column++) {
                HSSFCell target = row.getCell(column);
                if (target == null || target.getCellType() != CellType.STRING
                        || !target.getCellStyle().getWrapText()) continue;
                String text = target.getStringCellValue().trim();
                if (text.isEmpty()) continue;

                CellRangeAddress range = new CellRangeAddress(rowIndex, rowIndex, column, column);
                for (CellRangeAddress merged : mergedRegions) {
                    if (merged.isInRange(rowIndex, column)) {
                        range = merged;
                        break;
                    }
                }
                if (range.getFirstRow() != rowIndex || range.getFirstColumn() != column
                        || range.getLastRow() > 5) continue;

                double width = 0;
                for (int col = range.getFirstColumn(); col <= range.getLastColumn(); col++) {
                    if (!sheet.isColumnHidden(col)) width += sheet.getColumnWidth(col) / 256D;
                }
                width = Math.max(1D, width - 2D);
                int lines = 0;
                for (String line : text.split("\\R", -1)) {
                    double displayWidth = line.codePoints().mapToDouble(c -> c > 0xFF ? 2D : 1D).sum();
                    lines += Math.max(1, (int) Math.ceil(displayWidth / width));
                }
                float fontSize = sheet.getWorkbook().getFontAt(target.getCellStyle().getFontIndexAsInt())
                        .getFontHeightInPoints();
                float requiredHeight = lines * fontSize * 1.35F + 4F;
                float currentHeight = 0;
                for (int r = range.getFirstRow(); r <= range.getLastRow(); r++) {
                    currentHeight += sheet.getRow(r).getHeightInPoints();
                }
                if (requiredHeight > currentHeight) {
                    float extraHeight = (requiredHeight - currentHeight)
                            / (range.getLastRow() - range.getFirstRow() + 1);
                    for (int r = range.getFirstRow(); r <= range.getLastRow(); r++) {
                        HSSFRow headerRow = sheet.getRow(r);
                        float height = headerRow.getHeightInPoints() + extraHeight;
                        headerRow.setHeightInPoints((float) Math.ceil(height * 4D) / 4F);
                    }
                }
            }
        }
    }

    private void clearWaterDynamicValues(HSSFSheet sheet) {
        int[][] cells = {
                {2, 2}, {2, 8}, {3, 2}, {3, 8}, {4, 2}, {4, 8}, {4, 11}, {5, 2}, {5, 8}, {5, 11},
                {8, 2}, {8, 8}, {22, 1}, {22, 8}
        };
        clearCells(sheet, cells);
        for (int row = 9; row <= 19; row++) {
            clearCells(sheet, row, 0, 2, 3, 4, 5, 6, 7, 9, 10, 11, 12);
        }
        clearCells(sheet, 21, 0, 3, 5, 6, 9, 10, 11, 12);
    }

    private void clearSoilDynamicValues(HSSFSheet sheet) {
        clearCells(sheet, new int[][] {
                {2, 1}, {2, 6}, {3, 6}, {3, 8}, {4, 1}, {4, 6}, {5, 1}, {5, 6}, {5, 8},
                {8, 2}, {8, 9}, {19, 1}, {19, 7}
        });
        for (int row = 9; row <= 16; row++) {
            clearCells(sheet, row, 0, 2, 3, 4, 5, 6, 7, 9, 10);
        }
    }

    private void clearCells(HSSFSheet sheet, int[][] cells) {
        for (int[] cell : cells) {
            clearCell(sheet, cell[0], cell[1]);
        }
    }

    private void clearCells(HSSFSheet sheet, int rowIndex, int... columns) {
        for (int column : columns) {
            clearCell(sheet, rowIndex, column);
        }
    }

    private void clearCell(HSSFSheet sheet, int rowIndex, int columnIndex) {
        HSSFCell cell = cell(sheet, rowIndex, columnIndex);
        cell.setBlank();
    }

    private void fillWaterRow(HSSFSheet sheet, int row, BigDecimal initA, BigDecimal finalA,
                              BigDecimal initB, BigDecimal finalB, BigDecimal blankInit,
                              BigDecimal blankFinal, BigDecimal calculatedMolar, BigDecimal molar,
                              String equivalent, String defaultEquivalent) {
        setDecimal(sheet, row, 2, initA);
        setDecimal(sheet, row, 3, finalA);
        setDecimal(sheet, row, 4, initB);
        setDecimal(sheet, row, 5, finalB);
        setDecimal(sheet, row, 6, blankInit);
        setDecimal(sheet, row, 7, blankFinal);
        setDecimal(sheet, row, 9, calculatedMolar);
        setText(sheet, row, 10, first(equivalent, defaultEquivalent));
        setDecimal(sheet, row, 11, molar);
        setText(sheet, row, 12, first(equivalent, defaultEquivalent));
    }

    private void fillSoilRow(HSSFSheet sheet, int row, BigDecimal initA, BigDecimal finalA,
                             BigDecimal initB, BigDecimal finalB, BigDecimal blankInit,
                             BigDecimal blankFinal, BigDecimal molar, String equivalent,
                             String defaultEquivalent) {
        setDecimal(sheet, row, 2, initA);
        setDecimal(sheet, row, 3, finalA);
        setDecimal(sheet, row, 4, initB);
        setDecimal(sheet, row, 5, finalB);
        setDecimal(sheet, row, 6, blankInit);
        setDecimal(sheet, row, 7, blankFinal);
        setDecimal(sheet, row, 9, molar);
        setText(sheet, row, 10, first(equivalent, defaultEquivalent));
    }

    /** 仅使用提交快照生成归档源文件，不读取实时表头，也不使用过程数据手填姓名。 */
    public void writeApprovalSnapshot(ZkEntrustSamping sampling, GeoWaterCorrosionProcess water,
                                      GeoSoilSolubleSaltProcess soil, GeoReportHeaderConfig header,
                                      File target) throws IOException {
        boolean isWater = water != null;
        try (HSSFWorkbook workbook = openTemplate(isWater ? WATER_TEMPLATE : SOIL_TEMPLATE)) {
            keepOriginalRecordTemplate(workbook);
            HSSFSheet sheet = workbook.getSheetAt(0);
            if (isWater) fillWaterSheet(sheet, sampling, water, header, new HashMap<>());
            else fillSoilSheet(sheet, sampling, soil, header, new HashMap<>());
            int signRow = isWater ? 22 : 19;
            setText(sheet, signRow, 1, "试验者：");
            setText(sheet, signRow, isWater ? 8 : 7, "校核者：");
            applyPrintArea(workbook, isWater ? WATER_PRINT_LAST_COLUMN : SOIL_PRINT_LAST_COLUMN,
                    isWater ? WATER_PRINT_LAST_ROW : SOIL_PRINT_LAST_ROW);
            workbook.getCreationHelper().createFormulaEvaluator().evaluateAll();
            try (FileOutputStream output = new FileOutputStream(target)) { workbook.write(output); }
        }
    }

    private BigDecimal waterMolar(GeoWaterCorrosionProcess data, String key) {
        BigDecimal stored = storedWaterMolar(data, key);
        if (stored != null) {
            return stored;
        }
        return multiply(waterBaseMolar(data, key), waterDilution(data, key));
    }

    private BigDecimal waterBaseMolar(GeoWaterCorrosionProcess data, String key) {
        if ("mg".equals(key)) {
            return subtract(waterBaseMolar(data, "totalAlkali"), waterBaseMolar(data, "ca"));
        }
        if ("nh4".equals(key)) {
            return divide(data.getNh4Content(), BigDecimal.valueOf(18.04));
        }
        BigDecimal v = waterAverageVolume(data, key);
        BigDecimal concentration = waterConcentration(data, key);
        return v == null || concentration == null ? null : scale(SAMPLE_FACTOR.multiply(v).multiply(concentration));
    }

    private BigDecimal waterNh4Content(GeoWaterCorrosionProcess data) {
        if (data.getNh4EquivCalculate() != null) {
            return data.getNh4EquivCalculate();
        }
        return multiply(data.getNh4Content(), waterDilution(data, "nh4"));
    }

    private BigDecimal waterDilution(GeoWaterCorrosionProcess data, String key) {
        switch (key) {
            case "hco3Phenol": return WaterSoilDilutionFactorHelper.value(data.getHco3PhenolDilutionFactor());
            case "hco3Methyl": return WaterSoilDilutionFactorHelper.value(data.getHco3MethylDilutionFactor());
            case "co2Free": return WaterSoilDilutionFactorHelper.value(data.getCo2FreeDilutionFactor());
            case "cl": return WaterSoilDilutionFactorHelper.value(data.getClDilutionFactor());
            case "totalAlkali": return WaterSoilDilutionFactorHelper.value(data.getTotalAlkaliDilutionFactor());
            case "ca": return WaterSoilDilutionFactorHelper.value(data.getCaDilutionFactor());
            case "mg": return WaterSoilDilutionFactorHelper.value(data.getMgDilutionFactor());
            case "so4": return WaterSoilDilutionFactorHelper.value(data.getSo4DilutionFactor());
            case "co2Corr": return WaterSoilDilutionFactorHelper.value(data.getCo2CorrDilutionFactor());
            case "nh4": return WaterSoilDilutionFactorHelper.value(data.getNh4DilutionFactor());
            case "oh": return WaterSoilDilutionFactorHelper.value(data.getOhDilutionFactor());
            case "co3": return WaterSoilDilutionFactorHelper.value(data.getCo3DilutionFactor());
            default: return BigDecimal.ONE;
        }
    }

    private BigDecimal storedWaterMolar(GeoWaterCorrosionProcess data, String key) {
        switch (key) {
            case "hco3Phenol": return data.getHco3PhenolMolarCalculate();
            case "hco3Methyl": return data.getHco3MethylMolarCalculate();
            case "co2Free": return data.getCo2FreeMolarCalculate();
            case "cl": return data.getClMolarCalculate();
            case "totalAlkali": return data.getTotalAlkaliMolarCalculate();
            case "ca": return data.getCaMolarCalculate();
            case "mg": return data.getMgMolarCalculate();
            case "so4": return data.getSo4MolarCalculate();
            case "co2Corr": return data.getCo2CorrMolarCalculate();
            case "oh": return data.getOhMolarCalculate();
            case "co3": return data.getCo3MolarCalculate();
            case "nh4": return data.getNh4MolarCalculate();
            default: return null;
        }
    }

    private BigDecimal waterConcentration(GeoWaterCorrosionProcess data, String key) {
        switch (key) {
            case "hco3Phenol": return data.getHco3PhenolMolar();
            case "hco3Methyl": return data.getHco3MethylMolar();
            case "co2Free": return data.getCo2FreeMolar();
            case "cl": return data.getClMolar();
            case "totalAlkali": return data.getTotalAlkaliMolar();
            case "ca": return data.getCaMolar();
            case "so4": return data.getSo4Molar();
            case "co2Corr": return data.getCo2CorrMolar();
            case "oh": return data.getOhMolar();
            case "co3": return data.getCo3Molar();
            default: return null;
        }
    }

    private BigDecimal waterAverageVolume(GeoWaterCorrosionProcess data, String key) {
        switch (key) {
            case "hco3Phenol": return data.getHco3PhenolDiffVAvg();
            case "hco3Methyl": return data.getHco3MethylDiffVAvg();
            case "oh": return data.getOhDiffVAvg();
            case "co3": return data.getCo3DiffVAvg();
            case "co2Corr": return data.getCo2CorrDiffVAvg();
            case "co2Free": return average(data.getCo2FreeInitA(), data.getCo2FreeFinalA(), data.getCo2FreeInitB(), data.getCo2FreeFinalB());
            case "totalAlkali": return average(data.getTotalAlkaliInitA(), data.getTotalAlkaliFinalA(), data.getTotalAlkaliInitB(), data.getTotalAlkaliFinalB());
            case "ca": return average(data.getCaInitA(), data.getCaFinalA(), data.getCaInitB(), data.getCaFinalB());
            case "cl": return subtract(average(data.getClInitA(), data.getClFinalA(), data.getClInitB(), data.getClFinalB()),
                    difference(data.getClBlankInit(), data.getClBlankFinal()));
            case "so4": {
                BigDecimal total = waterAverageVolume(data, "totalAlkali");
                BigDecimal blank = difference(data.getSo4BlankInit(), data.getSo4BlankFinal());
                BigDecimal raw = average(data.getSo4InitA(), data.getSo4FinalA(), data.getSo4InitB(), data.getSo4FinalB());
                return total == null || blank == null || raw == null ? null : total.add(blank).subtract(raw);
            }
            default: return null;
        }
    }

    private HSSFWorkbook openTemplate(String path) throws IOException {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream inputStream = resource.getInputStream()) {
            return new HSSFWorkbook(inputStream);
        }
    }

    private void keepOriginalRecordTemplate(HSSFWorkbook workbook) {
        if (workbook.getNumberOfSheets() == 0) {
            throw new ServiceException("原始记录模板缺少“原始记录表”工作表");
        }
        int templateIndex = findVisibleTemplateSheet(workbook);
        CellRangeAddress printArea = readPrintArea(workbook, templateIndex);
        for (int i = workbook.getNumberOfSheets() - 1; i >= 0; i--) {
            if (i != templateIndex) {
                workbook.removeSheetAt(i);
            }
        }
        clearPrintAreaNames(workbook);
        if (printArea != null) {
            workbook.setPrintArea(0, printArea.getFirstColumn(), printArea.getLastColumn(),
                    printArea.getFirstRow(), printArea.getLastRow());
        }
        workbook.setActiveSheet(0);
        workbook.setSelectedTab(0);
    }

    private int findVisibleTemplateSheet(HSSFWorkbook workbook) {
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            if (workbook.getSheetVisibility(i) == SheetVisibility.VISIBLE) {
                return i;
            }
        }
        return workbook.getActiveSheetIndex();
    }

    private HSSFSheet cloneTemplateSheet(HSSFWorkbook workbook) {
        CellRangeAddress printArea = readPrintArea(workbook, 0);
        HSSFSheet clone = workbook.cloneSheet(0);
        int cloneIndex = workbook.getSheetIndex(clone);
        if (printArea != null) {
            workbook.setPrintArea(cloneIndex, printArea.getFirstColumn(), printArea.getLastColumn(),
                    printArea.getFirstRow(), printArea.getLastRow());
        }
        return clone;
    }

    private CellRangeAddress readPrintArea(HSSFWorkbook workbook, int sheetIndex) {
        if (sheetIndex < 0 || sheetIndex >= workbook.getNumberOfSheets()) return null;
        String area = workbook.getPrintArea(sheetIndex);
        if (area == null || area.trim().isEmpty()) return null;
        try {
            AreaReference reference = new AreaReference(area, SpreadsheetVersion.EXCEL97);
            CellReference first = reference.getFirstCell();
            CellReference last = reference.getLastCell();
            return new CellRangeAddress(first.getRow(), last.getRow(), first.getCol(), last.getCol());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void clearPrintAreaNames(HSSFWorkbook workbook) {
        for (int i = workbook.getNumberOfNames() - 1; i >= 0; i--) {
            Name name = workbook.getNameAt(i);
            if ("Print_Area".equalsIgnoreCase(name.getNameName())) {
                workbook.removeName(i);
            }
        }
    }

    private ZkEntrustSamping loadSampling(String sampleId) {
        ZkEntrustSamping sampling = samplingMapper.selectZkEntrustSampingById(sampleId);
        if (sampling == null) sampling = samplingMapper.selectSamplingById(sampleId);
        if (sampling == null) sampling = samplingMapper.selectTemporarySamplingById(sampleId);
        return sampling;
    }

    private void requireFilledSheet(int count, String label) {
        if (count == 0) {
            throw new ServiceException("没有找到可导出的" + label + "取样数据");
        }
    }

    private void requireCurrentProject(String projectId, String dataProjectId) {
        if (projectId == null || projectId.trim().isEmpty() || !projectId.equals(dataProjectId)) {
            throw new ServiceException("当前取样不属于所选项目");
        }
    }

    private void applyPrintArea(HSSFWorkbook workbook, int lastColumn, int lastRow) {
        for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
            HSSFSheet sheet = workbook.getSheetAt(sheetIndex);
            if (readPrintArea(workbook, sheetIndex) == null) {
                workbook.setPrintArea(sheetIndex, 0, lastColumn, 0, lastRow);
            }
        }
    }

    private boolean updatePrintName(HSSFSheet sheet, CellRangeAddress printArea) {
        HSSFWorkbook workbook = sheet.getWorkbook();
        int sheetIndex = workbook.getSheetIndex(sheet);
        boolean updated = false;
        // 部分旧版XLS模板已包含POI无法由setPrintArea覆盖的内置打印名称。
        for (int index = 0; index < workbook.getNumberOfNames(); index++) {
            Name name = workbook.getNameAt(index);
            if ("Print_Area".equalsIgnoreCase(name.getNameName())
                    && (name.getSheetIndex() < 0 || name.getSheetIndex() == sheetIndex)) {
                if (name.getSheetIndex() < 0) {
                    name.setSheetIndex(sheetIndex);
                }
                name.setRefersToFormula(printArea.formatAsString(sheet.getSheetName(), true));
                updated = true;
            }
        }
        return updated;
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

    private void setText(HSSFSheet sheet, int rowIndex, int columnIndex, String value) {
        HSSFCell cell = cell(sheet, rowIndex, columnIndex);
        cell.setCellType(CellType.STRING);
        cell.setCellValue(value(value));
    }

    private void appendText(HSSFSheet sheet, int rowIndex, int columnIndex, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        HSSFCell cell = cell(sheet, rowIndex, columnIndex);
        String current = cell.getCellType() == CellType.STRING ? cell.getStringCellValue() : "";
        cell.setCellType(CellType.STRING);
        String prefix = current.replaceFirst("\\s+$", "");
        int colon = Math.max(prefix.indexOf(':'), prefix.indexOf('：'));
        if (colon >= 0) {
            prefix = prefix.substring(0, colon + 1);
        }
        cell.setCellValue(prefix + value.trim());
    }

    private void setDecimal(HSSFSheet sheet, int rowIndex, int columnIndex, BigDecimal value) {
        HSSFCell cell = cell(sheet, rowIndex, columnIndex);
        if (value == null) {
            cell.setBlank();
        } else {
            cell.setCellValue(value.doubleValue());
        }
    }

    private void setDilution(HSSFSheet sheet, int rowIndex, BigDecimal factor) {
        BigDecimal value = WaterSoilDilutionFactorHelper.value(factor);
        setText(sheet, rowIndex, 0,
                value.compareTo(BigDecimal.ONE) == 0 ? "" : "×" + decimalText(value));
    }

    private HSSFCell cell(HSSFSheet sheet, int rowIndex, int columnIndex) {
        HSSFRow row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        HSSFCell cell = row.getCell(columnIndex);
        return cell == null ? row.createCell(columnIndex) : cell;
    }

    private BigDecimal average(BigDecimal initA, BigDecimal finalA, BigDecimal initB, BigDecimal finalB) {
        if (initA == null || finalA == null || initB == null || finalB == null) {
            return null;
        }
        return finalA.subtract(initA).add(finalB.subtract(initB))
                .divide(BigDecimal.valueOf(2), 8, RoundingMode.HALF_UP);
    }

    private BigDecimal difference(BigDecimal initial, BigDecimal terminal) {
        return initial == null || terminal == null ? null : terminal.subtract(initial);
    }

    private BigDecimal subtract(BigDecimal left, BigDecimal right) {
        return left == null || right == null ? null : left.subtract(right);
    }

    private BigDecimal multiply(BigDecimal left, BigDecimal right) {
        return left == null || right == null ? null : left.multiply(right);
    }

    private BigDecimal divide(BigDecimal value, BigDecimal divisor) {
        return value == null ? null : value.divide(divisor, 8, RoundingMode.HALF_UP);
    }

    private BigDecimal scale(BigDecimal value) {
        return value == null ? null : value.setScale(6, RoundingMode.HALF_UP);
    }

    private String decimalText(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private String fixedDecimalText(BigDecimal value, int scale) {
        return value == null ? "" : value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    private String formatSamplingDate(ZkEntrustSamping sampling) {
        return sampling.getSamplingTime() == null ? "" : sampling.getSamplingTime().toLocalDate().toString();
    }

    private String uniqueSheetName(HSSFWorkbook workbook, int index, String candidate) {
        String base = safeSheetName(candidate);
        String name = base;
        int suffix = 2;
        while (workbook.getSheetIndex(name) >= 0 && workbook.getSheetIndex(name) != index) {
            String tail = "-" + suffix++;
            name = base.substring(0, Math.min(base.length(), 31 - tail.length())) + tail;
        }
        return name;
    }

    private String safeSheetName(String value) {
        String safe = safeName(value);
        return safe.length() > 31 ? safe.substring(0, 31) : safe;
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

    private String text(Object value) {
        return value == null ? null : value.toString();
    }

    private String value(String value) {
        return value == null ? "" : value;
    }
}
