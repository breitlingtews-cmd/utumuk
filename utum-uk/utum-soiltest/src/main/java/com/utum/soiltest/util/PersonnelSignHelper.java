package com.utum.soiltest.util;

import com.utum.common.config.UtumConfig;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * 人员电子签名图片工具类
 * 
 * 功能：
 * 1. 在Excel报表中添加人员电子签名图片
 * 2. 支持XLSX(XSSF)和XLS(HSSF)两种格式
 * 3. 保持签名图片原始尺寸
 * 
 * 签名图片路径格式: /profile/xxx.png
 * 实际存储路径: UtumConfig.getProfile() + /xxx.png
 * 
 * @author gemini
 * @date 2026-02-09
 */
public class PersonnelSignHelper {
    
    private static final Logger log = LoggerFactory.getLogger(PersonnelSignHelper.class);
    
    /**
     * 解析签名图片路径
     * 将数据库中存储的相对路径转换为实际文件路径
     * 
     * @param signPath 数据库中的签名路径（如 /profile/sign/xxx.png）
     * @return 实际文件路径，如果路径无效或文件不存在则返回null
     */
    public static String resolveSignPath(String signPath) {
        if (signPath == null || signPath.isEmpty()) {
            return null;
        }
        
        // 替换 /profile 前缀为实际路径
        String actualPath = UtumConfig.getProfile() + signPath.replace("/profile", "");
        
        // 验证文件是否存在
        File signFile = new File(actualPath);
        if (signFile.exists()) {
            return actualPath;
        }
        
        log.warn("签名图片不存在: {}", actualPath);
        return null;
    }
    
    /**
     * 默认签名图片高度（像素）
     */
    public static final int DEFAULT_SIGN_HEIGHT = 50;
    
    /**
     * 在XLSX格式工作表中添加签名图片（使用默认高度）
     * 
     * @param workbook XLSX工作簿
     * @param sheet 工作表
     * @param signPath 签名图片实际路径
     * @param col 列位置（0-indexed）
     * @param row 行位置（0-indexed）
     */
    public static void addSignImageXSSF(XSSFWorkbook workbook, Sheet sheet, 
                                        String signPath, int col, int row) {
        addSignImageXSSF(workbook, sheet, signPath, col, row, DEFAULT_SIGN_HEIGHT);
    }
    
    /**
     * 在XLSX格式工作表中添加签名图片（指定高度，保持宽高比）
     * 
     * @param workbook XLSX工作簿
     * @param sheet 工作表
     * @param signPath 签名图片实际路径
     * @param col 列位置（0-indexed）
     * @param row 行位置（0-indexed）
     * @param targetHeight 目标高度（像素），宽度将按比例计算
     */
    public static void addSignImageXSSF(XSSFWorkbook workbook, Sheet sheet, 
                                        String signPath, int col, int row, int targetHeight) {
        addSignImageXSSF(workbook, sheet, signPath, col, row, targetHeight, 0);
    }
    
    /**
     * 在XLSX格式工作表中添加签名图片（指定高度和水平偏移，保持宽高比）
     * 
     * @param workbook XLSX工作簿
     * @param sheet 工作表
     * @param signPath 签名图片实际路径
     * @param col 列位置（0-indexed）
     * @param row 行位置（0-indexed）
     * @param targetHeight 目标高度（像素），宽度将按比例计算
     * @param offsetXPercent 水平偏移百分比（0-100），用于将图片放在文字后面
     */
    public static void addSignImageXSSF(XSSFWorkbook workbook, Sheet sheet, 
                                        String signPath, int col, int row, int targetHeight, int offsetXPercent) {
        addSignImageXSSF(workbook, sheet, signPath, col, row, targetHeight, offsetXPercent, 0);
    }
    
    /**
     * 在XLSX格式工作表中添加签名图片（指定高度和XY偏移，保持宽高比）
     * 
     * @param workbook XLSX工作簿
     * @param sheet 工作表
     * @param signPath 签名图片实际路径
     * @param col 列位置（0-indexed）
     * @param row 行位置（0-indexed）
     * @param targetHeight 目标高度（像素），宽度将按比例计算
     * @param offsetXPercent 水平偏移百分比（0-100），用于将图片放在文字后面
     * @param offsetYPercent 垂直偏移百分比（0-100），用于调整图片垂直位置
     */
    public static void addSignImageXSSF(XSSFWorkbook workbook, Sheet sheet, 
                                        String signPath, int col, int row, int targetHeight, int offsetXPercent, int offsetYPercent) {
        if (signPath == null) {
            return;
        }
        
        try {
            // 读取签名图片
            File signFile = new File(signPath);
            if (!signFile.exists()) {
                log.warn("签名图片不存在: {}", signPath);
                return;
            }
            
            byte[] imageBytes = readFileBytes(signFile);
            if (imageBytes == null) {
                return;
            }
            
            // 获取图片原始尺寸
            int[] dimensions = getImageDimensions(signFile);
            if (dimensions == null) {
                return;
            }
            int originalWidth = dimensions[0];
            int originalHeight = dimensions[1];
            
            // 计算保持比例的目标尺寸
            int targetWidth;
            int finalHeight;
            if (originalHeight > 0) {
                double ratio = (double) originalWidth / originalHeight;
                finalHeight = targetHeight;
                targetWidth = (int) (targetHeight * ratio);
            } else {
                targetWidth = originalWidth;
                finalHeight = originalHeight;
            }
            
            // 添加图片到工作簿
            int pictureIdx = workbook.addPicture(imageBytes, Workbook.PICTURE_TYPE_PNG);
            
            // 创建绘图工具
            XSSFDrawing drawing = (XSSFDrawing) sheet.createDrawingPatriarch();
            
            // 创建锚点（使用计算后的尺寸，带XY偏移）
            XSSFClientAnchor anchor = createXSSFAnchorWithSizeAndOffset(sheet, col, row, targetWidth, finalHeight, offsetXPercent, offsetYPercent);
            drawing.createPicture(anchor, pictureIdx);
            
            log.debug("XLSX签名添加成功: 原始{}x{}px -> 缩放后{}x{}px 位置({}, {}) X偏移{}% Y偏移{}%", 
                originalWidth, originalHeight, targetWidth, finalHeight, col, row, offsetXPercent, offsetYPercent);
        } catch (Exception e) {
            log.error("添加XLSX签名图片失败: {}", signPath, e);
        }
    }
    
    /**
     * 在XLS格式工作表中添加签名图片（使用默认高度）
     * 
     * @param workbook XLS工作簿
     * @param sheet 工作表
     * @param signPath 签名图片实际路径
     * @param col 列位置（0-indexed）
     * @param row 行位置（0-indexed）
     */
    public static void addSignImageHSSF(HSSFWorkbook workbook, Sheet sheet, 
                                        String signPath, int col, int row) {
        addSignImageHSSF(workbook, sheet, signPath, col, row, DEFAULT_SIGN_HEIGHT);
    }
    
    /**
     * 在XLS格式工作表中添加签名图片（指定高度，保持宽高比）
     * 
     * @param workbook XLS工作簿
     * @param sheet 工作表
     * @param signPath 签名图片实际路径
     * @param col 列位置（0-indexed）
     * @param row 行位置（0-indexed）
     * @param targetHeight 目标高度（像素），宽度将按比例计算
     */
    public static void addSignImageHSSF(HSSFWorkbook workbook, Sheet sheet, 
                                        String signPath, int col, int row, int targetHeight) {
        addSignImageHSSF(workbook, sheet, signPath, col, row, targetHeight, 0);
    }
    
    /**
     * 在XLS格式工作表中添加签名图片（指定高度和水平偏移，保持宽高比）
     * 
     * @param workbook XLS工作簿
     * @param sheet 工作表
     * @param signPath 签名图片实际路径
     * @param col 列位置（0-indexed）
     * @param row 行位置（0-indexed）
     * @param targetHeight 目标高度（像素），宽度将按比例计算
     * @param offsetXPercent 水平偏移百分比（0-100），用于将图片放在文字后面
     */
    public static void addSignImageHSSF(HSSFWorkbook workbook, Sheet sheet, 
                                        String signPath, int col, int row, int targetHeight, int offsetXPercent) {
        addSignImageHSSF(workbook, sheet, signPath, col, row, targetHeight, offsetXPercent, 0);
    }
    
    /**
     * 在XLS格式工作表中添加签名图片（指定高度和XY偏移，保持宽高比）
     * 
     * @param workbook XLS工作簿
     * @param sheet 工作表
     * @param signPath 签名图片实际路径
     * @param col 列位置（0-indexed）
     * @param row 行位置（0-indexed）
     * @param targetHeight 目标高度（像素），宽度将按比例计算
     * @param offsetXPercent 水平偏移百分比（0-100），用于将图片放在文字后面
     * @param offsetYPercent 垂直偏移百分比（0-100），用于调整图片垂直位置
     */
    public static void addSignImageHSSF(HSSFWorkbook workbook, Sheet sheet, 
                                        String signPath, int col, int row, int targetHeight, int offsetXPercent, int offsetYPercent) {
        if (signPath == null) {
            return;
        }
        
        try {
            // 读取签名图片
            File signFile = new File(signPath);
            if (!signFile.exists()) {
                log.warn("签名图片不存在: {}", signPath);
                return;
            }
            
            byte[] imageBytes = readFileBytes(signFile);
            if (imageBytes == null) {
                return;
            }
            
            // 获取图片原始尺寸
            int[] dimensions = getImageDimensions(signFile);
            if (dimensions == null) {
                return;
            }
            int originalWidth = dimensions[0];
            int originalHeight = dimensions[1];
            
            // 计算保持比例的目标尺寸
            int targetWidth;
            int finalHeight;
            if (originalHeight > 0) {
                double ratio = (double) originalWidth / originalHeight;
                finalHeight = targetHeight;
                targetWidth = (int) (targetHeight * ratio);
            } else {
                targetWidth = originalWidth;
                finalHeight = originalHeight;
            }
            
            // 添加图片到工作簿
            int pictureIdx = workbook.addPicture(imageBytes, Workbook.PICTURE_TYPE_PNG);
            
            // 创建绘图工具
            HSSFPatriarch patriarch = (HSSFPatriarch) sheet.createDrawingPatriarch();
            
            // 创建锚点（使用计算后的尺寸，带XY偏移）
            HSSFClientAnchor anchor = createHSSFAnchorWithSizeAndOffset(sheet, col, row, targetWidth, finalHeight, offsetXPercent, offsetYPercent);
            patriarch.createPicture(anchor, pictureIdx);
            
            log.debug("XLS签名添加成功: 原始{}x{}px -> 缩放后{}x{}px 位置({}, {}) X偏移{}% Y偏移{}%", 
                originalWidth, originalHeight, targetWidth, finalHeight, col, row, offsetXPercent, offsetYPercent);
        } catch (Exception e) {
            log.error("添加XLS签名图片失败: {}", signPath, e);
        }
    }
    
    /**
     * 创建XSSF格式的锚点
     */
    private static XSSFClientAnchor createXSSFAnchorWithSize(Sheet sheet, int col, int row, int widthPx, int heightPx) {
        // 将像素转换为EMU
        int widthEmu = org.apache.poi.util.Units.pixelToEMU(widthPx);
        int heightEmu = org.apache.poi.util.Units.pixelToEMU(heightPx);
        
        // 计算结束列和行
        int col2 = col;
        int row2 = row;
        int dx2 = 0;
        int dy2 = 0;
        
        // 计算列偏移
        int remainingWidth = widthEmu;
        while (remainingWidth > 0) {
            int colWidth = getColumnWidthEmu(sheet, col2);
            if (remainingWidth <= colWidth) {
                dx2 = remainingWidth;
                break;
            }
            remainingWidth -= colWidth;
            col2++;
        }
        
        // 计算行偏移
        int remainingHeight = heightEmu;
        while (remainingHeight > 0) {
            int rowHeight = getRowHeightEmu(sheet, row2);
            if (remainingHeight <= rowHeight) {
                dy2 = remainingHeight;
                break;
            }
            remainingHeight -= rowHeight;
            row2++;
        }
        
        XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, dx2, dy2, col, row, col2, row2);
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
        return anchor;
    }
    
    /**
     * 创建XSSF格式的锚点（带水平偏移）
     * @param offsetXPercent 水平偏移百分比（0-100)，相对于单元格宽度
     */
    private static XSSFClientAnchor createXSSFAnchorWithSizeAndOffset(Sheet sheet, int col, int row, int widthPx, int heightPx, int offsetXPercent) {
        return createXSSFAnchorWithSizeAndOffset(sheet, col, row, widthPx, heightPx, offsetXPercent, 0);
    }
    
    /**
     * 创建XSSF格式的锚点（带XY偏移）
     * @param offsetXPercent 水平偏移百分比（0-100)，相对于单元格宽度
     * @param offsetYPercent 垂直偏移百分比（0-100)，相对于单元格高度
     */
    private static XSSFClientAnchor createXSSFAnchorWithSizeAndOffset(Sheet sheet, int col, int row, int widthPx, int heightPx, int offsetXPercent, int offsetYPercent) {
        // 将像素转换为EMU
        int widthEmu = org.apache.poi.util.Units.pixelToEMU(widthPx);
        int heightEmu = org.apache.poi.util.Units.pixelToEMU(heightPx);
        
        // 计算偏移后的起始位置
        int startCol = col;
        int startRow = row;
        int dx1 = 0;
        int dy1 = 0;
        
        // 处理X偏移：正数向右，负数向左（跨列）
        if (offsetXPercent != 0) {
            int totalOffsetEmu = (int) (getColumnWidthEmu(sheet, col) * offsetXPercent / 100.0);
            if (totalOffsetEmu > 0) {
                // 向右偏移
                while (totalOffsetEmu > 0) {
                    int currentColWidth = getColumnWidthEmu(sheet, startCol);
                    if (totalOffsetEmu < currentColWidth) {
                        dx1 = totalOffsetEmu;
                        break;
                    }
                    totalOffsetEmu -= currentColWidth;
                    startCol++;
                }
            } else {
                // 向左偏移（负数）
                totalOffsetEmu = -totalOffsetEmu;  // 转为正数处理
                while (totalOffsetEmu > 0 && startCol > 0) {
                    startCol--;
                    int currentColWidth = getColumnWidthEmu(sheet, startCol);
                    if (totalOffsetEmu <= currentColWidth) {
                        dx1 = currentColWidth - totalOffsetEmu;
                        break;
                    }
                    totalOffsetEmu -= currentColWidth;
                }
            }
        }
        
        // 处理Y偏移：正数向下，负数向上（跨行）
        if (offsetYPercent != 0) {
            int totalOffsetEmu = (int) (getRowHeightEmu(sheet, row) * offsetYPercent / 100.0);
            if (totalOffsetEmu > 0) {
                // 向下偏移
                while (totalOffsetEmu > 0) {
                    int currentRowHeight = getRowHeightEmu(sheet, startRow);
                    if (totalOffsetEmu < currentRowHeight) {
                        dy1 = totalOffsetEmu;
                        break;
                    }
                    totalOffsetEmu -= currentRowHeight;
                    startRow++;
                }
            } else {
                // 向上偏移（负数）
                totalOffsetEmu = -totalOffsetEmu;  // 转为正数处理
                while (totalOffsetEmu > 0 && startRow > 0) {
                    startRow--;
                    int currentRowHeight = getRowHeightEmu(sheet, startRow);
                    if (totalOffsetEmu <= currentRowHeight) {
                        dy1 = currentRowHeight - totalOffsetEmu;
                        break;
                    }
                    totalOffsetEmu -= currentRowHeight;
                }
            }
        }
        
        // 从新的起始位置计算结束位置（基于图片大小）
        int endCol = startCol;
        int endRow = startRow;
        int dx2 = 0;
        int dy2 = 0;
        
        // 计算X方向结束位置
        int remainingWidth = widthEmu;
        int availableInFirstCol = getColumnWidthEmu(sheet, startCol) - dx1;
        
        if (remainingWidth <= availableInFirstCol) {
            dx2 = dx1 + remainingWidth;
        } else {
            remainingWidth -= availableInFirstCol;
            endCol++;
            while (remainingWidth > 0) {
                int colWidth = getColumnWidthEmu(sheet, endCol);
                if (remainingWidth <= colWidth) {
                    dx2 = remainingWidth;
                    break;
                }
                remainingWidth -= colWidth;
                endCol++;
            }
        }
        
        // 计算Y方向结束位置
        int remainingHeight = heightEmu;
        int availableInFirstRow = getRowHeightEmu(sheet, startRow) - dy1;
        
        if (remainingHeight <= availableInFirstRow) {
            dy2 = dy1 + remainingHeight;
        } else {
            remainingHeight -= availableInFirstRow;
            endRow++;
            while (remainingHeight > 0) {
                int rowHeight = getRowHeightEmu(sheet, endRow);
                if (remainingHeight <= rowHeight) {
                    dy2 = remainingHeight;
                    break;
                }
                remainingHeight -= rowHeight;
                endRow++;
            }
        }
        
        XSSFClientAnchor anchor = new XSSFClientAnchor(dx1, dy1, dx2, dy2, startCol, startRow, endCol, endRow);
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
        return anchor;
    }
    
    /**
     * 创建HSSF格式的锚点
     */
    private static HSSFClientAnchor createHSSFAnchorWithSize(Sheet sheet, int col, int row, int widthPx, int heightPx) {
        return createHSSFAnchorWithSizeAndOffset(sheet, col, row, widthPx, heightPx, 0);
    }
    
    /**
     * 创建HSSF格式的锚点（带水平偏移）
     * @param offsetXPercent 水平偏移百分比（0-100)，相对于单元格宽度
     */
    private static HSSFClientAnchor createHSSFAnchorWithSizeAndOffset(Sheet sheet, int col, int row, int widthPx, int heightPx, int offsetXPercent) {
        return createHSSFAnchorWithSizeAndOffset(sheet, col, row, widthPx, heightPx, offsetXPercent, 0);
    }
    
    /**
     * 创建HSSF格式的锚点（带XY偏移）
     * @param offsetXPercent 水平偏移百分比（0-100)，相对于单元格宽度
     * @param offsetYPercent 垂直偏移百分比（0-100)，相对于单元格高度
     */
    private static HSSFClientAnchor createHSSFAnchorWithSizeAndOffset(Sheet sheet, int col, int row, int widthPx, int heightPx, int offsetXPercent, int offsetYPercent) {
        // 计算偏移后的起始位置
        int startCol = col;
        int startRow = row;
        int dx1 = 0;
        int dy1 = 0;
        
        // 处理X偏移：正数向右，负数向左（跨列）
        if (offsetXPercent != 0) {
            double totalOffsetPx = getColumnWidthPixels(sheet, col) * offsetXPercent / 100.0;
            if (totalOffsetPx > 0) {
                // 向右偏移
                while (totalOffsetPx > 0) {
                    double currentColWidth = getColumnWidthPixels(sheet, startCol);
                    if (totalOffsetPx < currentColWidth) {
                        dx1 = (int) (totalOffsetPx / currentColWidth * 1024);
                        break;
                    }
                    totalOffsetPx -= currentColWidth;
                    startCol++;
                }
            } else {
                // 向左偏移（负数）
                totalOffsetPx = -totalOffsetPx;  // 转为正数处理
                while (totalOffsetPx > 0 && startCol > 0) {
                    startCol--;
                    double currentColWidth = getColumnWidthPixels(sheet, startCol);
                    if (totalOffsetPx <= currentColWidth) {
                        dx1 = (int) ((currentColWidth - totalOffsetPx) / currentColWidth * 1024);
                        break;
                    }
                    totalOffsetPx -= currentColWidth;
                }
            }
        }
        
        // 处理Y偏移：正数向下，负数向上（跨行）
        if (offsetYPercent != 0) {
            double totalOffsetPx = getRowHeightPixels(sheet, row) * offsetYPercent / 100.0;
            if (totalOffsetPx > 0) {
                // 向下偏移
                while (totalOffsetPx > 0) {
                    double currentRowHeight = getRowHeightPixels(sheet, startRow);
                    if (totalOffsetPx < currentRowHeight) {
                        dy1 = (int) (totalOffsetPx / currentRowHeight * 256);
                        break;
                    }
                    totalOffsetPx -= currentRowHeight;
                    startRow++;
                }
            } else {
                // 向上偏移（负数）
                totalOffsetPx = -totalOffsetPx;  // 转为正数处理
                while (totalOffsetPx > 0 && startRow > 0) {
                    startRow--;
                    double currentRowHeight = getRowHeightPixels(sheet, startRow);
                    if (totalOffsetPx <= currentRowHeight) {
                        dy1 = (int) ((currentRowHeight - totalOffsetPx) / currentRowHeight * 256);
                        break;
                    }
                    totalOffsetPx -= currentRowHeight;
                }
            }
        }
        
        // 从新的起始位置计算结束位置（基于图片大小）
        int endCol = startCol;
        int endRow = startRow;
        int dx2 = 0;
        int dy2 = 0;
        
        // 计算X方向结束位置
        double remainingWidth = widthPx;
        double startColWidth = getColumnWidthPixels(sheet, startCol);
        double dx1Px = dx1 / 1024.0 * startColWidth;
        double availableInFirstCol = startColWidth - dx1Px;
        
        if (remainingWidth <= availableInFirstCol) {
            dx2 = dx1 + (int) (remainingWidth / startColWidth * 1024);
        } else {
            remainingWidth -= availableInFirstCol;
            endCol++;
            while (remainingWidth > 0) {
                double colWidth = getColumnWidthPixels(sheet, endCol);
                if (remainingWidth <= colWidth) {
                    dx2 = (int) (remainingWidth / colWidth * 1024);
                    break;
                }
                remainingWidth -= colWidth;
                endCol++;
            }
        }
        
        // 计算Y方向结束位置
        double remainingHeight = heightPx;
        double startRowHeight = getRowHeightPixels(sheet, startRow);
        double dy1Px = dy1 / 256.0 * startRowHeight;
        double availableInFirstRow = startRowHeight - dy1Px;
        
        if (remainingHeight <= availableInFirstRow) {
            dy2 = dy1 + (int) (remainingHeight / startRowHeight * 256);
        } else {
            remainingHeight -= availableInFirstRow;
            endRow++;
            while (remainingHeight > 0) {
                double rowHeight = getRowHeightPixels(sheet, endRow);
                if (remainingHeight <= rowHeight) {
                    dy2 = (int) (remainingHeight / rowHeight * 256);
                    break;
                }
                remainingHeight -= rowHeight;
                endRow++;
            }
        }
        
        HSSFClientAnchor anchor = new HSSFClientAnchor(dx1, dy1, dx2, dy2, (short) startCol, startRow, (short) endCol, endRow);
        anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
        return anchor;
    }
    
    /**
     * 获取列宽（EMU单位）
     */
    private static int getColumnWidthEmu(Sheet sheet, int col) {
        int widthUnits = sheet.getColumnWidth(col);
        double widthPx = widthUnits / 256.0 * 8;
        return org.apache.poi.util.Units.pixelToEMU((int) widthPx);
    }
    
    /**
     * 获取行高（EMU单位）
     */
    private static int getRowHeightEmu(Sheet sheet, int row) {
        Row r = sheet.getRow(row);
        float heightPoints = (r != null) ? r.getHeightInPoints() : sheet.getDefaultRowHeightInPoints();
        return (int) (heightPoints * org.apache.poi.util.Units.EMU_PER_POINT);
    }
    
    /**
     * 获取列宽（像素）
     */
    private static double getColumnWidthPixels(Sheet sheet, int col) {
        int widthUnits = sheet.getColumnWidth(col);
        return widthUnits / 256.0 * 8;
    }
    
    /**
     * 获取行高（像素）
     */
    private static double getRowHeightPixels(Sheet sheet, int row) {
        Row r = sheet.getRow(row);
        float heightPoints = (r != null) ? r.getHeightInPoints() : sheet.getDefaultRowHeightInPoints();
        return heightPoints * 96.0 / 72.0;
    }
    
    /**
     * 获取图片尺寸
     */
    private static int[] getImageDimensions(File imageFile) {
        try {
            BufferedImage image = ImageIO.read(imageFile);
            if (image != null) {
                return new int[] { image.getWidth(), image.getHeight() };
            }
        } catch (IOException e) {
            log.error("读取图片尺寸失败: {}", imageFile.getPath(), e);
        }
        return null;
    }
    
    /**
     * 读取文件字节
     */
    private static byte[] readFileBytes(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] bytes = new byte[(int) file.length()];
            fis.read(bytes);
            return bytes;
        } catch (IOException e) {
            log.error("读取文件失败: {}", file.getPath(), e);
            return null;
        }
    }
}
