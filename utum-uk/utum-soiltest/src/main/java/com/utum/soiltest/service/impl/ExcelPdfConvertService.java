package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.soiltest.config.PdfStampProperties;
import com.utum.soiltest.util.PdfSignHelper;
import com.utum.soiltest.util.SoilResultPrintLayout;
import com.utum.soiltest.util.SoilResultPdfPrintFilter;
import org.apache.commons.io.FilenameUtils;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.Footer;
import org.apache.poi.ss.usermodel.Name;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.util.AreaReference;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.ss.util.CellRangeAddress;
import org.jodconverter.core.DocumentConverter;
import org.jodconverter.core.office.OfficeException;
import org.jodconverter.core.office.OfficeManager;
import org.jodconverter.core.office.OfficeUtils;
import org.jodconverter.local.LocalConverter;
import org.jodconverter.local.filter.RefreshFilter;
import org.jodconverter.local.office.ExistingProcessAction;
import org.jodconverter.local.office.ExternalOfficeManager;
import org.jodconverter.local.office.LocalOfficeManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Set;

/**
 * 使用本机 LibreOffice 将 Excel 转换为 PDF。
 * 转换过程会读取 Excel 文件内已有的打印区域、纸张、方向、页边距和缩放等配置。
 */
@Service
public class ExcelPdfConvertService {

    private static final Logger log = LoggerFactory.getLogger(ExcelPdfConvertService.class);
    private static final String SOIL_RESULT_BUSINESS_TYPE = "1";
    private static final String ROCK_UNIAXIAL_BUSINESS_TYPE = "2";
    private static final String ROCK_POINT_LOAD_BUSINESS_TYPE = "3";
    private static final String WATER_CORROSION_BUSINESS_TYPE = "4";
    private static final String SOIL_SOLUBLE_SALT_BUSINESS_TYPE = "5";
    private static final String SOIL_RESULT_LAYOUT_V1 = "geo-result-v1";
    private static final String SOIL_RESULT_LAYOUT_V2 = "geo-result-v2";
    private static final String ROCK_UNIAXIAL_SATURATED_LAYOUT = "rock-uniaxial-saturated";
    private static final String ROCK_UNIAXIAL_NATURAL_DRIED_SATURATED_LAYOUT = "rock-uniaxial-natural-dried-saturated";
    private static final String ROCK_UNIAXIAL_SUBWAY_LAYOUT = "rock-uniaxial-subway";
    private static final String ROCK_POINT_LOAD_LAYOUT = "rock-point-load";
    private static final String WATER_CORROSION_LAYOUT = "water-corrosion";
    private static final String SOIL_SOLUBLE_SALT_LAYOUT = "soil-soluble-salt";
    private static final String MANUAL_PDF_STAMP_DIR = "soiltest/result/pdf/manual";
    private static final int WATER_CORROSION_PRINT_LAST_COL = 10;
    private static final int SOIL_SOLUBLE_SALT_PRINT_LAST_COL = 4;
    private static final int SOIL_RESULT_FIRST_PAGE_DATA_ROW = 14;
    private static final int SOIL_RESULT_TEMPLATE_V2_MIN_LAST_CELL_NUM = 39;
    private static final String DOCKER_OFFICE_HOME = "/opt/libreoffice";
    private static final String DOCKER_TEMPLATE_PROFILE_DIR = "/opt/libreoffice-profile";
    private static final Set<PosixFilePermission> PDF_OUTPUT_DIR_PERMISSIONS =
            PosixFilePermissions.fromString("rwxr-xr-x");
    private static final Set<PosixFilePermission> PDF_OUTPUT_FILE_PERMISSIONS =
            PosixFilePermissions.fromString("rw-r--r--");

    @Value("${office.pdf.office-home:}")
    private String officeHome;

    @Value("${office.pdf.manager-type:local}")
    private String managerType;

    @Value("${office.pdf.host-name:127.0.0.1}")
    private String hostName;

    @Value("${office.pdf.template-profile-dir:}")
    private String templateProfileDir;

    @Value("${office.pdf.port-number:2002}")
    private int portNumber;

    @Value("${office.pdf.task-execution-timeout:180000}")
    private long taskExecutionTimeout;

    @Value("${office.pdf.task-queue-timeout:60000}")
    private long taskQueueTimeout;

    @Value("${office.pdf.connect-timeout:120000}")
    private long connectTimeout;

    @Value("${office.pdf.single-sheet-enabled:true}")
    private boolean singleSheetEnabled;

    @Value("${office.pdf.footer-compat-enabled:true}")
    private boolean footerCompatEnabled;

    @Value("${office.pdf.footer-margin:0.30}")
    private double footerMargin;

    @Value("${office.pdf.footer-min-gap:0.25}")
    private double footerMinGap;

    @Value("${office.pdf.footer-font-name:宋体}")
    private String footerFontName;

    @Value("${office.pdf.footer-font-size:8}")
    private int footerFontSize;

    @Value("${office.pdf.poi-min-inflate-ratio:0.001}")
    private double poiMinInflateRatio;

    @Autowired
    private PdfStampProperties pdfStampProperties;

    private OfficeManager officeManager;

    private enum PdfExportMode {
        REPORT, PREVIEW, ORIGINAL_RECORD
    }

    /**
     * 将 /profile 下的 Excel 成果文件转换为 /profile/soiltest/result/pdf 下的 PDF。
     */
    public synchronized String convertProfileExcelToPdf(String excelProfilePath) {
        return convertProfileExcelToPdfInternal(excelProfilePath, null, PdfExportMode.REPORT);
    }

    /**
     * 将 /profile 下的 Excel 成果文件转换为 /profile/soiltest/result/pdf 下的 PDF，并按业务类型决定是否签章。
     */
    public synchronized String convertProfileExcelToPdf(String excelProfilePath, String businessType) {
        return convertProfileExcelToPdfInternal(excelProfilePath, businessType, PdfExportMode.REPORT);
    }

    /**
     * 将成果Excel转换为内置预览PDF，保留对应业务的打印布局，但不叠加审批签章。
     */
    public synchronized String convertProfileExcelToPreviewPdf(String excelProfilePath, String businessType) {
        return convertProfileExcelToPdfInternal(excelProfilePath, businessType, PdfExportMode.PREVIEW);
    }

    /** 原始记录沿用已生成Excel的打印布局，不套用成果报告的版式调整和审批签章。 */
    public synchronized String convertProfileOriginalExcelToPdf(String excelProfilePath) {
        return convertProfileExcelToPdfInternal(excelProfilePath, null, PdfExportMode.ORIGINAL_RECORD);
    }

    /** 校核档案保存在非公开目录，不经 /profile 暴露，也不执行成果文件清理和签章。 */
    public synchronized void convertOriginalArchive(File inputFile, File outputFile, boolean requireRepeatingRows) {
        validateExcelFile(inputFile, inputFile.getName());
        File source = null;
        try {
            ensureOfficeManagerStarted();
            source = prepareOriginalRecordPdfSource(inputFile, requireRepeatingRows);
            LocalConverter.make(officeManager).convert(source).to(outputFile).execute();
            if (!outputFile.isFile() || outputFile.length() == 0) {
                throw new RuntimeException("LibreOffice未生成有效PDF文件");
            }
        } catch (OfficeException e) {
            deleteOutputFile(outputFile);
            throw new RuntimeException("原始记录PDF转换失败，请检查LibreOffice及中文字体配置", e);
        } finally {
            if (source != null) deleteTempSource(source, inputFile);
        }
    }

    private String convertProfileExcelToPdfInternal(String excelProfilePath, String businessType,
            PdfExportMode mode) {
        File inputFile = resolveProfileFile(excelProfilePath);
        validateExcelFile(inputFile, excelProfilePath);
        String stampLayoutKey = mode == PdfExportMode.REPORT
                ? resolveStampLayoutKey(inputFile, businessType) : null;

        File outputDir = new File(UtumConfig.getProfile(), mode == PdfExportMode.ORIGINAL_RECORD
                ? "soiltest/original-record/pdf" : "soiltest/result/pdf");
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new RuntimeException("PDF输出目录创建失败");
        }
        applyPdfOutputDirPermissions(outputDir);

        String baseName = FilenameUtils.getBaseName(inputFile.getName());
        if (mode == PdfExportMode.PREVIEW) {
            baseName += "_preview";
        }
        deleteOldOutputFiles(outputDir, baseName);
        File outputFile = new File(outputDir, buildOutputPdfName(baseName));

        try {
            ensureOfficeManagerStarted();
            DocumentConverter converter = mode != PdfExportMode.ORIGINAL_RECORD
                    && SOIL_RESULT_BUSINESS_TYPE.equals(String.valueOf(businessType).trim())
                    ? LocalConverter.builder().officeManager(officeManager)
                            .filterChain(RefreshFilter.REFRESH, new SoilResultPdfPrintFilter()).build()
                    : LocalConverter.make(officeManager);
            File convertFile = mode == PdfExportMode.ORIGINAL_RECORD
                    ? prepareOriginalRecordPdfSource(inputFile)
                    : prepareLibreOfficePdfSource(inputFile, businessType);
            try {
                deleteOutputFile(outputFile);
                converter.convert(convertFile).to(outputFile).execute();
            } finally {
                deleteTempSource(convertFile, inputFile);
            }
            if (!outputFile.exists() || outputFile.length() == 0) {
                throw new RuntimeException("LibreOffice未生成有效PDF文件");
            }
            applyStampIfNeeded(outputFile, stampLayoutKey);
            applyPdfOutputFilePermissions(outputFile);
            log.info("Excel导出PDF成功: {} -> {}", inputFile.getAbsolutePath(), outputFile.getAbsolutePath());
            return toProfilePath(outputFile);
        } catch (OfficeException e) {
            deleteOutputFile(outputFile);
            log.error("Excel导出PDF失败: {}", inputFile.getAbsolutePath(), e);
            throw new RuntimeException("LibreOffice转换失败，请确认服务器已安装LibreOffice并配置中文字体");
        } catch (RuntimeException e) {
            deleteOutputFile(outputFile);
            throw e;
        }
    }

    /**
     * 将手动上传的 /profile PDF 复制到成果PDF目录，并按业务类型叠加机构签章。
     */
    public synchronized String stampProfilePdf(String pdfProfilePath, String businessType) {
        File inputFile = resolveProfileFile(pdfProfilePath);
        validatePdfFile(inputFile, pdfProfilePath);
        if (isManualStampedPdf(inputFile)) {
            return toProfilePath(inputFile);
        }

        String stampLayoutKey = resolveManualPdfStampLayoutKey(inputFile, businessType);
        if (stampLayoutKey == null) {
            return pdfProfilePath;
        }

        File outputDir = new File(UtumConfig.getProfile(), MANUAL_PDF_STAMP_DIR);
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new RuntimeException("手动PDF签章输出目录创建失败");
        }
        applyPdfOutputDirPermissions(outputDir);

        String outputBaseName = FilenameUtils.getBaseName(inputFile.getName()) + "_stamped";
        deleteOldOutputFiles(outputDir, outputBaseName);
        File outputFile = new File(outputDir, buildOutputPdfName(outputBaseName));

        try {
            Files.copy(inputFile.toPath(), outputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            applyStampIfNeeded(outputFile, stampLayoutKey);
            applyPdfOutputFilePermissions(outputFile);
            log.info("手动上传PDF签章成功: {} -> {}", inputFile.getAbsolutePath(), outputFile.getAbsolutePath());
            return toProfilePath(outputFile);
        } catch (IOException e) {
            log.error("手动上传PDF签章失败: {}", inputFile.getAbsolutePath(), e);
            throw new RuntimeException("手动上传PDF签章失败: " + e.getMessage(), e);
        }
    }

    private String resolveStampLayoutKey(File inputFile, String businessType) {
        if (pdfStampProperties == null || !pdfStampProperties.isEnabled()) {
            return null;
        }
        String bt = String.valueOf(businessType).trim();
        if (ROCK_UNIAXIAL_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(resolveRockUniaxialLayoutKey(inputFile), inputFile);
        }
        if (ROCK_POINT_LOAD_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(ROCK_POINT_LOAD_LAYOUT, inputFile);
        }
        if (WATER_CORROSION_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(WATER_CORROSION_LAYOUT, inputFile);
        }
        if (SOIL_SOLUBLE_SALT_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(SOIL_SOLUBLE_SALT_LAYOUT, inputFile);
        }
        if (!SOIL_RESULT_BUSINESS_TYPE.equals(bt)) {
            return null;
        }

        boolean templateV2 = isSoilResultTemplateV2(inputFile);
        String layoutKey = templateV2 ? SOIL_RESULT_LAYOUT_V2 : SOIL_RESULT_LAYOUT_V1;
        return resolveConfiguredLayoutKey(layoutKey, inputFile);
    }

    private String resolveManualPdfStampLayoutKey(File inputFile, String businessType) {
        if (pdfStampProperties == null || !pdfStampProperties.isEnabled()) {
            return null;
        }
        String bt = String.valueOf(businessType).trim();
        if (ROCK_UNIAXIAL_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(resolveManualRockUniaxialLayoutKey(inputFile), inputFile);
        }
        if (ROCK_POINT_LOAD_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(ROCK_POINT_LOAD_LAYOUT, inputFile);
        }
        if (WATER_CORROSION_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(WATER_CORROSION_LAYOUT, inputFile);
        }
        if (SOIL_SOLUBLE_SALT_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(SOIL_SOLUBLE_SALT_LAYOUT, inputFile);
        }
        if (SOIL_RESULT_BUSINESS_TYPE.equals(bt)) {
            return resolveConfiguredLayoutKey(resolveManualSoilResultLayoutKey(inputFile), inputFile);
        }
        return null;
    }

    private String resolveManualSoilResultLayoutKey(File inputFile) {
        String fileName = FilenameUtils.getBaseName(inputFile.getName());
        if (fileName != null) {
            String normalized = fileName.toLowerCase(Locale.ROOT);
            if (normalized.contains("模板2") || normalized.contains("模版2")
                    || normalized.contains("模板-2") || normalized.contains("模版-2")
                    || normalized.contains("v2")) {
                return SOIL_RESULT_LAYOUT_V2;
            }
        }
        return SOIL_RESULT_LAYOUT_V1;
    }

    private String resolveManualRockUniaxialLayoutKey(File inputFile) {
        String fileName = FilenameUtils.getBaseName(inputFile.getName());
        if (fileName != null) {
            if (fileName.contains("地铁")) {
                return ROCK_UNIAXIAL_SUBWAY_LAYOUT;
            }
            if (fileName.contains("天然风干饱和")) {
                return ROCK_UNIAXIAL_NATURAL_DRIED_SATURATED_LAYOUT;
            }
        }
        return ROCK_UNIAXIAL_SATURATED_LAYOUT;
    }

    private String resolveConfiguredLayoutKey(String layoutKey, File inputFile) {
        if (pdfStampProperties.getLayout(layoutKey) == null) {
            log.warn("未配置PDF签章布局{}，跳过签章: {}", layoutKey, inputFile.getAbsolutePath());
            return null;
        }
        return layoutKey;
    }

    private String resolveRockUniaxialLayoutKey(File inputFile) {
        String fileName = FilenameUtils.getBaseName(inputFile.getName());
        if (fileName.contains("地铁")) {
            return ROCK_UNIAXIAL_SUBWAY_LAYOUT;
        }
        if (fileName.contains("天然风干饱和")) {
            return ROCK_UNIAXIAL_NATURAL_DRIED_SATURATED_LAYOUT;
        }
        if (fileName.contains("饱和")) {
            return ROCK_UNIAXIAL_SATURATED_LAYOUT;
        }

        ZipSecureFile.setMinInflateRatio(poiMinInflateRatio);
        try (FileInputStream inputStream = new FileInputStream(inputFile);
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            if (workbook.getNumberOfSheets() == 0) {
                return ROCK_UNIAXIAL_SATURATED_LAYOUT;
            }
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(7);
            if (headerRow != null) {
                int lastCellNum = headerRow.getLastCellNum();
                if (lastCellNum > 20) {
                    return ROCK_UNIAXIAL_SUBWAY_LAYOUT;
                }
                if (lastCellNum > 15) {
                    return ROCK_UNIAXIAL_NATURAL_DRIED_SATURATED_LAYOUT;
                }
            }
        } catch (Exception e) {
            log.warn("识别岩石单轴抗压模板类型失败，默认使用饱和模板签章布局: {}", inputFile.getAbsolutePath(), e);
        }
        return ROCK_UNIAXIAL_SATURATED_LAYOUT;
    }

    private boolean isSoilResultTemplateV2(File inputFile) {
        ZipSecureFile.setMinInflateRatio(poiMinInflateRatio);
        try (FileInputStream inputStream = new FileInputStream(inputFile);
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            if (workbook.getNumberOfSheets() == 0) {
                return false;
            }
            Sheet sheet = workbook.getSheetAt(0);
            Row dataRow = sheet.getRow(SOIL_RESULT_FIRST_PAGE_DATA_ROW);
            return dataRow != null && dataRow.getLastCellNum() >= SOIL_RESULT_TEMPLATE_V2_MIN_LAST_CELL_NUM;
        } catch (Exception e) {
            log.warn("识别土工成果表模板版本失败，默认使用模板1签章布局: {}", inputFile.getAbsolutePath(), e);
            return false;
        }
    }

    private void applyStampIfNeeded(File outputFile, String stampLayoutKey) {
        if (stampLayoutKey == null) {
            return;
        }
        PdfStampProperties.StampLayout layout = pdfStampProperties.getLayout(stampLayoutKey);
        if (layout == null) {
            return;
        }
        boolean signed = PdfSignHelper.signPdfFile(outputFile, layout,
                pdfStampProperties.getPageMode(),
                pdfStampProperties.getOpacity(),
                pdfStampProperties.getRotateMinDegree(),
                pdfStampProperties.getRotateMaxDegree(),
                pdfStampProperties.isMaEnabled(),
                pdfStampProperties.isInspectionEnabled());
        if (!signed) {
            log.warn("PDF导出后签章失败，返回未签章PDF: {}", outputFile.getAbsolutePath());
        }
    }

    private void applyPdfOutputDirPermissions(File outputDir) {
        applyPosixPermissionsIfSupported(outputDir, PDF_OUTPUT_DIR_PERMISSIONS, "PDF输出目录");
    }

    private void applyPdfOutputFilePermissions(File outputFile) {
        applyPosixPermissionsIfSupported(outputFile, PDF_OUTPUT_FILE_PERMISSIONS, "PDF输出文件");
    }

    private void applyPosixPermissionsIfSupported(File file, Set<PosixFilePermission> permissions, String targetName) {
        if (file == null || !file.exists()) {
            return;
        }
        if (!FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
            return;
        }
        try {
            Files.setPosixFilePermissions(file.toPath(), permissions);
        } catch (IOException | SecurityException e) {
            log.warn("{}权限设置失败: {}", targetName, file.getAbsolutePath(), e);
        }
    }

    private String buildOutputPdfName(String baseName) {
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        return baseName + "_" + timestamp + ".pdf";
    }

    private void deleteOldOutputFiles(File outputDir, String baseName) {
        if (outputDir == null || !outputDir.exists() || baseName == null || baseName.trim().isEmpty()) {
            return;
        }
        File[] oldFiles = outputDir.listFiles((dir, name) ->
                name.equals(baseName + ".pdf") || (name.startsWith(baseName + "_") && name.endsWith(".pdf")));
        if (oldFiles == null) {
            return;
        }
        for (File oldFile : oldFiles) {
            deleteOutputFile(oldFile);
        }
    }

    private void deleteOutputFile(File outputFile) {
        if (outputFile == null || !outputFile.exists()) {
            return;
        }
        try {
            Files.delete(outputFile.toPath());
        } catch (IOException e) {
            throw new RuntimeException("删除旧PDF文件失败: " + outputFile.getAbsolutePath(), e);
        }
    }

    private File prepareOriginalRecordPdfSource(File inputFile) {
        return prepareOriginalRecordPdfSource(inputFile, true);
    }

    private File prepareOriginalRecordPdfSource(File inputFile, boolean requireRepeatingRows) {
        File tempFile = null;
        try {
            tempFile = createTempExcelFile(inputFile);
            Files.copy(inputFile.toPath(), tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            ZipSecureFile.setMinInflateRatio(poiMinInflateRatio);
            Workbook workbook;
            try (FileInputStream inputStream = new FileInputStream(tempFile)) {
                workbook = WorkbookFactory.create(inputStream);
            }
            try (Workbook source = workbook) {
                if (source.getNumberOfSheets() == 0) {
                    throw new IOException("原始记录导出文件缺少工作表");
                }
                // POI 4.1.2的setPrintArea不会同步HSSF上层名称列表，必须最后处理打印区域。
                boolean adjusted = restoreOriginalRecordRepeatingRows(source);
                adjusted |= restoreNamedPrintAreas(source);
                if (adjusted) {
                    try (FileOutputStream outputStream = new FileOutputStream(tempFile)) {
                        source.write(outputStream);
                    }
                }
            }
            // 重新读取已写入的临时副本，按实际持久化的打印名称校验，不依赖旧的内存索引。
            try (FileInputStream inputStream = new FileInputStream(tempFile);
                 Workbook verified = WorkbookFactory.create(inputStream)) {
                for (int i = 0; i < verified.getNumberOfSheets(); i++) {
                    String printArea = verified.getPrintArea(i);
                    if (!hasText(printArea)) {
                        throw new IOException("原始记录临时文件第" + (i + 1) + "个工作表的打印区域未正确保存");
                    }
                    CellRangeAddress repeatingRows = verified.getSheetAt(i).getRepeatingRows();
                    if (requireRepeatingRows && i == 0 && repeatingRows == null) {
                        throw new IOException("原始记录临时文件的重复表头未正确保存");
                    }
                    log.info("原始记录PDF打印布局校验通过: sheet={}, printArea={}, repeatingRows={}",
                            verified.getSheetAt(i).getSheetName(), printArea,
                            repeatingRows == null ? "无（单页记录）" : repeatingRows.formatAsString());
                }
            }
            return tempFile;
        } catch (IOException | RuntimeException e) {
            deleteTempSource(tempFile, inputFile);
            log.error("原始记录PDF打印布局兼容处理失败: {}", inputFile.getAbsolutePath(), e);
            throw new RuntimeException("原始记录打印布局读取失败: " + e.getMessage(), e);
        }
    }

    private boolean restoreOriginalRecordRepeatingRows(Workbook workbook) {
        boolean adjusted = false;
        for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            if (sheet.getRepeatingRows() != null) continue;
            for (int i = 0; i < workbook.getNumberOfNames(); i++) {
                Name name = workbook.getNameAt(i);
                if (!"Print_Titles".equalsIgnoreCase(name.getNameName())
                        || !hasText(name.getRefersToFormula())
                        || (name.getSheetIndex() >= 0 && name.getSheetIndex() != sheetIndex)) continue;
                AreaReference area = new AreaReference(name.getRefersToFormula(), SpreadsheetVersion.EXCEL97);
                CellRangeAddress rows = new CellRangeAddress(area.getFirstCell().getRow(),
                        area.getLastCell().getRow(), -1, -1);
                boolean validSettings = sheet.getPrintSetup().getValidSettings();
                sheet.setRepeatingRows(rows);
                sheet.getPrintSetup().setValidSettings(validSettings);
                log.info("原始记录PDF转换临时文件恢复重复表头: sheet={}, rows={}-{}",
                        sheet.getSheetName(), rows.getFirstRow() + 1, rows.getLastRow() + 1);
                adjusted = true;
                break;
            }
        }
        if (adjusted) clearPrintName(workbook, "Print_Titles");
        return adjusted;
    }

    private boolean restoreNamedPrintAreas(Workbook workbook) {
        boolean adjusted = false;
        for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
            if (hasText(workbook.getPrintArea(sheetIndex))) continue;
            for (int i = 0; i < workbook.getNumberOfNames(); i++) {
                Name name = workbook.getNameAt(i);
                if (!"Print_Area".equalsIgnoreCase(name.getNameName())
                        || !hasText(name.getRefersToFormula())
                        || (name.getSheetIndex() >= 0 && name.getSheetIndex() != sheetIndex)) continue;
                try {
                    AreaReference area = new AreaReference(name.getRefersToFormula(), SpreadsheetVersion.EXCEL97);
                    CellReference first = area.getFirstCell();
                    CellReference last = area.getLastCell();
                    int targetSheet = resolveSheetIndex(workbook, first.getSheetName());
                    if (targetSheet < 0) targetSheet = sheetIndex;
                    workbook.setPrintArea(targetSheet, first.getCol(), last.getCol(), first.getRow(), last.getRow());
                    adjusted = true;
                    break;
                } catch (RuntimeException e) {
                    log.warn("恢复原始记录Print_Area失败: {}", name.getRefersToFormula(), e);
                }
            }
        }
        return adjusted;
    }

    private File prepareLibreOfficePdfSource(File inputFile, String businessType) {
        File tempFile = null;
        try {
            tempFile = createTempExcelFile(inputFile);
            Files.copy(inputFile.toPath(), tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            boolean adjusted = prepareWorkbookForLibreOffice(tempFile, inputFile, businessType);
            if (!adjusted) {
                deleteTempSource(tempFile, inputFile);
                return inputFile;
            }
            return tempFile;
        } catch (Exception e) {
            deleteTempSource(tempFile, inputFile);
            log.warn("LibreOffice页脚兼容处理失败，将使用原Excel导出PDF: {}", inputFile.getAbsolutePath(), e);
            return inputFile;
        }
    }

    private boolean prepareWorkbookForLibreOffice(File excelFile) throws IOException {
        return prepareWorkbookForLibreOffice(excelFile, excelFile, null);
    }

    private boolean prepareWorkbookForLibreOffice(File excelFile, File sourceFile) throws IOException {
        return prepareWorkbookForLibreOffice(excelFile, sourceFile, null);
    }

    private boolean prepareWorkbookForLibreOffice(File excelFile, File sourceFile, String businessType) throws IOException {
        boolean adjusted = false;
        Workbook workbook;
        ZipSecureFile.setMinInflateRatio(poiMinInflateRatio);
        try (FileInputStream inputStream = new FileInputStream(excelFile)) {
            workbook = WorkbookFactory.create(inputStream);
        }

        try {
            adjusted |= keepFirstSheetOnly(workbook);
            adjusted |= ensureRockUniaxialRepeatingTitleRows(workbook, sourceFile);
            adjusted |= restoreNamedPrintArea(workbook);
            adjusted |= ensureFixedLayoutPrintArea(workbook, businessType);
            if (SOIL_RESULT_BUSINESS_TYPE.equals(String.valueOf(businessType).trim())) {
                adjusted |= SoilResultPrintLayout.applyExistingWorkbook(workbook);
            }
            adjusted |= ensureFirstSheetPrintArea(workbook);
            if (footerCompatEnabled) {
                adjusted |= adjustFooterForLibreOffice(workbook);
            }

            if (adjusted) {
                try (FileOutputStream outputStream = new FileOutputStream(excelFile)) {
                    workbook.write(outputStream);
                }
            }
        } finally {
            workbook.close();
        }
        return adjusted;
    }

    private boolean keepFirstSheetOnly(Workbook workbook) {
        if (!singleSheetEnabled || workbook == null || workbook.getNumberOfSheets() <= 1) {
            return false;
        }
        for (int i = workbook.getNumberOfSheets() - 1; i >= 1; i--) {
            workbook.removeSheetAt(i);
        }
        workbook.setActiveSheet(0);
        workbook.setSelectedTab(0);
        log.info("LibreOffice PDF转换临时文件仅保留第一个Sheet，避免导出模板残留Sheet");
        return true;
    }

    private boolean ensureRockUniaxialRepeatingTitleRows(Workbook workbook, File excelFile) {
        if (workbook == null || workbook.getNumberOfSheets() == 0 || !isRockUniaxialResultFile(excelFile)) {
            return false;
        }
        String layoutKey = resolveRockUniaxialLayoutKey(excelFile);
        int titleEndRow = ROCK_UNIAXIAL_SATURATED_LAYOUT.equals(layoutKey) ? 8 : 7;
        Sheet sheet = workbook.getSheetAt(0);
        clearPrintName(workbook, "Print_Titles");
        sheet.setRepeatingRows(CellRangeAddress.valueOf("1:" + (titleEndRow + 1)));
        log.info("LibreOffice PDF转换临时文件补充岩石单轴抗压重复表头: sheet=0, rows=1-{}",
                titleEndRow + 1);
        return true;
    }

    private boolean isRockUniaxialResultFile(File excelFile) {
        if (excelFile == null) {
            return false;
        }
        String baseName = FilenameUtils.getBaseName(excelFile.getName());
        return baseName != null && baseName.contains("岩石单轴抗压");
    }

    private boolean restoreNamedPrintArea(Workbook workbook) {
        if (workbook == null || workbook.getNumberOfSheets() == 0 || hasText(workbook.getPrintArea(0))) {
            return false;
        }

        for (int i = 0; i < workbook.getNumberOfNames(); i++) {
            Name name = workbook.getNameAt(i);
            if (!"Print_Area".equalsIgnoreCase(name.getNameName()) || !hasText(name.getRefersToFormula())) {
                continue;
            }
            try {
                AreaReference area = new AreaReference(name.getRefersToFormula(), SpreadsheetVersion.EXCEL97);
                CellReference first = area.getFirstCell();
                CellReference last = area.getLastCell();
                int sheetIndex = resolveSheetIndex(workbook, first.getSheetName());
                if (sheetIndex < 0 || sheetIndex >= workbook.getNumberOfSheets()) {
                    sheetIndex = Math.max(0, name.getSheetIndex());
                }
                clearPrintName(workbook, "Print_Area");
                workbook.setPrintArea(sheetIndex, first.getCol(), last.getCol(), first.getRow(), last.getRow());
                log.info("LibreOffice PDF转换临时文件恢复WPS普通Print_Area: sheet={}, rows={}-{}, cols={}-{}",
                        workbook.getSheetAt(sheetIndex).getSheetName(), first.getRow() + 1, last.getRow() + 1,
                        columnName(first.getCol()), columnName(last.getCol()));
                return true;
            } catch (Exception e) {
                log.warn("恢复WPS普通Print_Area失败: {}", name.getRefersToFormula(), e);
            }
        }
        return false;
    }

    private int resolveSheetIndex(Workbook workbook, String sheetName) {
        if (!hasText(sheetName)) {
            return -1;
        }
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            if (sheetName.equals(workbook.getSheetName(i))) {
                return i;
            }
        }
        return -1;
    }

    private boolean ensureFixedLayoutPrintArea(Workbook workbook, String businessType) {
        if (workbook == null || workbook.getNumberOfSheets() == 0) {
            return false;
        }

        String bt = String.valueOf(businessType).trim();
        int lastCol;
        String layoutName;
        if (WATER_CORROSION_BUSINESS_TYPE.equals(bt)) {
            lastCol = WATER_CORROSION_PRINT_LAST_COL;
            layoutName = "水腐蚀性";
        } else if (SOIL_SOLUBLE_SALT_BUSINESS_TYPE.equals(bt)) {
            lastCol = SOIL_SOLUBLE_SALT_PRINT_LAST_COL;
            layoutName = "土中易溶盐";
        } else {
            return false;
        }

        Sheet sheet = workbook.getSheetAt(0);
        normalizeFixedLayoutSheet(sheet, bt);
        int lastRow = resolvePrintableLastRow(sheet);
        if (lastRow < 0) {
            return false;
        }
        String expected = formatPrintArea(sheet.getSheetName(), 0, lastCol, 0, lastRow);
        String current = workbook.getPrintArea(0);
        if (expected.equals(current)) {
            return false;
        }

        clearPrintName(workbook, "Print_Area");
        workbook.setPrintArea(0, 0, lastCol, 0, lastRow);
        log.info("LibreOffice PDF转换临时文件强制{}打印区域: sheet={}, rows=1-{}, cols=A-{}",
                layoutName, sheet.getSheetName(), lastRow + 1, columnName(lastCol));
        return true;
    }

    private void normalizeFixedLayoutSheet(Sheet sheet, String businessType) {
        if (WATER_CORROSION_BUSINESS_TYPE.equals(businessType)) {
            ensureMinRowHeight(sheet, 1, 22.5F);
            ensureMinRowHeight(sheet, 3, 24F);
            normalizeWaterCorrosionHardnessDisplay(sheet);
        } else if (SOIL_SOLUBLE_SALT_BUSINESS_TYPE.equals(businessType)) {
            ensureMinRowHeight(sheet, 1, 26F);
            ensureMinRowHeight(sheet, 2, 27F);
            for (int i = 33; i <= sheet.getLastRowNum(); i += 34) {
                clearRowContents(sheet, i);
                hideRow(sheet, i);
            }
            sheet.getFooter().setCenter("第&P页  共&N页");
            sheet.setHorizontallyCenter(true);
            sheet.setFitToPage(true);
        }
    }

    /**
     * 水腐蚀性：负硬度有值时，永久硬度不能显示模板公式算出的负数。
     * 这里处理 Excel 转 PDF 的临时文件，兼容已生成的旧 Excel 仍带 K=总硬度-暂时硬度公式的情况。
     */
    private void normalizeWaterCorrosionHardnessDisplay(Sheet sheet) {
        for (int baseRow = 0; baseRow <= sheet.getLastRowNum(); baseRow += 32) {
            Cell negativeHardnessCell = getCell(sheet, baseRow + 16, 10);
            if (hasVisibleCellValue(negativeHardnessCell)) {
                clearCell(sheet, baseRow + 15, 10);
            }
        }
    }

    private Cell getCell(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        return row != null ? row.getCell(colIndex) : null;
    }

    private void clearCell(Sheet sheet, int rowIndex, int colIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        if (cell.getCellType() == CellType.FORMULA) {
            CellStyle style = cell.getCellStyle();
            row.removeCell(cell);
            cell = row.createCell(colIndex, CellType.BLANK);
            if (style != null) {
                cell.setCellStyle(style);
            }
        }
        cell.setBlank();
    }

    private boolean hasVisibleCellValue(Cell cell) {
        if (cell == null) {
            return false;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                return Math.abs(cell.getNumericCellValue()) > 0.0000000001D;
            case STRING:
                String stringValue = cell.getStringCellValue();
                return stringValue != null && !stringValue.trim().isEmpty();
            case BOOLEAN:
                return true;
            case FORMULA:
                return hasVisibleFormulaValue(cell);
            default:
                return false;
        }
    }

    private boolean hasVisibleFormulaValue(Cell cell) {
        switch (cell.getCachedFormulaResultType()) {
            case NUMERIC:
                return Math.abs(cell.getNumericCellValue()) > 0.0000000001D;
            case STRING:
                String stringValue = cell.getStringCellValue();
                return stringValue != null && !stringValue.trim().isEmpty();
            case BOOLEAN:
                return true;
            default:
                return false;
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
            org.apache.poi.ss.usermodel.Cell cell = row.getCell(colIndex);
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

    private boolean ensureFirstSheetPrintArea(Workbook workbook) {
        if (workbook == null || workbook.getNumberOfSheets() == 0 || hasText(workbook.getPrintArea(0))) {
            return false;
        }

        Sheet sheet = workbook.getSheetAt(0);
        int lastRow = sheet.getLastRowNum();
        int lastCol = resolveLastUsedColumn(sheet);
        if (lastRow < 0 || lastCol < 0) {
            return false;
        }

        clearPrintName(workbook, "Print_Area");
        workbook.setPrintArea(0, 0, lastCol, 0, lastRow);
        log.info("LibreOffice PDF转换临时文件补充打印区域: sheet={}, rows=1-{}, cols=A-{}",
                sheet.getSheetName(), lastRow + 1, columnName(lastCol));
        return true;
    }

    private int resolvePrintableLastRow(Sheet sheet) {
        for (int i = sheet.getLastRowNum(); i >= 0; i--) {
            Row row = sheet.getRow(i);
            if (row == null || row.getZeroHeight()) {
                continue;
            }
            return i;
        }
        return sheet.getLastRowNum();
    }

    private String formatPrintArea(String sheetName, int firstCol, int lastCol, int firstRow, int lastRow) {
        return sheetName + "!$" + columnName(firstCol) + "$" + (firstRow + 1)
                + ":$" + columnName(lastCol) + "$" + (lastRow + 1);
    }

    private void clearPrintName(Workbook workbook, String nameName) {
        for (int i = workbook.getNumberOfNames() - 1; i >= 0; i--) {
            org.apache.poi.ss.usermodel.Name name = workbook.getNameAt(i);
            if (nameName.equalsIgnoreCase(name.getNameName())) {
                workbook.removeName(i);
            }
        }
    }

    private int resolveLastUsedColumn(Sheet sheet) {
        int lastCol = -1;
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null && row.getLastCellNum() > 0) {
                lastCol = Math.max(lastCol, row.getLastCellNum() - 1);
            }
        }
        return lastCol;
    }

    private String columnName(int columnIndex) {
        StringBuilder name = new StringBuilder();
        int col = columnIndex;
        do {
            name.insert(0, (char) ('A' + (col % 26)));
            col = col / 26 - 1;
        } while (col >= 0);
        return name.toString();
    }

    private File createTempExcelFile(File inputFile) throws IOException {
        File tempDir = new File(UtumConfig.getProfile(), "soiltest/result/pdf/.tmp");
        if (!tempDir.exists() && !tempDir.mkdirs()) {
            throw new IOException("PDF临时目录创建失败: " + tempDir.getAbsolutePath());
        }

        String extension = FilenameUtils.getExtension(inputFile.getName());
        String prefix = FilenameUtils.getBaseName(inputFile.getName());
        if (prefix.length() < 3) {
            prefix = "pdf-export";
        }
        return File.createTempFile(prefix + "-", "." + extension, tempDir);
    }

    private boolean adjustFooterForLibreOffice(Workbook workbook) {
        boolean adjusted = false;
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            Footer footer = sheet.getFooter();
            if (!hasFooterText(footer)) {
                continue;
            }

            double safeFooterMargin = Math.max(0.1, footerMargin);
            double safeFooterMinGap = Math.max(0, footerMinGap);
            double bottomMargin = sheet.getMargin(Sheet.BottomMargin);
            double minBottomMargin = safeFooterMargin + safeFooterMinGap;
            if (bottomMargin < minBottomMargin) {
                sheet.setMargin(Sheet.BottomMargin, minBottomMargin);
                bottomMargin = minBottomMargin;
            }
            safeFooterMargin = Math.max(0.1, Math.min(safeFooterMargin, bottomMargin - safeFooterMinGap));
            sheet.setMargin(Sheet.FooterMargin, safeFooterMargin);
            footer.setLeft(formatFooterText(footer.getLeft()));
            footer.setCenter(formatFooterText(footer.getCenter()));
            footer.setRight(formatFooterText(footer.getRight()));
            adjusted = true;
        }
        return adjusted;
    }

    private boolean hasFooterText(Footer footer) {
        return hasText(footer.getLeft()) || hasText(footer.getCenter()) || hasText(footer.getRight());
    }

    private boolean hasText(String text) {
        return text != null && !text.trim().isEmpty();
    }

    private String formatFooterText(String text) {
        if (!hasText(text)) {
            return text;
        }

        String result = text.replaceFirst("^\\s*&\\d+\\s*", " ");
        StringBuilder prefix = new StringBuilder();
        if (footerFontName != null && !footerFontName.trim().isEmpty()) {
            prefix.append("&\"").append(footerFontName.trim()).append("\"");
        }
        if (footerFontSize > 0) {
            prefix.append("&").append(footerFontSize);
        }
        if (prefix.length() == 0) {
            return result;
        }
        return prefix.append(" ").append(result.trim()).toString();
    }

    private void deleteTempSource(File convertFile, File inputFile) {
        if (convertFile == null || inputFile == null || convertFile.equals(inputFile)) {
            return;
        }
        try {
            Files.deleteIfExists(convertFile.toPath());
        } catch (IOException e) {
            log.warn("删除PDF导出临时Excel失败: {}", convertFile.getAbsolutePath(), e);
        }
    }

    private void ensureOfficeManagerStarted() throws OfficeException {
        if (officeManager != null && officeManager.isRunning()) {
            return;
        }

        File workingDir = new File(UtumConfig.getProfile(), "soiltest/result/pdf/.jodconverter");
        if (!workingDir.exists()) {
            workingDir.mkdirs();
        }

        if ("external".equalsIgnoreCase(String.valueOf(managerType).trim())) {
            ExternalOfficeManager.Builder builder = ExternalOfficeManager.builder()
                    .hostName(hostName)
                    .portNumbers(portNumber)
                    .connectOnStart(true)
                    .connectFailFast(true)
                    .connectTimeout(connectTimeout)
                    .taskExecutionTimeout(taskExecutionTimeout)
                    .taskQueueTimeout(taskQueueTimeout)
                    .workingDir(workingDir);

            log.info("LibreOffice PDF转换使用外部Office进程: host={}, port={}", hostName, portNumber);
            officeManager = builder.build();
            officeManager.start();
            return;
        }

        LocalOfficeManager.Builder builder = LocalOfficeManager.builder()
                .portNumbers(portNumber)
                .existingProcessAction(ExistingProcessAction.CONNECT_OR_KILL)
                .taskExecutionTimeout(taskExecutionTimeout)
                .taskQueueTimeout(taskQueueTimeout)
                .startFailFast(true);

        String resolvedOfficeHome = resolveOfficeHome();
        if (hasText(resolvedOfficeHome)) {
            builder.officeHome(resolvedOfficeHome);
            log.info("LibreOffice PDF转换使用Office目录: {}", resolvedOfficeHome);
        }

        String resolvedTemplateProfileDir = resolveTemplateProfileDir();
        if (hasText(resolvedTemplateProfileDir)) {
            builder.templateProfileDir(resolvedTemplateProfileDir);
            log.info("LibreOffice PDF转换使用模板配置目录: {}", resolvedTemplateProfileDir);
        }

        builder.workingDir(workingDir);

        officeManager = builder.build();
        officeManager.start();
    }

    private String resolveOfficeHome() {
        String configured = trimToNull(officeHome);
        if (isUsableOfficeHome(configured)) {
            return configured;
        }
        if (isUsableOfficeHome(DOCKER_OFFICE_HOME)) {
            if (hasText(configured)) {
                log.warn("配置的LibreOffice目录不可用: {}，自动使用容器内目录: {}", configured, DOCKER_OFFICE_HOME);
            }
            return DOCKER_OFFICE_HOME;
        }
        return configured;
    }

    private boolean isUsableOfficeHome(String path) {
        if (!hasText(path)) {
            return false;
        }
        File officeDir = new File(path);
        if (!officeDir.isDirectory()) {
            return false;
        }
        File soffice = new File(officeDir, "program/soffice");
        File sofficeExe = new File(officeDir, "program/soffice.exe");
        return soffice.isFile() || sofficeExe.isFile();
    }

    private String resolveTemplateProfileDir() {
        String configured = trimToNull(templateProfileDir);
        if (isUsableTemplateProfileDir(configured)) {
            return configured;
        }
        if (isUsableTemplateProfileDir(DOCKER_TEMPLATE_PROFILE_DIR)) {
            if (hasText(configured)) {
                log.warn("配置的LibreOffice模板配置目录不可用: {}，自动使用容器内目录: {}",
                        configured, DOCKER_TEMPLATE_PROFILE_DIR);
            }
            return DOCKER_TEMPLATE_PROFILE_DIR;
        }
        return configured;
    }

    private boolean isUsableTemplateProfileDir(String path) {
        return hasText(path) && new File(path, "user").isDirectory();
    }

    private String trimToNull(String text) {
        if (!hasText(text)) {
            return null;
        }
        return text.trim();
    }

    private File resolveProfileFile(String profilePath) {
        if (profilePath == null || profilePath.trim().isEmpty()) {
            throw new RuntimeException("成果文件路径为空");
        }
        if (!profilePath.startsWith("/profile/")) {
            throw new RuntimeException("只支持导出/profile目录下的成果文件");
        }
        return new File(UtumConfig.getProfile(), profilePath.substring("/profile/".length()));
    }

    private void validateExcelFile(File file, String originalPath) {
        if (!file.exists() || !file.isFile()) {
            throw new RuntimeException("成果文件不存在: " + originalPath);
        }

        String ext = FilenameUtils.getExtension(file.getName()).toLowerCase(Locale.ROOT);
        if (!"xls".equals(ext) && !"xlsx".equals(ext) && !"xlsm".equals(ext)) {
            throw new RuntimeException("当前文件不是Excel，无法导出PDF");
        }
    }

    private void validatePdfFile(File file, String originalPath) {
        if (!file.exists() || !file.isFile()) {
            throw new RuntimeException("PDF成果文件不存在: " + originalPath);
        }

        String ext = FilenameUtils.getExtension(file.getName()).toLowerCase(Locale.ROOT);
        if (!"pdf".equals(ext)) {
            throw new RuntimeException("当前文件不是PDF，无法进行PDF签章");
        }
    }

    private boolean isManualStampedPdf(File file) {
        if (file == null || !file.exists()) {
            return false;
        }
        File manualStampDir = new File(UtumConfig.getProfile(), MANUAL_PDF_STAMP_DIR);
        try {
            return manualStampDir.getCanonicalFile().equals(file.getParentFile().getCanonicalFile())
                    && FilenameUtils.getBaseName(file.getName()).contains("_stamped_");
        } catch (IOException e) {
            return false;
        }
    }

    private String toProfilePath(File file) {
        String profileRoot = new File(UtumConfig.getProfile()).getAbsolutePath();
        String absolutePath = file.getAbsolutePath();
        String relativePath = absolutePath.substring(profileRoot.length()).replace(File.separatorChar, '/');
        if (!relativePath.startsWith("/")) {
            relativePath = "/" + relativePath;
        }
        return "/profile" + relativePath;
    }

    /**
     * 将 XLS 格式文件转换为 XLSX 格式
     *
     * @param inputFile  输入的 .xls 文件
     * @param outputFile 输出的 .xlsx 文件
     */
    public synchronized void convertXlsToXlsx(File inputFile, File outputFile) {
        try {
            ensureOfficeManagerStarted();
            DocumentConverter converter = LocalConverter.make(officeManager);
            converter.convert(inputFile).to(outputFile).execute();
            log.info("XLS 转换为 XLSX 成功: {} -> {}", inputFile.getAbsolutePath(), outputFile.getAbsolutePath());
        } catch (OfficeException e) {
            log.error("XLS 转换为 XLSX 失败: {}", inputFile.getAbsolutePath(), e);
            throw new RuntimeException("LibreOffice 转换 XLS 为 XLSX 失败: " + e.getMessage(), e);
        }
    }

    @PreDestroy
    public void destroy() {
        OfficeUtils.stopQuietly(officeManager);
    }
}
