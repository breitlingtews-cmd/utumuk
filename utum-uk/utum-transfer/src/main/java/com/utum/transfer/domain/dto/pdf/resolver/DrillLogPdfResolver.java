package com.utum.transfer.domain.dto.pdf.resolver;

import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import com.utum.transfer.domain.dto.pdf.PdfConsumerD;
import com.utum.transfer.domain.dto.pdf.TempFileInfoDTO;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;

@Slf4j
public class DrillLogPdfResolver {

    private static String testPdfRootPath = null;

    public static void openTest(String pdfRootPath) {
        testPdfRootPath = pdfRootPath;
    }

    private DrillLogPdfResolver() {
    }

    private static final List<TempFileInfoDTO> fileCache = Collections.synchronizedList(new ArrayList<>());

    public static long getFileNumber() {
        return fileCache.size();
    }

    public static String addCacheFile(File file) {
        if (file != null) {
//            String fid = IdUtils.fastSimpleUUID();

            String fid = String.valueOf(System.currentTimeMillis());
            fileCache.add(new TempFileInfoDTO(fid, file.getAbsolutePath()));
            return fid;
        }
        return null;
    }


    public static void clearTempFile() {
        if (fileCache.size() > 0) {
            long st = System.currentTimeMillis() - 1000 * 60 * 5;
            Iterator<TempFileInfoDTO> iterator = fileCache.iterator();
            while (iterator.hasNext()) {
                TempFileInfoDTO next = iterator.next();
                if (Long.compare(next.getSt(), st) == -1) {
                    new File(next.getPath()).delete();
                    iterator.remove();
                }
            }
        }
    }

    public static File getPdfTempFile(String id) {
        for (TempFileInfoDTO dto : fileCache) {
            if (dto.getId().equals(id)) {
                File file = new File(dto.getPath());
                if (file.exists()) {
                    dto.lockedIncrease();
                    return file;
                }
                return null;
            }
        }
        return null;
    }

    public static String createPdf(Function<PdfConsumerD, Exception> action) {
        // 1:建立Document对象实例
        Document document = new Document();
        File file = null;
        try {
            // 2:建立一个PDF 写入器与document对象关联通过书写器(Writer)可以将文档写入到磁盘中
            PdfWriter writer = null;
            if (testPdfRootPath == null) {
                file = File.createTempFile(new SimpleDateFormat("yyyyMMddHHmm").format(new Date()), ".pdf");
                writer = PdfWriter.getInstance(document, new FileOutputStream(file.getAbsolutePath()));
            } else {
                writer = PdfWriter.getInstance(document, new FileOutputStream(testPdfRootPath + "test_" + new SimpleDateFormat("yyyyMMddHHmmsss").format(new Date()) + ".pdf"));
            }

            // 3:打开文档
            document.open();

            //解决中文不显示问题
            String fontPath = "/fonts/STSong.ttf";  // 相对于 resources 目录的路径
//            BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            BaseFont bfChinese = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.NOT_EMBEDDED);

            //4:向文档添加内容
            Exception ex = action.apply(new PdfConsumerD(document, writer, bfChinese));

            // 5:关闭文档
            document.close();

            if (ex != null) {
                throw ex;
            }
            if (testPdfRootPath == null) {
                return addCacheFile(file);
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error("生成钻孔柱状图pdf文件失败", e);
        }
        return null;
    }
}
