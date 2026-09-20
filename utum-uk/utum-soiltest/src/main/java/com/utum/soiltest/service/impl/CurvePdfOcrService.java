package com.utum.soiltest.service.impl;

import io.github.hzkitty.RapidOCR;
import io.github.hzkitty.entity.OcrConfig;
import io.github.hzkitty.entity.RecResult;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.opencv.core.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 曲线成果PDF底部人员信息OCR服务。
 *
 * OCR只在导出签章PDF时调用，不能作为审批状态流转的前置条件。识别引擎使用
 * RapidOCR4j内置的PaddleOCR PP-OCRv4 ONNX模型，无需安装外部OCR程序。
 * 模型或本地运行库加载失败时返回空结果，由调用方继续生成机构盖章PDF。
 */
@Service
public class CurvePdfOcrService {

    private static final Logger log = LoggerFactory.getLogger(CurvePdfOcrService.class);
    private static final String[] ROLE_ORDER = new String[] {
        "tester", "checker", "auditor", "authorize", "approver", "reviewer", "responsible"
    };
    private static final Map<String, String[]> ROLE_LABELS = new HashMap<>();

    static {
        ROLE_LABELS.put("tester", new String[] {"试验", "试验员", "土工试验"});
        ROLE_LABELS.put("checker", new String[] {"校对", "校核"});
        ROLE_LABELS.put("auditor", new String[] {"审核", "审查"});
        ROLE_LABELS.put("authorize", new String[] {"审定"});
        ROLE_LABELS.put("approver", new String[] {"批准"});
        ROLE_LABELS.put("reviewer", new String[] {"项目负责人", "项目负责", "专业负责人", "专业负责", "现场负责人", "现场负责"});
        ROLE_LABELS.put("responsible", new String[] {"项目负责人", "项目负责", "专业负责人", "专业负责", "现场负责人", "现场负责"});
    }

    @Value("${curve.pdf.ocr.enabled:true}")
    private boolean enabled;

    @Value("${curve.pdf.ocr.dpi:300}")
    private float dpi;

    @Value("${curve.pdf.ocr.bottom-ratio:0.18}")
    private double bottomRatio;

    @Value("${curve.pdf.ocr.paddle.text-score:0.35}")
    private float textScore;

    @Value("${curve.pdf.ocr.paddle.det-thresh:0.25}")
    private float detThresh;

    @Value("${curve.pdf.ocr.paddle.box-thresh:0.35}")
    private float boxThresh;

    @Value("${curve.pdf.ocr.paddle.unclip-ratio:1.6}")
    private float unclipRatio;

    @Value("${curve.pdf.ocr.paddle.max-side-len:2000}")
    private int maxSideLen;

    @Value("${curve.pdf.ocr.paddle.threads:2}")
    private int threads;

    private volatile RapidOCR rapidOCR;

    /** OCR识别单个PDF，异常统一降级为空结果。PaddleOCR会话串行复用，避免重复加载模型。 */
    public synchronized OcrResult recognize(File pdfFile) {
        OcrResult result = new OcrResult();
        if (!enabled || pdfFile == null || !pdfFile.isFile()) {
            return result;
        }

        List<File> temporaryImages = new ArrayList<>();
        try (PDDocument document = PDDocument.load(pdfFile)) {
            RapidOCR engine = getRapidOCR();
            PDFRenderer renderer = new PDFRenderer(document);
            for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                BufferedImage pageImage = renderer.renderImageWithDPI(pageIndex, dpi, ImageType.RGB);
                int cropTop = (int) Math.max(0, pageImage.getHeight() * (1d - clamp(bottomRatio, 0.05d, 0.5d)));
                int cropHeight = Math.max(1, pageImage.getHeight() - cropTop);
                BufferedImage bottom = pageImage.getSubimage(0, cropTop, pageImage.getWidth(), cropHeight);
                File imageFile = Files.createTempFile("curve-ocr-", ".png").toFile();
                temporaryImages.add(imageFile);
                ImageIO.write(bottom, "png", imageFile);
                io.github.hzkitty.entity.OcrResult paddleResult = engine.run(imageFile.getAbsolutePath());
                appendPaddleTokens(paddleResult, result, pageIndex,
                        pageImage.getWidth(), pageImage.getHeight(), cropTop);
            }
        } catch (Exception e) {
            log.warn("曲线PDF PaddleOCR/ONNX识别失败，继续输出机构盖章PDF: {}", e.getMessage(), e);
        } finally {
            for (File image : temporaryImages) {
                try {
                    Files.deleteIfExists(image.toPath());
                } catch (IOException ignored) {
                    // 临时文件清理失败不影响导出
                }
            }
        }
        return result;
    }

    private RapidOCR getRapidOCR() {
        RapidOCR current = rapidOCR;
        if (current != null) {
            return current;
        }
        synchronized (this) {
            if (rapidOCR == null) {
                OcrConfig config = new OcrConfig();
                int threadCount = Math.max(1,
                        Math.min(threads, Runtime.getRuntime().availableProcessors()));

                config.getGlobal().setTextScore((float) clamp(textScore, 0.05d, 1d));
                config.getGlobal().setMaxSideLen(Math.max(960, maxSideLen));
                config.getGlobal().setIntraOpNumThreads(threadCount);
                config.getGlobal().setInterOpNumThreads(threadCount);

                config.getDet().setLimitType("max");
                config.getDet().setThresh((float) clamp(detThresh, 0.05d, 1d));
                config.getDet().setBoxThresh((float) clamp(boxThresh, 0.05d, 1d));
                config.getDet().setUnclipRatio((float) clamp(unclipRatio, 1d, 3d));
                config.getDet().setIntraOpNumThreads(threadCount);
                config.getDet().setInterOpNumThreads(threadCount);
                config.getCls().setIntraOpNumThreads(threadCount);
                config.getCls().setInterOpNumThreads(threadCount);
                config.getRec().setIntraOpNumThreads(threadCount);
                config.getRec().setInterOpNumThreads(threadCount);

                rapidOCR = RapidOCR.create(config);
                log.info("曲线PDF PaddleOCR/ONNX模型初始化完成，threads={}", threadCount);
            }
            return rapidOCR;
        }
    }

    private void appendPaddleTokens(io.github.hzkitty.entity.OcrResult paddleResult,
                                    OcrResult result, int pageIndex,
                                    int pageWidth, int pageHeight, int cropTop) {
        if (paddleResult == null || paddleResult.getRecRes() == null) {
            return;
        }
        for (RecResult recognized : paddleResult.getRecRes()) {
            String text = recognized.getText() == null ? "" : recognized.getText().trim();
            Point[] box = recognized.getDtBoxes();
            if (text.isEmpty() || box == null || box.length == 0) {
                continue;
            }
            double minX = Double.MAX_VALUE;
            double minY = Double.MAX_VALUE;
            double maxX = 0d;
            double maxY = 0d;
            for (Point point : box) {
                if (point == null) continue;
                minX = Math.min(minX, point.x);
                minY = Math.min(minY, point.y);
                maxX = Math.max(maxX, point.x);
                maxY = Math.max(maxY, point.y);
            }
            if (minX == Double.MAX_VALUE || minY == Double.MAX_VALUE) {
                continue;
            }
            int x = Math.max(0, (int) Math.floor(minX));
            int y = Math.max(0, (int) Math.floor(minY)) + cropTop;
            int width = Math.max(1, (int) Math.ceil(maxX - minX));
            int height = Math.max(1, (int) Math.ceil(maxY - minY));
            result.tokens.add(new OcrToken(pageIndex, pageWidth, pageHeight,
                    x, y, width, height, text, recognized.getConfidence()));
        }
    }

    /** 按底部标签推断每个审批角色的姓名及其坐标。 */
    public Map<String, OcrToken> findRoleCandidates(OcrResult result) {
        if (result == null || result.tokens.isEmpty()) {
            return Collections.emptyMap();
        }
        List<OcrToken> tokens = new ArrayList<>(result.tokens);
        Collections.sort(tokens, new Comparator<OcrToken>() {
            @Override
            public int compare(OcrToken a, OcrToken b) {
                int page = Integer.compare(a.pageIndex, b.pageIndex);
                if (page != 0) return page;
                int y = Integer.compare(a.y, b.y);
                return y != 0 ? y : Integer.compare(a.x, b.x);
            }
        });
        Map<String, OcrToken> matches = new HashMap<>();
        for (OcrToken labelToken : tokens) {
            String raw = normalize(labelToken.text);
            for (String role : ROLE_ORDER) {
                if (matches.containsKey(role)) continue;
                if (isNonPersonTestLabel(raw, role)) continue;
                String inlineName = "responsible".equals(role)
                        ? null : nameAfterLabel(raw, ROLE_LABELS.get(role));
                if (inlineName != null) {
                    matches.put(role, labelToken.withText(inlineName));
                    continue;
                }
                if (!containsAny(raw, ROLE_LABELS.get(role))) continue;
                OcrToken candidate = nearestName(tokens, labelToken, role, matches);
                if (candidate != null) matches.put(role, candidate);
            }
        }
        return matches;
    }

    /** 仅在指定页内匹配人员，曲线PDF多页时每页都可叠加底部签名。 */
    public Map<String, OcrToken> findRoleCandidatesForPage(OcrResult result, int pageIndex) {
        if (result == null || result.tokens.isEmpty()) return Collections.emptyMap();
        OcrResult pageResult = new OcrResult();
        for (OcrToken token : result.tokens) {
            if (token.pageIndex == pageIndex) pageResult.tokens.add(token);
        }
        return findRoleCandidates(pageResult);
    }

    private OcrToken nearestName(List<OcrToken> tokens, OcrToken label, String role,
                                 Map<String, OcrToken> existingMatches) {
        OcrToken best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (OcrToken token : tokens) {
            if (token == label || token.pageIndex != label.pageIndex || token.text.equals(label.text)) continue;
            if (isAlreadyMatched(token, existingMatches)) continue;
            if (containsAny(normalize(token.text), ROLE_LABELS.get(role)) || isAnyRoleLabel(token.text)) continue;
            int vertical = Math.abs(token.centerY() - label.centerY());
            int horizontal = token.x - (label.x + label.width);
            if (horizontal < -10 || horizontal > Math.max(450, label.pageWidth / 3) || vertical > 45) continue;
            String name = cleanName(token.text);
            if (!looksLikePersonName(name)) continue;
            int distance = horizontal + vertical * 3;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = token.withText(name);
            }
        }
        return best;
    }

    private boolean isAlreadyMatched(OcrToken token, Map<String, OcrToken> existingMatches) {
        if (existingMatches == null) return false;
        for (OcrToken matched : existingMatches.values()) {
            if (matched != null && matched.pageIndex == token.pageIndex
                    && Math.abs(matched.x - token.x) <= 2 && Math.abs(matched.y - token.y) <= 2) {
                return true;
            }
        }
        return false;
    }

    private String nameAfterLabel(String text, String[] labels) {
        if (text == null) return null;
        for (String label : labels) {
            int index = text.indexOf(label);
            if (index >= 0 && index + label.length() < text.length()) {
                String name = cleanName(text.substring(index + label.length()));
                if (looksLikePersonName(name)) return name;
            }
        }
        return null;
    }

    private boolean isAnyRoleLabel(String text) {
        String normalized = normalize(text);
        for (String[] labels : ROLE_LABELS.values()) {
            if (containsAny(normalized, labels)) return true;
        }
        return false;
    }

    private boolean containsAny(String text, String[] values) {
        if (text == null || values == null) return false;
        for (String value : values) if (text.contains(value)) return true;
        return false;
    }

    private String cleanName(String value) {
        if (value == null) return "";
        return value.replaceAll("[：:;,，。.!！?？\\[\\]（）(){}<>《》\\s]", "").trim();
    }

    private boolean isNonPersonTestLabel(String text, String role) {
        if (!"tester".equals(role)) return false;
        return text.contains("试验编号") || text.contains("试验类型") || text.contains("试验名称");
    }

    private boolean looksLikePersonName(String value) {
        if (value == null || value.length() < 2 || value.length() > 12) return false;
        if (value.matches(".*[0-9].*")) return false;
        return !value.contains("编号") && !value.contains("名称") && !value.contains("项目")
                && !value.contains("日期") && !value.contains("类型");
    }

    private String normalize(String value) {
        return value == null ? "" : value.replaceAll("\\s+", "").trim();
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static class OcrResult {
        private final List<OcrToken> tokens = new ArrayList<>();

        public List<OcrToken> getTokens() {
            return Collections.unmodifiableList(tokens);
        }

        public boolean isEmpty() {
            return tokens.isEmpty();
        }
    }

    public static class OcrToken {
        private final int pageIndex;
        private final int pageWidth;
        private final int pageHeight;
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final String text;
        private final double confidence;

        public OcrToken(int pageIndex, int pageWidth, int pageHeight,
                        int x, int y, int width, int height, String text, double confidence) {
            this.pageIndex = pageIndex;
            this.pageWidth = pageWidth;
            this.pageHeight = pageHeight;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.text = text;
            this.confidence = confidence;
        }

        public String getText() { return text; }
        public int getPageIndex() { return pageIndex; }
        public int getPageWidth() { return pageWidth; }
        public int getPageHeight() { return pageHeight; }
        public int getX() { return x; }
        public int getY() { return y; }
        public int getWidth() { return width; }
        public int getHeight() { return height; }
        public double getConfidence() { return confidence; }
        public int centerY() { return y + height / 2; }

        private OcrToken withText(String value) {
            return new OcrToken(pageIndex, pageWidth, pageHeight, x, y, width, height, value, confidence);
        }
    }
}
