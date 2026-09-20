package com.utum.soiltest.util;

import com.utum.common.config.UtumConfig;
import com.utum.soiltest.config.PdfStampProperties;
import org.apache.commons.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.util.Matrix;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * PDF 电子签章工具类
 * 用于手动上传的 PDF 成果文件，在审批通过后为每页添加机构印章：
 *   - MA章（左上角）
 *   - 检验检测专用章（右上角）
 *
 * 与 StampImageHelper 中 Excel 报告的印章位置保持一致：MA章在左、检验检测专用章在右。
 */
public class PdfSignHelper {

    private static final Logger log = LoggerFactory.getLogger(PdfSignHelper.class);
    private static final String PAGE_MODE_ALL = "all";
    private static final boolean DEFAULT_MA_ENABLED = false;
    private static final boolean DEFAULT_INSPECTION_ENABLED = true;
    private static final Set<PosixFilePermission> PDF_OUTPUT_FILE_PERMISSIONS =
            PosixFilePermissions.fromString("rw-r--r--");

    /** classpath 中 MA章图片路径（与 StampImageHelper 一致） */
    private static final String MA_STAMP_PATH = "template/MA章.png";

    /** classpath 中检验检测专用章图片路径（与 StampImageHelper 一致） */
    private static final String INSPECTION_STAMP_PATH = "template/检验检测专用章.png";

    /** MA章目标高度（pt） */
    private static final float MA_HEIGHT = 60f;

    /** 检验检测专用章目标高度（pt） */
    private static final float INSPECTION_HEIGHT = 70f;

    /** MA章距页面顶部的距离（pt） */
    private static final float MA_MARGIN_TOP = 40f;

    /** MA章距页面左边的距离（pt） */
    private static final float MA_MARGIN_LEFT = 40f;

    /** 检验检测专用章距页面顶部的距离（pt） */
    private static final float INSPECTION_MARGIN_TOP = 40f;

    /** 检验检测专用章距页面右边的距离（pt） */
    private static final float INSPECTION_MARGIN_RIGHT = 40f;

    /**
     * 对指定 PDF 文件的每页添加 MA章（左上角）和检验检测专用章（右上角），生成新文件。
     *
     * @param sourcePdfProfilePath 原始 PDF 的 /profile 路径（如 /profile/upload/xxx.pdf）
     * @param outputSubPath        输出文件子路径（相对于 profile 目录，如 /soiltest/result/signed/xxx.pdf）
     * @return 输出文件的 /profile 路径，失败则返回原路径
     */
    public static String signPdf(String sourcePdfProfilePath, String outputSubPath) {
        if (sourcePdfProfilePath == null || sourcePdfProfilePath.isEmpty()) return sourcePdfProfilePath;

        // 默认只打印检验检测专用章，不打印MA/CMA章
        byte[] maBytes = null;
        byte[] inspectionBytes = null;
        try {
            if (DEFAULT_MA_ENABLED) {
                maBytes = loadClasspathBytes(MA_STAMP_PATH);
            }
            if (DEFAULT_INSPECTION_ENABLED) {
                inspectionBytes = loadClasspathBytes(INSPECTION_STAMP_PATH);
            }
        } catch (Exception e) {
            log.error("PDF签章：无法加载印章图片资源，跳过签章", e);
            return sourcePdfProfilePath;
        }

        String sourceRealPath = UtumConfig.getProfile() + sourcePdfProfilePath.replace("/profile", "");
        String outputRealPath = UtumConfig.getProfile() + outputSubPath;

        File sourceFile = new File(sourceRealPath);
        if (!sourceFile.exists()) {
            log.warn("PDF签章：原始文件不存在: {}", sourceRealPath);
            return sourcePdfProfilePath;
        }

        File outputFile = new File(outputRealPath);
        outputFile.getParentFile().mkdirs();

        try (PDDocument document = PDDocument.load(sourceFile)) {
            for (PDPage page : document.getPages()) {
                addStampsToPage(document, page, maBytes, inspectionBytes,
                        DEFAULT_MA_ENABLED, DEFAULT_INSPECTION_ENABLED);
            }
            document.save(outputFile);
            log.info("PDF签章完成: {} -> {}", sourceRealPath, outputRealPath);
            return "/profile" + outputSubPath;
        } catch (IOException e) {
            log.error("PDF签章失败: {}", sourceRealPath, e);
            return sourcePdfProfilePath;
        }
    }

    /**
     * 按配置在PDF上叠加机构签章，可直接覆盖原PDF文件。
     *
     * @param pdfFile  PDF文件
     * @param layout   签章布局
     * @param pageMode first只盖首页，all盖所有页
     * @return 是否签章成功
     */
    public static boolean signPdfFile(File pdfFile, PdfStampProperties.StampLayout layout, String pageMode) {
        return signPdfFile(pdfFile, layout, pageMode, 0.8f, 0f, 10f,
                DEFAULT_MA_ENABLED, DEFAULT_INSPECTION_ENABLED);
    }

    /**
     * 按配置在PDF上叠加机构签章，可直接覆盖原PDF文件。
     *
     * @param pdfFile  PDF文件
     * @param layout   签章布局
     * @param pageMode first只盖首页，all盖所有页
     * @param opacity  签章透明度，0-1
     * @return 是否签章成功
     */
    public static boolean signPdfFile(File pdfFile, PdfStampProperties.StampLayout layout, String pageMode, float opacity) {
        return signPdfFile(pdfFile, layout, pageMode, opacity, 0f, 10f,
                DEFAULT_MA_ENABLED, DEFAULT_INSPECTION_ENABLED);
    }

    /**
     * 按配置在PDF上叠加机构签章，可直接覆盖原PDF文件。
     *
     * @param pdfFile         PDF文件
     * @param layout          签章布局
     * @param pageMode        first只盖首页，all盖所有页
     * @param opacity         签章透明度，0-1
     * @param rotateMinDegree 随机逆时针旋转角度下限
     * @param rotateMaxDegree 随机逆时针旋转角度上限
     * @return 是否签章成功
     */
    public static boolean signPdfFile(File pdfFile, PdfStampProperties.StampLayout layout, String pageMode,
                                      float opacity, float rotateMinDegree, float rotateMaxDegree) {
        return signPdfFile(pdfFile, layout, pageMode, opacity, rotateMinDegree, rotateMaxDegree,
                DEFAULT_MA_ENABLED, DEFAULT_INSPECTION_ENABLED);
    }

    /**
     * 按配置在PDF上叠加机构签章，可直接覆盖原PDF文件。
     *
     * @param pdfFile           PDF文件
     * @param layout            签章布局
     * @param pageMode          first只盖首页，all盖所有页
     * @param opacity           签章透明度，0-1
     * @param rotateMinDegree   随机逆时针旋转角度下限
     * @param rotateMaxDegree   随机逆时针旋转角度上限
     * @param maEnabled         是否打印MA/CMA章
     * @param inspectionEnabled 是否打印检验检测专用章
     * @return 是否签章成功
     */
    public static boolean signPdfFile(File pdfFile, PdfStampProperties.StampLayout layout, String pageMode,
                                      float opacity, float rotateMinDegree, float rotateMaxDegree,
                                      boolean maEnabled, boolean inspectionEnabled) {
        if (pdfFile == null || !pdfFile.exists() || layout == null) {
            return false;
        }

        boolean maStampEnabled = isStampEnabled(maEnabled, layout.getMa());
        boolean inspectionStampEnabled = isStampEnabled(inspectionEnabled, layout.getInspection());
        if (!maStampEnabled && !inspectionStampEnabled) {
            log.info("PDF签章：MA/CMA章和检验检测专用章均未启用，跳过签章: {}", pdfFile.getAbsolutePath());
            return true;
        }

        byte[] maBytes = null;
        byte[] inspectionBytes = null;
        try {
            if (maStampEnabled) {
                maBytes = loadClasspathBytes(MA_STAMP_PATH);
            }
            if (inspectionStampEnabled) {
                inspectionBytes = loadClasspathBytes(INSPECTION_STAMP_PATH);
            }
        } catch (Exception e) {
            log.error("PDF签章：无法加载印章图片资源，跳过签章", e);
            return false;
        }

        Path tempPath = null;
        try {
            tempPath = Files.createTempFile(pdfFile.getParentFile().toPath(),
                    pdfFile.getName() + "-", ".signed.pdf");
            try (PDDocument document = PDDocument.load(pdfFile)) {
                int pageIndex = 0;
                boolean allPages = PAGE_MODE_ALL.equalsIgnoreCase(pageMode);
                for (PDPage page : document.getPages()) {
                    if (pageIndex > 0 && !allPages) {
                        break;
                    }
                    addConfiguredStampsToPage(document, page, maBytes, inspectionBytes, layout,
                            opacity, rotateMinDegree, rotateMaxDegree,
                            maStampEnabled, inspectionStampEnabled);
                    pageIndex++;
                }
                document.save(tempPath.toFile());
            }
            Files.move(tempPath, pdfFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            applyOutputFilePermissions(pdfFile);
            log.info("PDF配置签章完成: {}", pdfFile.getAbsolutePath());
            return true;
        } catch (IOException e) {
            log.error("PDF配置签章失败: {}", pdfFile.getAbsolutePath(), e);
            return false;
        } finally {
            if (tempPath != null) {
                try {
                    Files.deleteIfExists(tempPath);
                } catch (IOException e) {
                    log.warn("删除PDF签章临时文件失败: {}", tempPath, e);
                }
            }
        }
    }

    /**
     * Files.createTempFile在Linux下默认创建0600文件，覆盖正式PDF后需要恢复为Nginx可读的0644。
     */
    private static void applyOutputFilePermissions(File pdfFile) {
        if (pdfFile == null || !pdfFile.isFile()) {
            return;
        }
        try {
            if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
                Files.setPosixFilePermissions(pdfFile.toPath(), PDF_OUTPUT_FILE_PERMISSIONS);
            } else if (!pdfFile.setReadable(true, false)) {
                log.warn("PDF输出文件读取权限设置失败: {}", pdfFile.getAbsolutePath());
            }
        } catch (IOException | SecurityException e) {
            log.warn("PDF输出文件权限设置失败: {}", pdfFile.getAbsolutePath(), e);
        }
    }

    /**
     * 在 PDF 页面左上角添加 MA章，右上角添加检验检测专用章。
     * PDF 坐标系原点在左下角，y 轴向上，故"顶部"= pageHeight - MARGIN_TOP - imageHeight。
     */
    private static void addStampsToPage(PDDocument document, PDPage page,
                                         byte[] maBytes, byte[] inspectionBytes) throws IOException {
        addStampsToPage(document, page, maBytes, inspectionBytes,
                DEFAULT_MA_ENABLED, DEFAULT_INSPECTION_ENABLED);
    }

    private static void addStampsToPage(PDDocument document, PDPage page,
                                         byte[] maBytes, byte[] inspectionBytes,
                                         boolean maEnabled, boolean inspectionEnabled) throws IOException {
        float pageWidth  = page.getMediaBox().getWidth();
        float pageHeight = page.getMediaBox().getHeight();

        try (PDPageContentStream cs = new PDPageContentStream(
                document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {

            // MA/CMA章：左上角
            if (maEnabled && maBytes != null) {
                try {
                    PDImageXObject maImg = PDImageXObject.createFromByteArray(document, maBytes, "MA章");
                    float maRatio  = (maImg.getHeight() > 0) ? (float) maImg.getWidth() / maImg.getHeight() : 1f;
                    float maWidth  = MA_HEIGHT * maRatio;
                    float maX = MA_MARGIN_LEFT;
                    float maY = pageHeight - MA_MARGIN_TOP - MA_HEIGHT;
                    cs.drawImage(maImg, maX, maY, maWidth, MA_HEIGHT);
                    log.debug("PDF签章：MA章 添加到页面 ({}, {})", maX, maY);
                } catch (Exception e) {
                    log.warn("PDF签章：MA章 绘制失败: {}", e.getMessage());
                }
            }

            // 检验检测专用章：右上角
            if (inspectionEnabled && inspectionBytes != null) {
                try {
                    PDImageXObject inspImg = PDImageXObject.createFromByteArray(document, inspectionBytes, "检验检测专用章");
                    float inspRatio = (inspImg.getHeight() > 0) ? (float) inspImg.getWidth() / inspImg.getHeight() : 1f;
                    float inspWidth = INSPECTION_HEIGHT * inspRatio;
                    float inspX = pageWidth - INSPECTION_MARGIN_RIGHT - inspWidth;
                    float inspY = pageHeight - INSPECTION_MARGIN_TOP - INSPECTION_HEIGHT;
                    cs.drawImage(inspImg, inspX, inspY, inspWidth, INSPECTION_HEIGHT);
                    log.debug("PDF签章：检验检测专用章 添加到页面 ({}, {})", inspX, inspY);
                } catch (Exception e) {
                    log.warn("PDF签章：检验检测专用章 绘制失败: {}", e.getMessage());
                }
            }
        }
    }

    private static void addConfiguredStampsToPage(PDDocument document, PDPage page,
                                                  byte[] maBytes, byte[] inspectionBytes,
                                                  PdfStampProperties.StampLayout layout,
                                                  float opacity,
                                                  float rotateMinDegree,
                                                  float rotateMaxDegree,
                                                  boolean maEnabled,
                                                  boolean inspectionEnabled) throws IOException {
        try (PDPageContentStream cs = new PDPageContentStream(
                document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
            PDExtendedGraphicsState graphicsState = new PDExtendedGraphicsState();
            graphicsState.setNonStrokingAlphaConstant(clampOpacity(opacity));
            cs.setGraphicsStateParameters(graphicsState);
            if (maEnabled) {
                drawConfiguredStamp(document, page, cs, maBytes, "MA章", layout.getMa(),
                        rotateMinDegree, rotateMaxDegree);
            }
            if (inspectionEnabled) {
                drawConfiguredStamp(document, page, cs, inspectionBytes, "检验检测专用章", layout.getInspection(),
                        rotateMinDegree, rotateMaxDegree);
            }
        }
    }

    private static void drawConfiguredStamp(PDDocument document, PDPage page, PDPageContentStream cs,
                                            byte[] imageBytes, String imageName,
                                            PdfStampProperties.StampPosition position,
                                            float rotateMinDegree,
                                            float rotateMaxDegree) {
        if (imageBytes == null || position == null || !position.isEnabled()) {
            return;
        }
        try {
            PDImageXObject image = PDImageXObject.createFromByteArray(document, imageBytes, imageName);
            PDRectangle mediaBox = page.getMediaBox();
            float pageWidth = mediaBox.getWidth();
            float pageHeight = mediaBox.getHeight();

            float ratio = image.getHeight() > 0 ? (float) image.getWidth() / image.getHeight() : 1f;
            float targetHeight = positiveOrDefault(position.getPdfHeight(), 60f);
            float targetWidth = position.getPdfWidth() != null && position.getPdfWidth() > 0
                    ? position.getPdfWidth()
                    : targetHeight * ratio;

            float x = resolveX(pageWidth, targetWidth, position);
            float y = resolveY(pageHeight, targetHeight, position);
            float rotateDegree = randomCounterClockwiseDegree(rotateMinDegree, rotateMaxDegree);
            drawRotatedImage(cs, image, x, y, targetWidth, targetHeight, rotateDegree);
            log.debug("PDF签章：{} 添加到页面 ({}, {})，尺寸 {}x{}，逆时针旋转{}度",
                    imageName, x, y, targetWidth, targetHeight, rotateDegree);
        } catch (Exception e) {
            log.warn("PDF签章：{} 绘制失败: {}", imageName, e.getMessage());
        }
    }

    private static void drawRotatedImage(PDPageContentStream cs, PDImageXObject image,
                                         float x, float y, float width, float height,
                                         float rotateDegree) throws IOException {
        float centerX = x + width / 2f;
        float centerY = y + height / 2f;
        double radians = Math.toRadians(rotateDegree);
        Matrix matrix = Matrix.getTranslateInstance(centerX, centerY);
        matrix.concatenate(Matrix.getRotateInstance(radians, 0, 0));
        matrix.concatenate(Matrix.getTranslateInstance(-width / 2f, -height / 2f));
        matrix.concatenate(Matrix.getScaleInstance(width, height));
        cs.drawImage(image, matrix);
    }

    private static float resolveX(float pageWidth, float targetWidth, PdfStampProperties.StampPosition position) {
        if (position.getPdfLeft() != null) {
            return position.getPdfLeft();
        }
        if (position.getPdfRight() != null) {
            return pageWidth - position.getPdfRight() - targetWidth;
        }
        return 0f;
    }

    private static float resolveY(float pageHeight, float targetHeight, PdfStampProperties.StampPosition position) {
        if (position.getPdfTop() != null) {
            return pageHeight - position.getPdfTop() - targetHeight;
        }
        if (position.getPdfBottom() != null) {
            return position.getPdfBottom();
        }
        return pageHeight - targetHeight;
    }

    private static float positiveOrDefault(Float value, float defaultValue) {
        return value != null && value > 0 ? value : defaultValue;
    }

    private static float clampOpacity(float opacity) {
        if (opacity < 0f) {
            return 0f;
        }
        if (opacity > 1f) {
            return 1f;
        }
        return opacity;
    }

    private static float randomCounterClockwiseDegree(float minDegree, float maxDegree) {
        float min = Math.max(0f, Math.min(minDegree, maxDegree));
        float max = Math.max(0f, Math.max(minDegree, maxDegree));
        if (max <= min) {
            return min;
        }
        return (float) ThreadLocalRandom.current().nextDouble(min, max);
    }

    private static boolean isStampEnabled(boolean globalEnabled, PdfStampProperties.StampPosition position) {
        return globalEnabled && position != null && position.isEnabled();
    }

    private static byte[] loadClasspathBytes(String resourcePath) throws Exception {
        ClassPathResource resource = new ClassPathResource(resourcePath);
        try (InputStream is = resource.getInputStream()) {
            return IOUtils.toByteArray(is);
        }
    }
}
