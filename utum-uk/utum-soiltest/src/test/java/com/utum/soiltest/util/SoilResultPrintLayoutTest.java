package com.utum.soiltest.util;

import com.utum.soiltest.service.impl.GeoResultReportGenerator;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Test;
import org.w3c.dom.Element;

import java.awt.font.FontRenderContext;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

public class SoilResultPrintLayoutTest {
    @Test
    public void realTemplatesRetainLayoutAcrossPagesAndRepeatedSaves() throws Exception {
        for (boolean v2 : new boolean[] {false, true}) {
            for (int count : new int[] {1, 16, 17, 32, 33}) {
                verifyTemplate(v2, count);
            }
        }
    }

    @Test
    public void scaleUsesOnlyVisiblePrintColumnsAndRespondsToWidthChanges() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = wideSheet(workbook);
            short initial = SoilResultPrintLayout.calculateScale(sheet, 19);
            assertTrue(initial < 100);
            sheet.setColumnWidth(25, 255 * 256);
            assertEquals(initial, SoilResultPrintLayout.calculateScale(sheet, 19));
            sheet.setColumnHidden(10, true);
            assertTrue(SoilResultPrintLayout.calculateScale(sheet, 19) > initial);
            sheet.setColumnHidden(10, false);
            sheet.setColumnWidth(10, 60 * 256);
            assertTrue(SoilResultPrintLayout.calculateScale(sheet, 19) < initial);
            assertTrue(SoilResultPrintLayout.calculateScale(sheet, 20)
                    < SoilResultPrintLayout.calculateScale(sheet, 19));
        }
    }

    @Test
    public void scaleUsesMarginsOrientationAndDefaultFont() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = wideSheet(workbook);
            short landscape = SoilResultPrintLayout.calculateScale(sheet, 19);
            sheet.setMargin(Sheet.LeftMargin, 1.5);
            assertTrue(SoilResultPrintLayout.calculateScale(sheet, 19) < landscape);
            sheet.setMargin(Sheet.LeftMargin, 0.5);
            sheet.getPrintSetup().setLandscape(false);
            assertTrue(SoilResultPrintLayout.calculateScale(sheet, 19) < landscape);
            sheet.getPrintSetup().setLandscape(true);
            workbook.getFontAt(0).setFontHeightInPoints((short) 20);
            assertTrue(SoilResultPrintLayout.calculateScale(sheet, 19) < landscape);
        }
    }

    @Test
    public void percentIsRoundedDownAndDoesNotEnlargeNarrowSheets() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = wideSheet(workbook);
            workbook.getFontAt(0).setFontName("Monospaced");
            workbook.getFontAt(0).setFontHeightInPoints((short) 12);
            java.awt.Font font = new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12);
            FontRenderContext context = new FontRenderContext(null, true, true);
            double digitWidth = font.getStringBounds("0", context).getWidth() * 96 / 72;
            double columnPixels = Math.floor((20 * 256 + Math.floor(128 / digitWidth)) / 256 * digitWidth);
            double available = (420 / 25.4 - 1) * 96;
            assertEquals((short) Math.floor(available / (20 * columnPixels) * 100),
                    SoilResultPrintLayout.calculateScale(sheet, 19));
            assertEquals(100, SoilResultPrintLayout.calculateScale(sheet, 0));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidPrintableWidthIsRejected() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = wideSheet(workbook);
            sheet.setMargin(Sheet.LeftMargin, 100);
            SoilResultPrintLayout.apply(sheet, 19);
        }
    }

    private XSSFSheet wideSheet(XSSFWorkbook workbook) {
        XSSFSheet sheet = workbook.createSheet();
        sheet.getPrintSetup().setPaperSize(PrintSetup.A3_PAPERSIZE);
        sheet.getPrintSetup().setLandscape(true);
        sheet.setMargin(Sheet.LeftMargin, 0.5);
        sheet.setMargin(Sheet.RightMargin, 0.5);
        for (int col = 0; col < 21; col++) {
            sheet.setColumnWidth(col, 20 * 256);
        }
        return sheet;
    }

    private void verifyTemplate(boolean v2, int dataCount) throws Exception {
        String template = "template/\u571f\u5de5\u6210\u679c\u8868\u6a21\u7248"
                + (v2 ? "-2" : "") + ".xlsx";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(template);
             XSSFWorkbook workbook = new XSSFWorkbook(input)) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            GeoResultReportGenerator generator = new GeoResultReportGenerator();
            Method copyRows = GeoResultReportGenerator.class.getDeclaredMethod("copyRows",
                    Sheet.class, int.class, int.class, int.class);
            copyRows.setAccessible(true);
            int pages = (dataCount + 15) / 16;
            for (int page = 1; page < pages; page++) {
                copyRows.invoke(generator, sheet, 14, 29, 36 + (page - 1) * 22);
                copyRows.invoke(generator, sheet, 30, 35, 52 + (page - 1) * 22);
            }
            for (int i = 0; i < pages * 16; i++) {
                int row = i < 16 ? 14 + i : 36 + (i / 16 - 1) * 22 + i % 16;
                sheet.getRow(row).getCell(0).setCellValue(i < dataCount ? "SAMPLE-" + (i + 1) : "");
            }
            int lastCol = v2 ? 38 : 32;
            int[] widths = new int[lastCol + 1];
            for (int col = 0; col <= lastCol; col++) {
                widths[col] = sheet.getColumnWidth(col);
            }
            double margin = sheet.getMargin(Sheet.LeftMargin);
            long screenZoom = sheet.getCTWorksheet().getSheetViews().getSheetViewArray(0).getZoomScale();
            String titles = sheet.getRepeatingRows().formatAsString();
            String footer = sheet.getFooter().getCenter();
            String header = sheet.getHeader().getCenter();
            String rowXml = sheet.getRow(33).getCTRow().xmlText();
            sheet.setFitToPage(true);
            sheet.getPrintSetup().setFitWidth((short) 1);
            sheet.getPrintSetup().setFitHeight((short) 1);
            sheet.setColumnBreak(10);
            Method normalize = GeoResultReportGenerator.class.getDeclaredMethod("normalizePrintLayout",
                    XSSFWorkbook.class, Sheet.class, boolean.class, int.class);
            normalize.setAccessible(true);
            normalize.invoke(generator, workbook, sheet, v2, pages);
            short scale = sheet.getPrintSetup().getScale();
            normalize.invoke(generator, workbook, sheet, v2, pages);
            assertEquals(scale, sheet.getPrintSetup().getScale());
            assertEquals(rowXml, sheet.getRow(33).getCTRow().xmlText());
            assertEquals(35 + (pages - 1) * 22, sheet.getLastRowNum());
            assertEquals(pages - 1, sheet.getRowBreaks().length);
            for (int page = 0; page < pages - 1; page++) {
                assertEquals(35 + page * 22, sheet.getRowBreaks()[page]);
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            workbook.write(output);
            byte[] bytes = output.toByteArray();
            try (XSSFWorkbook saved = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
                XSSFSheet actual = saved.getSheetAt(0);
                assertEquals("pageBreakPreview", ((Element) actual.getCTWorksheet().getSheetViews()
                        .getSheetViewArray(0).getDomNode()).getAttribute("view"));
                assertEquals("A1", actual.getCTWorksheet().getSheetViews().getSheetViewArray(0).getTopLeftCell());
                assertEquals(new CellAddress("A1"), actual.getActiveCell());
                assertEquals(screenZoom, actual.getCTWorksheet().getSheetViews().getSheetViewArray(0).getZoomScale());
                assertEquals(scale, actual.getPrintSetup().getScale());
                assertFalse(actual.getFitToPage());
                assertFalse(actual.getCTWorksheet().getPageSetup().isSetFitToWidth());
                assertFalse(actual.getCTWorksheet().getPageSetup().isSetFitToHeight());
                assertEquals(0, actual.getColumnBreaks().length);
                assertArrayEquals(sheet.getRowBreaks(), actual.getRowBreaks());
                assertEquals(workbook.getPrintArea(0), saved.getPrintArea(0));
                assertEquals(titles, actual.getRepeatingRows().formatAsString());
                assertEquals(footer, actual.getFooter().getCenter());
                assertEquals(header, actual.getHeader().getCenter());
                assertEquals(margin, actual.getMargin(Sheet.LeftMargin), 0);
                assertEquals(PrintSetup.A3_PAPERSIZE, actual.getPrintSetup().getPaperSize());
                assertTrue(actual.getPrintSetup().getLandscape());
                for (int col = 0; col <= lastCol; col++) {
                    assertEquals(widths[col], actual.getColumnWidth(col));
                }
            }
            String samplesDir = System.getProperty("soil.print.samples");
            if (samplesDir != null) {
                Path directory = Paths.get(samplesDir);
                Files.createDirectories(directory);
                Files.write(directory.resolve("soil-v" + (v2 ? 2 : 1) + "-rows-" + dataCount + ".xlsx"), bytes);
            }
        }
    }
}
