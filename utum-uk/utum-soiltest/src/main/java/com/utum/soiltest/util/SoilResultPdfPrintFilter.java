package com.utum.soiltest.util;

import com.sun.star.beans.XPropertySet;
import com.sun.star.container.XIndexAccess;
import com.sun.star.container.XNameAccess;
import com.sun.star.lang.XComponent;
import com.sun.star.sheet.XPrintAreas;
import com.sun.star.sheet.XSpreadsheetDocument;
import com.sun.star.style.XStyleFamiliesSupplier;
import com.sun.star.table.CellRangeAddress;
import com.sun.star.table.XColumnRowRange;
import com.sun.star.uno.UnoRuntime;
import org.jodconverter.core.office.OfficeContext;
import org.jodconverter.local.filter.Filter;
import org.jodconverter.local.filter.FilterChain;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Freeze a one-page-wide percentage using LibreOffice's actual imported column widths. */
public final class SoilResultPdfPrintFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(SoilResultPdfPrintFilter.class);

    @Override
    public void doFilter(OfficeContext context, XComponent document, FilterChain chain) throws Exception {
        XSpreadsheetDocument spreadsheet = UnoRuntime.queryInterface(XSpreadsheetDocument.class, document);
        XStyleFamiliesSupplier styles = UnoRuntime.queryInterface(XStyleFamiliesSupplier.class, document);
        XNameAccess pageStyles = UnoRuntime.queryInterface(XNameAccess.class,
                styles.getStyleFamilies().getByName("PageStyles"));
        XIndexAccess sheets = UnoRuntime.queryInterface(XIndexAccess.class, spreadsheet.getSheets());
        for (int index = 0; index < sheets.getCount(); index++) {
            Object sheet = sheets.getByIndex(index);
            XPropertySet properties = UnoRuntime.queryInterface(XPropertySet.class, sheet);
            CellRangeAddress[] areas = UnoRuntime.queryInterface(XPrintAreas.class, sheet).getPrintAreas();
            if (areas.length == 0 || !Boolean.TRUE.equals(properties.getPropertyValue("IsVisible"))) {
                continue;
            }
            XPropertySet pageStyle = UnoRuntime.queryInterface(XPropertySet.class,
                    pageStyles.getByName((String) properties.getPropertyValue("PageStyle")));
            double available = number(pageStyle, "Width") - number(pageStyle, "LeftMargin")
                    - number(pageStyle, "RightMargin");
            XIndexAccess columns = UnoRuntime.queryInterface(XColumnRowRange.class, sheet).getColumns();
            double maxWidth = 0;
            for (CellRangeAddress area : areas) {
                double width = 0;
                for (int col = area.StartColumn; col <= area.EndColumn; col++) {
                    XPropertySet column = UnoRuntime.queryInterface(XPropertySet.class, columns.getByIndex(col));
                    if (Boolean.TRUE.equals(column.getPropertyValue("IsVisible"))) {
                        width += number(column, "Width");
                    }
                }
                maxWidth = Math.max(maxWidth, width);
            }
            if (available <= 0 || maxWidth <= 0) {
                throw new IllegalArgumentException("Invalid soil result PDF print width");
            }
            // Reserve one point for the outer table border and the renderer's width rounding.
            int scale = (int) Math.floor((available - 2540.0 / 72) / maxWidth * 100);
            if (scale < 10) {
                throw new IllegalArgumentException("Soil result PDF columns exceed the minimum print scale");
            }
            scale = Math.min(100, scale);
            int currentScale = (int) number(pageStyle, "PageScale");
            if (currentScale >= 10) {
                scale = Math.min(scale, currentScale);
            }
            // A fixed percentage retains manual vertical breaks; ScaleToPagesX does not.
            pageStyle.setPropertyValue("ScaleToPages", (short) 0);
            pageStyle.setPropertyValue("ScaleToPagesX", (short) 0);
            pageStyle.setPropertyValue("ScaleToPagesY", (short) 0);
            pageStyle.setPropertyValue("PageScale", (short) scale);
            log.info("土工成果PDF打印缩放校正: sheet={}, width={}, printableWidth={}, scale={}%",
                    index, maxWidth, available, scale);
        }
        chain.doFilter(context, document);
    }

    private static double number(XPropertySet properties, String name) throws Exception {
        return ((Number) properties.getPropertyValue(name)).doubleValue();
    }
}
