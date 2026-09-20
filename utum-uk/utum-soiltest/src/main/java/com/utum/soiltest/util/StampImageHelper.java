package com.utum.soiltest.util;

import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFPicture;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFPicture;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * 签章图片工具类
 * 
 * 功能：
 * 1. 统一管理签章图片添加逻辑
 * 2. 通过手动计算保持图片原始纵横比（不依赖POI的resize方法）
 * 3. 支持XLSX(XSSF)和XLS(HSSF)两种格式
 * 
 * 签章图片信息：
 * - MA章: 948×678 像素, 纵横比 1.40 (横向椭圆)
 * - 检验检测专用章: 1003×924 像素, 纵横比 1.09 (近似圆形)
 * 
 * 注意: POI的Picture.resize()在HSSF格式下有已知问题，
 * 因此本类使用手动计算锚点的方式来保持纵横比。
 * 
 * @author gemini
 * @date 2026-02-07
 */
public class StampImageHelper {
    
    private static final Logger log = LoggerFactory.getLogger(StampImageHelper.class);
    
    /** MA章图片路径 */
    private static final String MA_STAMP_PATH = "template/MA章.png";
    
    /** 检验检测专用章图片路径 */
    private static final String INSPECTION_STAMP_PATH = "template/检验检测专用章.png";
    
    /** 默认目标高度（像素）- MA章 */
    private static final int DEFAULT_MA_HEIGHT_PX = 100;
    
    /** 默认目标高度（像素）- 检验检测专用章（稍大一些） */
    private static final int DEFAULT_INSPECTION_HEIGHT_PX = 120;
    
    /**
     * 添加签章图片到XLSX格式工作表
     * 
     * @param workbook XLSX工作簿
     * @param sheet 工作表
     * @param maCol MA章起始列（0-indexed）
     * @param maRow MA章起始行（0-indexed）
     * @param inspectionCol 检验检测章起始列（0-indexed）
     * @param inspectionRow 检验检测章起始行（0-indexed）
     */
    public static void addStampImagesXSSF(XSSFWorkbook workbook, Sheet sheet,
                                          int maCol, int maRow, 
                                          int inspectionCol, int inspectionRow) {
        addStampImagesXSSF(workbook, sheet, maCol, maRow, inspectionCol, inspectionRow,
                DEFAULT_MA_HEIGHT_PX, DEFAULT_INSPECTION_HEIGHT_PX);
    }
    
    /**
     * 添加签章图片到XLSX格式工作表（自定义目标高度）
     * 
     * @param workbook XLSX工作簿
     * @param sheet 工作表
     * @param maCol MA章起始列（0-indexed）
     * @param maRow MA章起始行（0-indexed）
     * @param inspectionCol 检验检测章起始列（0-indexed）
     * @param inspectionRow 检验检测章起始行（0-indexed）
     * @param maTargetHeight MA章目标高度（像素）
     * @param inspectionTargetHeight 检验检测章目标高度（像素）
     */
    public static void addStampImagesXSSF(XSSFWorkbook workbook, Sheet sheet,
                                          int maCol, int maRow,
                                          int inspectionCol, int inspectionRow,
                                          int maTargetHeight, int inspectionTargetHeight) {
        addStampImagesXSSF(workbook, sheet, (double) maCol, maRow, (double) inspectionCol, inspectionRow,
                maTargetHeight, inspectionTargetHeight);
    }

    /**
     * 添加签章图片到XLSX格式工作表（支持列内偏移）
     *
     * @param workbook XLSX工作簿
     * @param sheet 工作表
     * @param maColFloat MA章起始列（0-indexed，支持小数偏移）
     * @param maRow MA章起始行（0-indexed）
     * @param inspectionColFloat 检验检测章起始列（0-indexed，支持小数偏移）
     * @param inspectionRow 检验检测章起始行（0-indexed）
     * @param maTargetHeight MA章目标高度（像素）
     * @param inspectionTargetHeight 检验检测章目标高度（像素）
     */
    public static void addStampImagesXSSF(XSSFWorkbook workbook, Sheet sheet,
                                          double maColFloat, int maRow,
                                          double inspectionColFloat, int inspectionRow,
                                          int maTargetHeight, int inspectionTargetHeight) {
        try {
            // 加载图片
            byte[] maBytes = loadImageBytes(MA_STAMP_PATH);
            byte[] inspectionBytes = loadImageBytes(INSPECTION_STAMP_PATH);
            
            // 获取图片原始尺寸
            int[] maDimensions = getImageDimensions(maBytes);
            int[] inspectionDimensions = getImageDimensions(inspectionBytes);
            
            // 计算保持纵横比的宽度
            int maWidth = (int) (maDimensions[0] * ((double) maTargetHeight / maDimensions[1]));
            int inspectionWidth = (int) (inspectionDimensions[0] * ((double) inspectionTargetHeight / inspectionDimensions[1]));
            
            addStampImagesXSSF(workbook, sheet, maColFloat, maRow, inspectionColFloat, inspectionRow,
                    maWidth, maTargetHeight, inspectionWidth, inspectionTargetHeight);
        } catch (Exception e) {
            log.error("添加XLSX签章图片计算宽度失败", e);
        }
    }

    /**
     * 添加签章图片到XLSX格式工作表（支持完全自定义尺寸）
     */
    public static void addStampImagesXSSF(XSSFWorkbook workbook, Sheet sheet,
                                          double maColFloat, int maRow,
                                          double inspectionColFloat, int inspectionRow,
                                          int maTargetWidth, int maTargetHeight,
                                          int inspectionTargetWidth, int inspectionTargetHeight) {
        try {
            // 加载图片
            byte[] maBytes = loadImageBytes(MA_STAMP_PATH);
            byte[] inspectionBytes = loadImageBytes(INSPECTION_STAMP_PATH);
            
            // 添加图片到工作簿
            int maPictureIdx = workbook.addPicture(maBytes, Workbook.PICTURE_TYPE_PNG);
            int inspectionPictureIdx = workbook.addPicture(inspectionBytes, Workbook.PICTURE_TYPE_PNG);
            
            // 创建绘图工具
            XSSFDrawing drawing = (XSSFDrawing) sheet.createDrawingPatriarch();
            
            // MA章：使用EMU单位设置精确尺寸
            int maCol = (int) maColFloat;
            double maColOffset = maColFloat - maCol;
            XSSFClientAnchor maAnchor = createXSSFAnchorWithSizeAndOffset(sheet, maCol, maRow,
                    maTargetWidth, maTargetHeight, maColOffset);
            drawing.createPicture(maAnchor, maPictureIdx);
            
            // 检验检测专用章
            int inspectionCol = (int) inspectionColFloat;
            double inspectionColOffset = inspectionColFloat - inspectionCol;
            XSSFClientAnchor inspectionAnchor = createXSSFAnchorWithSizeAndOffset(sheet, inspectionCol, inspectionRow,
                    inspectionTargetWidth, inspectionTargetHeight, inspectionColOffset);
            drawing.createPicture(inspectionAnchor, inspectionPictureIdx);
            
            log.info("XLSX签章图片添加成功，MA章{}x{}px位置({}, {})，检验章{}x{}px位置({}, {})",
                    maTargetWidth, maTargetHeight, maColFloat, maRow,
                    inspectionTargetWidth, inspectionTargetHeight, inspectionColFloat, inspectionRow);
        } catch (Exception e) {
            log.error("添加XLSX签章图片失败", e);
        }
    }
    
    /**
     * 添加签章图片到XLS格式工作表
     * 
     * @param workbook XLS工作簿
     * @param sheet 工作表
     * @param maCol MA章起始列（0-indexed）
     * @param maRow MA章起始行（0-indexed）
     * @param inspectionCol 检验检测章起始列（0-indexed）
     * @param inspectionRow 检验检测章起始行（0-indexed）
     */
    public static void addStampImagesHSSF(HSSFWorkbook workbook, Sheet sheet,
                                          int maCol, int maRow,
                                          int inspectionCol, int inspectionRow) {
        addStampImagesHSSF(workbook, sheet, maCol, maRow, inspectionCol, inspectionRow,
                DEFAULT_MA_HEIGHT_PX, DEFAULT_INSPECTION_HEIGHT_PX);
    }
    
    /**
     * 添加签章图片到XLS格式工作表（自定义目标高度）
     * 
     * @param workbook XLS工作簿
     * @param sheet 工作表
     * @param maCol MA章起始列（0-indexed）
     * @param maRow MA章起始行（0-indexed）
     * @param inspectionCol 检验检测章起始列（0-indexed）
     * @param inspectionRow 检验检测章起始行（0-indexed）
     * @param maTargetHeight MA章目标高度（像素）
     * @param inspectionTargetHeight 检验检测章目标高度（像素）
     */
    public static void addStampImagesHSSF(HSSFWorkbook workbook, Sheet sheet,
                                          int maCol, int maRow,
                                          int inspectionCol, int inspectionRow,
                                          int maTargetHeight, int inspectionTargetHeight) {
        try {
            // 加载图片
            byte[] maBytes = loadImageBytes(MA_STAMP_PATH);
            byte[] inspectionBytes = loadImageBytes(INSPECTION_STAMP_PATH);
            
            // 获取图片原始尺寸
            int[] maDimensions = getImageDimensions(maBytes);
            int[] inspectionDimensions = getImageDimensions(inspectionBytes);
            
            // 计算保持纵横比的宽度
            int maWidth = (int) (maDimensions[0] * ((double) maTargetHeight / maDimensions[1]));
            int inspectionWidth = (int) (inspectionDimensions[0] * ((double) inspectionTargetHeight / inspectionDimensions[1]));
            
            // 添加图片到工作簿
            int maPictureIdx = workbook.addPicture(maBytes, Workbook.PICTURE_TYPE_PNG);
            int inspectionPictureIdx = workbook.addPicture(inspectionBytes, Workbook.PICTURE_TYPE_PNG);
            
            // 创建绘图工具
            HSSFPatriarch patriarch = (HSSFPatriarch) sheet.createDrawingPatriarch();
            
            // MA章：使用正确计算的锚点
            HSSFClientAnchor maAnchor = createHSSFAnchorWithSize(sheet, maCol, maRow, maWidth, maTargetHeight);
            patriarch.createPicture(maAnchor, maPictureIdx);
            
            // 检验检测专用章
            HSSFClientAnchor inspectionAnchor = createHSSFAnchorWithSize(sheet, inspectionCol, inspectionRow, inspectionWidth, inspectionTargetHeight);
            patriarch.createPicture(inspectionAnchor, inspectionPictureIdx);
            
            log.info("XLS签章图片添加成功，MA章{}x{}px位置({}, {})，检验章{}x{}px位置({}, {})",
                    maWidth, maTargetHeight, maCol, maRow,
                    inspectionWidth, inspectionTargetHeight, inspectionCol, inspectionRow);
        } catch (Exception e) {
            log.error("添加XLS签章图片失败", e);
        }
    }
    
    /**
     * 添加签章图片到XLS格式工作表（支持浮点数列位置）
     * 例如：inspectionColFloat=3.5 表示从D列的中间位置开始
     * 
     * @param workbook XLS工作簿
     * @param sheet 工作表
     * @param maCol MA章起始列（0-indexed）
     * @param maRow MA章起始行（0-indexed）
     * @param inspectionColFloat 检验检测章起始列（0-indexed，支持小数，如3.5表示D列中间）
     * @param inspectionRow 检验检测章起始行（0-indexed）
     * @param maTargetHeight MA章目标高度（像素）
     * @param inspectionTargetHeight 检验检测章目标高度（像素）
     */
    public static void addStampImagesHSSF(HSSFWorkbook workbook, Sheet sheet,
                                          int maCol, int maRow,
                                          double inspectionColFloat, int inspectionRow,
                                          int maTargetHeight, int inspectionTargetHeight) {
        try {
            // 加载图片
            byte[] maBytes = loadImageBytes(MA_STAMP_PATH);
            byte[] inspectionBytes = loadImageBytes(INSPECTION_STAMP_PATH);
            
            // 获取图片原始尺寸
            int[] maDimensions = getImageDimensions(maBytes);
            int[] inspectionDimensions = getImageDimensions(inspectionBytes);
            
            // 计算保持纵横比的宽度
            int maWidth = (int) (maDimensions[0] * ((double) maTargetHeight / maDimensions[1]));
            int inspectionWidth = (int) (inspectionDimensions[0] * ((double) inspectionTargetHeight / inspectionDimensions[1]));
            
            // 添加图片到工作簿
            int maPictureIdx = workbook.addPicture(maBytes, Workbook.PICTURE_TYPE_PNG);
            int inspectionPictureIdx = workbook.addPicture(inspectionBytes, Workbook.PICTURE_TYPE_PNG);
            
            // 创建绘图工具
            HSSFPatriarch patriarch = (HSSFPatriarch) sheet.createDrawingPatriarch();
            
            // MA章：使用正确计算的锚点
            HSSFClientAnchor maAnchor = createHSSFAnchorWithSize(sheet, maCol, maRow, maWidth, maTargetHeight);
            patriarch.createPicture(maAnchor, maPictureIdx);
            
            // 检验检测专用章：使用带偏移的锚点
            int inspectionCol = (int) inspectionColFloat;
            double colOffset = inspectionColFloat - inspectionCol;  // 列内偏移比例 (0.0-1.0)
            HSSFClientAnchor inspectionAnchor = createHSSFAnchorWithSizeAndOffset(sheet, inspectionCol, inspectionRow, inspectionWidth, inspectionTargetHeight, colOffset);
            patriarch.createPicture(inspectionAnchor, inspectionPictureIdx);
            
            log.info("XLS签章图片添加成功(带偏移)，MA章{}x{}px位置({}, {})，检验章{}x{}px位置({}, {})",
                    maWidth, maTargetHeight, maCol, maRow,
                    inspectionWidth, inspectionTargetHeight, inspectionColFloat, inspectionRow);
        } catch (Exception e) {
            log.error("添加XLS签章图片失败", e);
        }
    }
    
    /**
     * 创建XSSF格式的锚点，指定精确的像素尺寸
     */
    private static XSSFClientAnchor createXSSFAnchorWithSize(Sheet sheet, int col, int row, int widthPx, int heightPx) {
        return createXSSFAnchorWithSizeAndOffset(sheet, col, row, widthPx, heightPx, 0);
    }

    /**
     * 创建XSSF格式的锚点，支持列内偏移
     */
    private static XSSFClientAnchor createXSSFAnchorWithSizeAndOffset(Sheet sheet, int col, int row, int widthPx, int heightPx, double colOffset) {
        // 将像素转换为EMU (English Metric Units)
        int widthEmu = Units.pixelToEMU(widthPx);
        int heightEmu = Units.pixelToEMU(heightPx);
        
        // 计算图片跨越的列数和行数
        int col2 = col;
        int row2 = row;
        int colWidth = getColumnWidthEmu(sheet, col);
        int dx1 = (int) (colWidth * Math.max(0, Math.min(colOffset, 0.99)));
        int dy1 = 0;
        int dx2 = dx1;
        int dy2 = 0;
        
        // 计算列偏移
        int remainingWidth = widthEmu;
        int firstColRemainingWidth = colWidth - dx1;
        if (remainingWidth <= firstColRemainingWidth) {
            dx2 = dx1 + remainingWidth;
        } else {
            remainingWidth -= firstColRemainingWidth;
            col2++;
            while (remainingWidth > 0) {
                int currentColWidth = getColumnWidthEmu(sheet, col2);
                if (remainingWidth <= currentColWidth) {
                    dx2 = remainingWidth;
                    break;
                }
                remainingWidth -= currentColWidth;
                col2++;
            }
            if (remainingWidth == 0) {
                dx2 = 0;
            }
        }
        
        // 计算行偏移
        int remainingHeight = heightEmu;
        int firstRowAvailableHeight = getRowHeightEmu(sheet, row2) - dy1;
        if (remainingHeight <= firstRowAvailableHeight) {
            dy2 = dy1 + remainingHeight;
        } else {
            remainingHeight -= firstRowAvailableHeight;
            row2++;
            while (remainingHeight > 0) {
                int rowHeight = getRowHeightEmu(sheet, row2);
                if (remainingHeight <= rowHeight) {
                    dy2 = remainingHeight;
                    break;
                }
                remainingHeight -= rowHeight;
                row2++;
            }
        }

        XSSFClientAnchor anchor = new XSSFClientAnchor(dx1, dy1, dx2, dy2, col, row, col2, row2);
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
        return anchor;
    }

    /**
     * 创建HSSF格式的锚点，指定精确的像素尺寸
     *
     * HSSF的Dx/Dy单位说明：
     * - Dx: 相对于列宽的1024分之一
     * - Dy: 相对于行高的256分之一
     */
    private static HSSFClientAnchor createHSSFAnchorWithSize(Sheet sheet, int col, int row, int widthPx, int heightPx) {
        // 计算图片跨越的列数和行数
        int col2 = col;
        int row2 = row;
        int dx2 = 0;
        int dy2 = 0;
        
        // 计算列偏移（像素）
        double remainingWidth = widthPx;
        while (remainingWidth > 0) {
            double colWidthPx = getColumnWidthPixels(sheet, col2);
            if (remainingWidth <= colWidthPx) {
                // HSSF的dx单位是列宽的1024分之一
                dx2 = (int) (remainingWidth / colWidthPx * 1024);
                break;
            }
            remainingWidth -= colWidthPx;
            col2++;
        }
        
        // 计算行偏移（像素）
        double remainingHeight = heightPx;
        while (remainingHeight > 0) {
            double rowHeightPx = getRowHeightPixels(sheet, row2);
            if (remainingHeight <= rowHeightPx) {
                // HSSF的dy单位是行高的256分之一
                dy2 = (int) (remainingHeight / rowHeightPx * 256);
                break;
            }
            remainingHeight -= rowHeightPx;
            row2++;
        }
        
        HSSFClientAnchor anchor = new HSSFClientAnchor(0, 0, dx2, dy2, (short) col, row, (short) col2, row2);
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
        return anchor;
    }
    
    /**
     * 创建HSSF格式的锚点，支持列内偏移
     * 
     * @param sheet 工作表
     * @param col 起始列（0-indexed）
     * @param row 起始行（0-indexed）
     * @param widthPx 图片宽度（像素）
     * @param heightPx 图片高度（像素）
     * @param colOffset 列内偏移比例（0.0-1.0，0.5表示从列中间开始）
     */
    private static HSSFClientAnchor createHSSFAnchorWithSizeAndOffset(Sheet sheet, int col, int row, int widthPx, int heightPx, double colOffset) {
        // 计算起始列的偏移像素
        double colWidthPx = getColumnWidthPixels(sheet, col);
        double offsetPx = colWidthPx * colOffset;
        
        // 计算图片跨越的列数和行数
        int col2 = col;
        int row2 = row;
        int dx1 = (int) (colOffset * 1024);  // 起始列偏移
        int dx2 = 0;
        int dy2 = 0;
        
        // 计算列偏移（从偏移位置开始计算）
        double remainingWidth = widthPx;
        double firstColRemaining = colWidthPx - offsetPx;  // 第一列剩余宽度
        
        if (remainingWidth <= firstColRemaining) {
            dx2 = dx1 + (int) (remainingWidth / colWidthPx * 1024);
        } else {
            remainingWidth -= firstColRemaining;
            col2++;
            while (remainingWidth > 0) {
                double currentColWidth = getColumnWidthPixels(sheet, col2);
                if (remainingWidth <= currentColWidth) {
                    dx2 = (int) (remainingWidth / currentColWidth * 1024);
                    break;
                }
                remainingWidth -= currentColWidth;
                col2++;
            }
        }
        
        // 计算行偏移
        double remainingHeight = heightPx;
        while (remainingHeight > 0) {
            double rowHeightPx = getRowHeightPixels(sheet, row2);
            if (remainingHeight <= rowHeightPx) {
                dy2 = (int) (remainingHeight / rowHeightPx * 256);
                break;
            }
            remainingHeight -= rowHeightPx;
            row2++;
        }
        
        HSSFClientAnchor anchor = new HSSFClientAnchor(dx1, 0, dx2, dy2, (short) col, row, (short) col2, row2);
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
        return anchor;
    }
    
    /**
     * 获取列宽（EMU单位）
     */
    private static int getColumnWidthEmu(Sheet sheet, int col) {
        // 使用POI内置的像素宽度获取方法，避免由于字体差异导致的计算误差（如变形、变窄）
        float widthPx = sheet.getColumnWidthInPixels(col);
        return Units.pixelToEMU((int) widthPx);
    }
    
    /**
     * 获取行高（EMU单位）
     */
    private static int getRowHeightEmu(Sheet sheet, int row) {
        Row r = sheet.getRow(row);
        float heightPoints = (r != null) ? r.getHeightInPoints() : sheet.getDefaultRowHeightInPoints();
        // 1点 = 1/72英寸，1英寸 = 914400 EMU
        return (int) (heightPoints * Units.EMU_PER_POINT);
    }
    
    /**
     * 获取列宽（像素）
     */
    private static double getColumnWidthPixels(Sheet sheet, int col) {
        // 使用POI内置的像素宽度获取方法
        return sheet.getColumnWidthInPixels(col);
    }
    
    /**
     * 获取行高（像素）
     */
    private static double getRowHeightPixels(Sheet sheet, int row) {
        Row r = sheet.getRow(row);
        float heightPoints = (r != null) ? r.getHeightInPoints() : sheet.getDefaultRowHeightInPoints();
        // 1点 = 1/72英寸，屏幕DPI通常为96，所以1点约等于96/72像素
        return heightPoints * 96.0 / 72.0;
    }
    
    /**
     * 获取图片原始尺寸 [width, height]
     */
    private static int[] getImageDimensions(byte[] imageBytes) throws Exception {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes)) {
            BufferedImage image = ImageIO.read(bis);
            return new int[] { image.getWidth(), image.getHeight() };
        }
    }
    
    /**
     * 加载图片字节数据
     */
    private static byte[] loadImageBytes(String resourcePath) throws Exception {
        ClassPathResource resource = new ClassPathResource(resourcePath);
        try (InputStream is = resource.getInputStream()) {
            return IOUtils.toByteArray(is);
        }
    }
}

