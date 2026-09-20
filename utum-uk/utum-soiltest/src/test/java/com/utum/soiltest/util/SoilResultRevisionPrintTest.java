package com.utum.soiltest.util;

import com.utum.soiltest.service.impl.ExcelPdfConvertService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jodconverter.local.LocalConverter;
import org.jodconverter.local.filter.RefreshFilter;
import org.jodconverter.local.office.LocalOfficeManager;
import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.DirectoryStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.Assert.*;

public class SoilResultRevisionPrintTest {
    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void revisionsPreserveCustomRangesBreaksContentAndFontsInBothFormats() throws Exception {
        for (boolean xlsx : new boolean[] {true, false}) {
            try (Workbook workbook = xlsx ? new XSSFWorkbook() : new HSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Revised result");
                sheet.getPrintSetup().setPaperSize(PrintSetup.A3_PAPERSIZE);
                sheet.getPrintSetup().setLandscape(true);
                sheet.setColumnWidth(0, 255 * 256);
                sheet.setColumnWidth(42, 255 * 256);
                sheet.createRow(108).createCell(40).setCellValue("Revised last column");
                sheet.getRow(108).createCell(39).setCellFormula("1+2");
                workbook.setPrintArea(0, 1, 40, 0, 110);
                sheet.setRepeatingRows(CellRangeAddress.valueOf("1:14"));
                sheet.setRowBreak(35);
                sheet.setRowBreak(62);
                sheet.setRowBreak(87);
                String area = workbook.getPrintArea(0);
                String font = workbook.getFontAt(0).getFontName();
                assertTrue(SoilResultPrintLayout.applyExistingWorkbook(workbook));
                assertEquals(area, workbook.getPrintArea(0));
                assertArrayEquals(new int[] {35, 62, 87}, sheet.getRowBreaks());
                assertEquals("Revised last column", sheet.getRow(108).getCell(40).getStringCellValue());
                assertEquals("1+2", sheet.getRow(108).getCell(39).getCellFormula());
                assertEquals(font, workbook.getFontAt(0).getFontName());
                assertEquals(108, sheet.getLastRowNum());
                assertFalse(sheet.getFitToPage());
                assertTrue(sheet.getPrintSetup().getScale() > 10);
            }
        }
    }

    @Test
    public void missingPrintAreaIgnoresEmptyFormattingAndIncludesMergedContent() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet();
            sheet.getPrintSetup().setPaperSize(PrintSetup.A3_PAPERSIZE);
            sheet.createRow(3).createCell(1).setCellValue("Header");
            sheet.createRow(20).createCell(12).setCellValue("Footer");
            sheet.addMergedRegion(new CellRangeAddress(20, 23, 12, 15));
            sheet.createRow(500).createCell(100).setCellStyle(workbook.createCellStyle());
            SoilResultPrintLayout.applyExistingWorkbook(workbook);
            assertTrue(workbook.getPrintArea(0).endsWith("$B$4:$P$24"));
            assertEquals(500, sheet.getLastRowNum());
        }
    }

    @Test
    public void failedNormalizationLeavesUploadedBytesIntact() throws Exception {
        Path file = temporary.newFile("invalid.xlsx").toPath();
        byte[] original = {1, 2, 3, 4};
        Files.write(file, original);
        try {
            SoilResultPrintLayout.normalizeRevisionFile(file.toFile());
            fail("Invalid workbook must fail");
        } catch (Exception expected) {
            assertArrayEquals(original, Files.readAllBytes(file));
            assertEquals(1, temporary.getRoot().listFiles().length);
        }
    }

    @Test
    public void pdfPreparationDoesNotIncludeEmptyFormattingWhenPrintAreaIsMissing() throws Exception {
        File file = temporary.newFile("revision.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet();
            sheet.getPrintSetup().setPaperSize(PrintSetup.A3_PAPERSIZE);
            sheet.createRow(0).createCell(0).setCellValue("Header");
            sheet.createRow(20).createCell(12).setCellValue("Footer");
            sheet.createRow(500).createCell(100).setCellStyle(workbook.createCellStyle());
            try (OutputStream output = Files.newOutputStream(file.toPath())) {
                workbook.write(output);
            }
        }
        assertTrue(prepareForPdf(file, file));
        try (InputStream input = Files.newInputStream(file.toPath());
             XSSFWorkbook workbook = new XSSFWorkbook(input)) {
            assertTrue(workbook.getPrintArea(0).endsWith("$A$1:$M$21"));
            assertEquals(500, workbook.getSheetAt(0).getLastRowNum());
        }
    }

    @Test
    public void suppliedRevisionExportsWithoutHorizontalExtraPages() throws Exception {
        String samplePath = System.getProperty("soil.print.revisionSample");
        String officeHome = System.getProperty("soil.print.officeHome");
        Assume.assumeTrue(samplePath != null && officeHome != null);
        Path source = Paths.get(samplePath);
        byte[] sourceBytes = Files.readAllBytes(source);
        Path outputDir = Paths.get(System.getProperty("soil.print.revisionOutput",
                temporary.getRoot().getAbsolutePath()));
        Files.createDirectories(outputDir);
        Path uploaded = outputDir.resolve("revision-normalized.xlsx");
        Files.copy(source, uploaded, StandardCopyOption.REPLACE_EXISTING);
        SoilResultPrintLayout.normalizeRevisionFile(uploaded.toFile());
        int expectedPages;
        try (InputStream input = Files.newInputStream(source);
             XSSFWorkbook original = new XSSFWorkbook(input);
             InputStream savedInput = Files.newInputStream(uploaded);
             XSSFWorkbook saved = new XSSFWorkbook(savedInput)) {
            Sheet before = original.getSheetAt(0);
            Sheet after = saved.getSheetAt(0);
            assertEquals(original.getPrintArea(0), saved.getPrintArea(0));
            assertArrayEquals(before.getRowBreaks(), after.getRowBreaks());
            assertEquals(before.getLastRowNum(), after.getLastRowNum());
            assertEquals(before.getNumMergedRegions(), after.getNumMergedRegions());
            assertEquals(original.getFontAt(0).getFontName(), saved.getFontAt(0).getFontName());
            assertEquals(original.getAllPictures().size(), saved.getAllPictures().size());
            for (int index = 0; index < original.getAllPictures().size(); index++) {
                assertArrayEquals(original.getAllPictures().get(index).getData(), saved.getAllPictures().get(index).getData());
            }
            for (int row = 0; row <= before.getLastRowNum(); row++) {
                assertEquals(original.getSheetAt(0).getRow(row).getCTRow().xmlText(),
                        saved.getSheetAt(0).getRow(row).getCTRow().xmlText());
            }
            expectedPages = before.getRowBreaks().length + 1;
        }

        // Exercise the same temporary-workbook preparation used for existing uploaded revisions.
        Path pdfSource = outputDir.resolve("revision-pdf-source.xlsx");
        Files.copy(source, pdfSource, StandardCopyOption.REPLACE_EXISTING);
        assertTrue(prepareForPdf(pdfSource.toFile(), source.toFile()));
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        LocalOfficeManager manager = LocalOfficeManager.builder().officeHome(officeHome)
                .portNumbers(port).workingDir(temporary.newFolder("office")).build();
        Path pdf = outputDir.resolve("revision-fixed.pdf");
        try {
            manager.start();
            LocalConverter converter = LocalConverter.builder().officeManager(manager)
                    .filterChain(RefreshFilter.REFRESH, new SoilResultPdfPrintFilter()).build();
            converter.convert(pdfSource.toFile()).to(pdf.toFile()).execute();
            String generatedSamples = System.getProperty("soil.print.samples");
            if (generatedSamples != null) {
                try (DirectoryStream<Path> samples = Files.newDirectoryStream(Paths.get(generatedSamples), "soil-v*-rows-*.xlsx")) {
                    for (Path sample : samples) {
                        String filename = sample.getFileName().toString();
                        int rows = Integer.parseInt(filename.substring(filename.lastIndexOf('-') + 1, filename.length() - 5));
                        Path result = outputDir.resolve(filename.replace(".xlsx", ".pdf"));
                        converter.convert(sample.toFile()).to(result.toFile()).execute();
                        try (PDDocument document = PDDocument.load(result.toFile())) {
                            assertEquals(filename, (rows + 15) / 16, document.getNumberOfPages());
                        }
                    }
                }
            }
        } finally {
            manager.stop();
        }
        try (PDDocument document = PDDocument.load(pdf.toFile())) {
            assertEquals(expectedPages, document.getNumberOfPages());
            for (int page = 1; page <= expectedPages; page++) {
                PDFTextStripper reader = new PDFTextStripper();
                reader.setStartPage(page);
                reader.setEndPage(page);
                String text = reader.getText(document).replaceAll("\\s+", "");
                // The vertical header is interleaved with neighboring columns in PDF text order.
                assertTrue("Missing last column on page " + page,
                        text.contains("\u5907") && text.contains("\u6ce8"));
                assertTrue("Missing personnel on page " + page, text.contains("\u6279\u51c6"));
            }
        }
        assertArrayEquals(sourceBytes, Files.readAllBytes(source));
    }

    private boolean prepareForPdf(File file, File source) throws Exception {
        ExcelPdfConvertService service = new ExcelPdfConvertService();
        Field ratio = ExcelPdfConvertService.class.getDeclaredField("poiMinInflateRatio");
        ratio.setAccessible(true);
        ratio.set(service, 0.001);
        Method prepare = ExcelPdfConvertService.class.getDeclaredMethod("prepareWorkbookForLibreOffice",
                File.class, File.class, String.class);
        prepare.setAccessible(true);
        return (Boolean) prepare.invoke(service, file, source, "1");
    }
}
