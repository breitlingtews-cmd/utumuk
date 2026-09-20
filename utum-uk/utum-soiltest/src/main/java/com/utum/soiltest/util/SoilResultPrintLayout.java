package com.utum.soiltest.util;

import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.AreaReference;
import org.apache.poi.ss.util.CellAddress;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTPageSetup;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTSheetView;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTSheetViews;
import org.w3c.dom.Element;

import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Page-break preview and fixed, one-page-wide print scaling for soil result workbooks. */
public final class SoilResultPrintLayout {
    private static final double PIXELS_PER_INCH = 96.0;
    private static final double POINTS_PER_INCH = 72.0;
    private static final double MM_PER_INCH = 25.4;
    private static final FontRenderContext FONT_CONTEXT = new FontRenderContext(null, true, true);

    private SoilResultPrintLayout() {
    }

    public static void apply(Sheet sheet, int lastPrintColumn) {
        short scale = calculateScale(sheet, lastPrintColumn);
        applyPrintSettings(sheet, scale);
    }

    /** Adjust only print metadata, preserving revision contents, drawings and manual row breaks. */
    public static boolean applyExistingWorkbook(Workbook workbook) {
        if (workbook.getNumberOfSheets() == 0) {
            return false;
        }
        Sheet sheet = workbook.getSheetAt(0);
        String printArea = workbook.getPrintArea(0);
        if (printArea == null || printArea.trim().isEmpty()) {
            CellRangeAddress range = findContentRange(sheet);
            if (range == null) {
                return false;
            }
            workbook.setPrintArea(0, range.getFirstColumn(), range.getLastColumn(),
                    range.getFirstRow(), range.getLastRow());
            printArea = workbook.getPrintArea(0);
        }
        short scale = 100;
        for (AreaReference area : AreaReference.generateContiguous(workbook.getSpreadsheetVersion(), printArea)) {
            scale = (short) Math.min(scale,
                    calculateScale(sheet, area.getFirstCell().getCol(), area.getLastCell().getCol()));
        }
        applyPrintSettings(sheet, scale);
        return true;
    }

    public static void normalizeRevisionFile(File file) throws IOException {
        Path replacement = Files.createTempFile(file.toPath().getParent(), "soil-print-", ".tmp");
        try {
            try (InputStream input = Files.newInputStream(file.toPath());
                 Workbook workbook = WorkbookFactory.create(input)) {
                if (!applyExistingWorkbook(workbook)) {
                    return;
                }
                try (OutputStream output = Files.newOutputStream(replacement)) {
                    workbook.write(output);
                }
            }
            if (file.toPath().getFileSystem().supportedFileAttributeViews().contains("posix")) {
                Files.setPosixFilePermissions(replacement, Files.getPosixFilePermissions(file.toPath()));
            }
            Files.move(replacement, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(replacement);
        }
    }

    private static void applyPrintSettings(Sheet sheet, short scale) {
        // Fit-to-page can ignore the generator's manual row breaks. Persist a percentage instead.
        sheet.setFitToPage(false);
        if (sheet instanceof XSSFSheet) {
            CTPageSetup pageSetup = ((XSSFSheet) sheet).getCTWorksheet().getPageSetup();
            if (pageSetup.isSetFitToWidth()) {
                pageSetup.unsetFitToWidth();
            }
            if (pageSetup.isSetFitToHeight()) {
                pageSetup.unsetFitToHeight();
            }
        } else {
            sheet.getPrintSetup().setFitWidth((short) 0);
            sheet.getPrintSetup().setFitHeight((short) 0);
        }
        sheet.getPrintSetup().setScale(scale);
        for (int columnBreak : sheet.getColumnBreaks()) {
            sheet.removeColumnBreak(columnBreak);
        }

        if (!(sheet instanceof XSSFSheet)) {
            return;
        }
        XSSFSheet xssfSheet = (XSSFSheet) sheet;
        CTSheetViews views = xssfSheet.getCTWorksheet().isSetSheetViews()
                ? xssfSheet.getCTWorksheet().getSheetViews() : xssfSheet.getCTWorksheet().addNewSheetViews();
        if (views.sizeOfSheetViewArray() == 0) {
            views.addNewSheetView().setWorkbookViewId(0);
        }
        for (CTSheetView view : views.getSheetViewList()) {
            // POI 4.1.2's reduced schemas omit STSheetViewType; keep the change on the XML element.
            ((Element) view.getDomNode()).setAttribute("view", "pageBreakPreview");
            view.setTopLeftCell("A1");
        }
        sheet.setActiveCell(new CellAddress("A1"));
    }

    static short calculateScale(Sheet sheet, int lastPrintColumn) {
        return calculateScale(sheet, 0, lastPrintColumn);
    }

    private static short calculateScale(Sheet sheet, int firstPrintColumn, int lastPrintColumn) {
        if (firstPrintColumn < 0 || lastPrintColumn < firstPrintColumn
                || lastPrintColumn >= sheet.getWorkbook().getSpreadsheetVersion().getMaxColumns()) {
            throw new IllegalArgumentException("Invalid soil result print columns");
        }
        double printablePixels = (paperWidthInches(sheet.getPrintSetup())
                - sheet.getMargin(Sheet.LeftMargin) - sheet.getMargin(Sheet.RightMargin)) * PIXELS_PER_INCH;
        double digitWidth = maximumDigitWidth(sheet.getWorkbook().getFontAt(0));
        double contentPixels = 0;
        for (int col = firstPrintColumn; col <= lastPrintColumn; col++) {
            if (!sheet.isColumnHidden(col)) {
                // OOXML column widths already include padding; do not add it a second time.
                contentPixels += Math.floor((sheet.getColumnWidth(col) + Math.floor(128.0 / digitWidth))
                        / 256.0 * digitWidth);
            }
        }
        if (printablePixels <= 0 || contentPixels <= 0) {
            throw new IllegalArgumentException("Soil result print width must be positive");
        }
        int scale = (int) Math.floor(printablePixels / contentPixels * 100);
        if (scale < 10) {
            throw new IllegalArgumentException("Soil result columns exceed the minimum Excel print scale");
        }
        // Like fit-all-columns, shrink when necessary without enlarging an already fitting report.
        return (short) Math.min(100, scale);
    }

    private static CellRangeAddress findContentRange(Sheet sheet) {
        int firstRow = Integer.MAX_VALUE, firstCol = Integer.MAX_VALUE, lastRow = -1, lastCol = -1;
        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.BLANK || (cell.getCellType() == CellType.STRING
                        && cell.getStringCellValue().trim().isEmpty())) {
                    continue;
                }
                firstRow = Math.min(firstRow, row.getRowNum());
                lastRow = Math.max(lastRow, row.getRowNum());
                firstCol = Math.min(firstCol, cell.getColumnIndex());
                lastCol = Math.max(lastCol, cell.getColumnIndex());
            }
        }
        if (lastRow < 0) {
            return null;
        }
        for (CellRangeAddress merged : sheet.getMergedRegions()) {
            if (merged.getFirstRow() <= lastRow && merged.getLastRow() >= firstRow
                    && merged.getFirstColumn() <= lastCol && merged.getLastColumn() >= firstCol) {
                firstRow = Math.min(firstRow, merged.getFirstRow());
                lastRow = Math.max(lastRow, merged.getLastRow());
                firstCol = Math.min(firstCol, merged.getFirstColumn());
                lastCol = Math.max(lastCol, merged.getLastColumn());
            }
        }
        return new CellRangeAddress(firstRow, lastRow, firstCol, lastCol);
    }

    private static double maximumDigitWidth(Font font) {
        int style = (font.getBold() ? java.awt.Font.BOLD : java.awt.Font.PLAIN)
                | (font.getItalic() ? java.awt.Font.ITALIC : java.awt.Font.PLAIN);
        java.awt.Font renderFont = new java.awt.Font(font.getFontName(), style, 1)
                .deriveFont(font.getFontHeight() / 20.0F);
        double maxWidth = 0;
        for (char digit = '0'; digit <= '9'; digit++) {
            maxWidth = Math.max(maxWidth, new TextLayout(String.valueOf(digit), renderFont, FONT_CONTEXT).getAdvance());
        }
        // Measure at the original point size before converting, avoiding screen font-size rounding.
        return Math.max(1, maxWidth * PIXELS_PER_INCH / POINTS_PER_INCH);
    }

    private static double paperWidthInches(PrintSetup setup) {
        double width;
        double height;
        switch (setup.getPaperSize()) {
            case PrintSetup.A3_PAPERSIZE:
                width = 297 / MM_PER_INCH;
                height = 420 / MM_PER_INCH;
                break;
            case PrintSetup.A4_PAPERSIZE:
                width = 210 / MM_PER_INCH;
                height = 297 / MM_PER_INCH;
                break;
            case PrintSetup.LETTER_PAPERSIZE:
                width = 8.5;
                height = 11;
                break;
            default:
                throw new IllegalArgumentException("Unsupported soil result paper size: " + setup.getPaperSize());
        }
        return setup.getLandscape() ? height : width;
    }
}
