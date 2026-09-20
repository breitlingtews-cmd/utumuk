package com.utum.soiltest.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.common.exception.ServiceException;
import com.utum.soiltest.util.PersonnelSignHelper;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Stream;

/** 归档文件不在静态资源目录下，必须经鉴权接口读取。 */
@Service
public class OriginalRecordArchiveService {
    public File directory(String id) {
        File directory = directoryPath(id);
        if (!directory.isDirectory() && !directory.mkdirs()) throw new ServiceException("无法创建原始记录归档目录");
        return directory;
    }

    public File file(String id, String name) {
        if (name == null || !name.matches("[a-zA-Z0-9_.-]+")) throw new ServiceException("无效的归档文件名");
        return new File(directory(id), name);
    }

    public String copySign(String approvalId, String sign, String name) throws IOException {
        String path = PersonnelSignHelper.resolveSignPath(sign);
        if (path == null || !new File(path).isFile()) throw new ServiceException("人员签名不存在，请先维护个人签名");
        File target = file(approvalId, name);
        Files.copy(new File(path).toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return target.getName();
    }

    public void deleteDirectory(String id) throws IOException {
        Path directory = directoryPath(id).toPath().toAbsolutePath().normalize();
        if (!Files.exists(directory)) return;
        if (!Files.isDirectory(directory)) throw new IOException("原始记录归档路径不是目录");
        try (Stream<Path> paths = Files.walk(directory)) {
            Iterator<Path> iterator = paths.sorted(Comparator.reverseOrder()).iterator();
            while (iterator.hasNext()) Files.deleteIfExists(iterator.next());
        }
    }

    public void merge(List<File> files, File target) throws IOException {
        PDFMergerUtility merger = new PDFMergerUtility();
        for (File source : files) merger.addSource(source);
        merger.setDestinationFileName(target.getAbsolutePath());
        merger.mergeDocuments(MemoryUsageSetting.setupTempFileOnly());
    }

    public void requireSinglePage(File file, String sampleNo) throws IOException {
        try (PDDocument document = PDDocument.load(file)) {
            if (document.getNumberOfPages() != 1) {
                throw new ServiceException("样品" + sampleNo + "未按模板生成单页，请检查原始记录打印布局");
            }
        }
    }

    public void sign(File source, File signature, File target, boolean reviewer) throws IOException {
        try (PDDocument document = PDDocument.load(source)) {
            PDImageXObject image = PDImageXObject.createFromFileByContent(signature, document);
            for (int i = 0; i < document.getNumberOfPages(); i++) {
                PDPage page = document.getPage(i);
                LabelLocator locator = new LabelLocator(i + 1);
                locator.getText(document);
                TextPosition anchor = locator.find(reviewer ? "校核者" : "试验者");
                if (anchor == null) throw new ServiceException("第" + (i + 1) + "页未找到签名栏，不能生成签名PDF");
                if (page.getRotation() != 0) throw new ServiceException("原始记录页面旋转设置异常，请检查模板");
                PDRectangle box = page.getCropBox();
                float height = 22f;
                float width = height * image.getWidth() / image.getHeight();
                if (width > 76f) { height *= 76f / width; width = 76f; }
                float x = anchor.getXDirAdj() + anchor.getWidthDirAdj() + 6f;
                float y = box.getHeight() - anchor.getYDirAdj() - 4f;
                if (x + width > box.getWidth() || y < 0 || y + height > box.getHeight()) {
                    throw new ServiceException("签名栏空间不足，请检查原始记录模板");
                }
                try (PDPageContentStream stream = new PDPageContentStream(document, page,
                        PDPageContentStream.AppendMode.APPEND, true, true)) {
                    stream.drawImage(image, box.getLowerLeftX() + x, box.getLowerLeftY() + y, width, height);
                }
            }
            document.save(target);
        }
    }

    private File directoryPath(String id) {
        if (id == null || !id.matches("[a-fA-F0-9]{32}")) throw new ServiceException("无效的校核编号");
        return new File(UtumConfig.getProfile() + "-original-approval", id);
    }

    private static class LabelLocator extends PDFTextStripper {
        private final StringBuilder text = new StringBuilder();
        private final List<TextPosition> positions = new ArrayList<>();
        LabelLocator(int page) throws IOException { setStartPage(page); setEndPage(page); setSortByPosition(true); }
        @Override protected void writeString(String value, List<TextPosition> glyphs) {
            for (TextPosition glyph : glyphs) {
                String unicode = glyph.getUnicode();
                for (int i = 0; i < unicode.length(); i++) {
                    if (!Character.isWhitespace(unicode.charAt(i))) {
                        text.append(unicode.charAt(i)); positions.add(glyph);
                    }
                }
            }
        }
        TextPosition find(String label) {
            int index = text.lastIndexOf(label);
            if (index < 0) return null;
            int end = index + label.length() - 1;
            if (end + 1 < text.length() && (text.charAt(end + 1) == ':' || text.charAt(end + 1) == '：')) end++;
            return positions.get(end);
        }
    }
}
