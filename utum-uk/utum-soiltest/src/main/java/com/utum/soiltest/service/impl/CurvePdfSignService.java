package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.soiltest.config.PdfStampProperties;
import com.utum.soiltest.domain.vo.EntrustUserSign;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.util.PersonnelSignHelper;
import com.utum.soiltest.util.PdfSignHelper;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 抗剪曲线、e-P/e-logP曲线PDF导出签章服务。
 * 在源文件副本上叠加OCR匹配到的人员签名，再调用现有机构图片印章逻辑。
 */
@Service
public class CurvePdfSignService {

    private static final Logger log = LoggerFactory.getLogger(CurvePdfSignService.class);
    private static final String OUTPUT_DIR = "soiltest/result/pdf/curve";
    private static final String STAMP_LAYOUT = "curve-pdf";
    private static final Set<PosixFilePermission> OUTPUT_DIR_PERMISSIONS =
            PosixFilePermissions.fromString("rwxr-xr-x");
    private static final Set<PosixFilePermission> OUTPUT_FILE_PERMISSIONS =
            PosixFilePermissions.fromString("rw-r--r--");

    private final CurvePdfOcrService ocrService;
    private final UkEntrustBatchMapper batchMapper;
    private final PdfStampProperties pdfStampProperties;
    private final ThreadLocal<String> lastWarning = new ThreadLocal<>();

    @Value("${curve.pdf.sign.enabled:true}")
    private boolean signEnabled;

    @Value("${curve.pdf.sign.height:18}")
    private float signHeight;

    @Value("${curve.pdf.sign.offset-x:2}")
    private float signOffsetX;

    @Value("${curve.pdf.sign.offset-y:2}")
    private float signOffsetY;

    public CurvePdfSignService(CurvePdfOcrService ocrService,
                               UkEntrustBatchMapper batchMapper,
                               PdfStampProperties pdfStampProperties) {
        this.ocrService = ocrService;
        this.batchMapper = batchMapper;
        this.pdfStampProperties = pdfStampProperties;
    }

    /**
     * 对类型6/7源PDF生成签章副本。源文件永不覆盖，输出文件名包含源文件哈希。
     */
    public synchronized String signAndStamp(String sourceProfilePath, String businessType) {
        lastWarning.remove();
        File source = resolveProfileFile(sourceProfilePath);
        if (source == null || !source.isFile()) {
            throw new RuntimeException("曲线成果PDF不存在: " + sourceProfilePath);
        }
        String hash = sha256(source);
        File outputDir = new File(UtumConfig.getProfile(), OUTPUT_DIR);
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new RuntimeException("曲线PDF签章输出目录创建失败");
        }
        applyPosixPermissionsIfSupported(outputDir, OUTPUT_DIR_PERMISSIONS, "曲线PDF输出目录");
        String base = FilenameUtils.getBaseName(source.getName());
        File output = new File(outputDir, base + "_signed_" + hash.substring(0, 16) + ".pdf");
        try {
            Files.copy(source.toPath(), output.toPath(), StandardCopyOption.REPLACE_EXISTING);
            List<String> missing = new ArrayList<>();
            if (signEnabled) {
                try {
                    applyPersonnelSigns(source, output, missing);
                } catch (Exception e) {
                    log.warn("曲线PDF人员OCR/签名处理失败，继续机构盖章: {}", e.getMessage());
                    addMissing(missing, "OCR或签名处理异常");
                }
            }
            applyInstitutionStamp(output);
            applyPosixPermissionsIfSupported(output, OUTPUT_FILE_PERMISSIONS, "曲线PDF输出文件");
            if (!missing.isEmpty()) {
                log.warn("曲线PDF未能匹配电子签名（不影响导出）: {}", missing);
                lastWarning.set("以下人员未匹配到电子签名：" + String.join("、", missing));
            }
            return toProfilePath(output);
        } catch (IOException e) {
            log.error("曲线PDF签章失败: {}", source.getAbsolutePath(), e);
            throw new RuntimeException("曲线PDF签章失败: " + e.getMessage(), e);
        }
    }

    /** 读取并清除本次导出的非阻断提示，供HTTP接口返回给前端。 */
    public String consumeLastWarning() {
        String warning = lastWarning.get();
        lastWarning.remove();
        return warning;
    }

    private void applyPersonnelSigns(File source, File output, List<String> missing) throws IOException {
        CurvePdfOcrService.OcrResult ocr = ocrService.recognize(source);
        if (ocr.isEmpty()) {
            addMissing(missing, "OCR未识别到底部人员信息");
            return;
        }

        try (PDDocument document = PDDocument.load(output)) {
            boolean foundCandidate = false;
            for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                Map<String, CurvePdfOcrService.OcrToken> candidates =
                        ocrService.findRoleCandidatesForPage(ocr, pageIndex);
                foundCandidate = foundCandidate || !candidates.isEmpty();
                for (Map.Entry<String, CurvePdfOcrService.OcrToken> entry : candidates.entrySet()) {
                CurvePdfOcrService.OcrToken token = entry.getValue();
                EntrustUserSign userSign = batchMapper.getUserSignByNickName(token.getText());
                if (userSign == null || userSign.getSign() == null || userSign.getSign().trim().isEmpty()) {
                    addMissing(missing, entry.getKey() + ":" + token.getText());
                    continue;
                }
                String signPath = PersonnelSignHelper.resolveSignPath(userSign.getSign());
                if (signPath == null) {
                    addMissing(missing, entry.getKey() + ":" + token.getText());
                    continue;
                }
                if (token.getPageIndex() >= document.getNumberOfPages()) {
                    continue;
                }
                PDPage page = document.getPage(token.getPageIndex());
                try {
                    addSignImage(document, page, signPath, token);
                } catch (Exception e) {
                    addMissing(missing, entry.getKey() + ":" + token.getText());
                    log.warn("曲线PDF人员签名图片叠加失败: {}", e.getMessage());
                }
                }
            }
            if (!foundCandidate) {
                addMissing(missing, "OCR未识别到底部人员信息");
            }
            document.save(output);
        }
    }

    private void addSignImage(PDDocument document, PDPage page, String signPath,
                              CurvePdfOcrService.OcrToken token) throws IOException {
        PDImageXObject image = PDImageXObject.createFromFileByContent(new File(signPath), document);
        PDRectangle box = page.getMediaBox();
        float pageWidth = Math.max(1f, token.getPageWidth());
        float pageHeight = Math.max(1f, token.getPageHeight());
        float nameRight = (token.getX() + token.getWidth()) / pageWidth * box.getWidth();
        float x = nameRight + signOffsetX;
        float topY = token.getY() / pageHeight * box.getHeight();
        float y = box.getHeight() - topY - signHeight + signOffsetY;
        float width = signHeight * image.getWidth() / Math.max(1f, image.getHeight());
        x = Math.max(0f, Math.min(x, box.getWidth() - width));
        y = Math.max(0f, Math.min(y, box.getHeight() - signHeight));
        try (PDPageContentStream stream = new PDPageContentStream(document, page,
                PDPageContentStream.AppendMode.APPEND, true, true)) {
            stream.drawImage(image, x, y, width, signHeight);
        }
    }

    private void addMissing(List<String> missing, String value) {
        if (value != null && !missing.contains(value)) {
            missing.add(value);
        }
    }

    private void applyInstitutionStamp(File output) {
        if (pdfStampProperties == null || !pdfStampProperties.isEnabled()) {
            return;
        }
        PdfStampProperties.StampLayout layout = pdfStampProperties.getLayout(STAMP_LAYOUT);
        if (layout == null) {
            log.warn("未配置曲线PDF机构签章布局，跳过机构章: {}", output.getAbsolutePath());
            return;
        }
        boolean success = PdfSignHelper.signPdfFile(output, layout,
                pdfStampProperties.getPageMode(), pdfStampProperties.getOpacity(),
                pdfStampProperties.getRotateMinDegree(), pdfStampProperties.getRotateMaxDegree(),
                pdfStampProperties.isMaEnabled(), pdfStampProperties.isInspectionEnabled());
        if (!success) {
            log.warn("曲线PDF机构签章失败，返回人员签名PDF: {}", output.getAbsolutePath());
        }
    }

    private void applyPosixPermissionsIfSupported(File file, Set<PosixFilePermission> permissions,
                                                   String targetName) {
        if (file == null || !file.exists()
                || !FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
            return;
        }
        try {
            Files.setPosixFilePermissions(file.toPath(), permissions);
            log.info("{}权限已设置为{}: {}", targetName,
                    PosixFilePermissions.toString(permissions), file.getAbsolutePath());
        } catch (IOException | SecurityException e) {
            log.warn("{}权限设置失败: {}", targetName, file.getAbsolutePath(), e);
        }
    }

    private File resolveProfileFile(String path) {
        if (path == null || !path.startsWith("/profile/")) {
            return null;
        }
        return new File(UtumConfig.getProfile(), path.substring("/profile/".length()));
    }

    private String toProfilePath(File file) {
        String relative = file.getAbsolutePath().substring(new File(UtumConfig.getProfile()).getAbsolutePath().length())
                .replace(File.separatorChar, '/');
        if (!relative.startsWith("/")) relative = "/" + relative;
        return "/profile" + relative;
    }

    private String sha256(File file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            try (FileInputStream input = new FileInputStream(file)) {
                while ((read = input.read(buffer)) >= 0) {
                    if (read > 0) digest.update(buffer, 0, read);
                }
            }
            byte[] hash = digest.digest();
            StringBuilder value = new StringBuilder();
            for (byte b : hash) value.append(String.format("%02x", b & 0xff));
            return value.toString();
        } catch (Exception e) {
            return Long.toHexString(file.lastModified()) + Long.toHexString(file.length());
        }
    }
}
