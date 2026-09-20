package com.utum.transfer.utils;

import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.utum.transfer.domain.dto.corePhoto.FullPhotoDto;
import com.utum.transfer.domain.dto.corePhoto.HeaderFooterPageEvent;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author cq
 * @description Pdf工具类
 * @date 2024/5/6
 */
@Slf4j
public class FileExportUtils {
    
    // 图片缓存，使用LRU策略，自动淘汰最近最少使用的图片
    // 键为图片路径+宽度+高度的组合，值为处理后的Image对象
    private static final Map<String, Image> IMAGE_CACHE = new java.util.LinkedHashMap<String, Image>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Image> eldest) {
            return size() > MAX_CACHE_SIZE;
        }
    };
    
    // 缓存大小限制，防止内存溢出
    private static final int MAX_CACHE_SIZE = 200;
    
    // 图片处理线程池，IO密集型任务，线程数设置为CPU核心数的2倍
    private static final java.util.concurrent.ExecutorService IMAGE_PROCESSING_EXECUTOR = 
            java.util.concurrent.Executors.newFixedThreadPool(
                    Math.max(8, Runtime.getRuntime().availableProcessors() * 2),
                    r -> {
                        Thread t = new Thread(r, "image-processing-thread");
                        t.setDaemon(true); // 设置为守护线程，不阻止JVM退出
                        return t;
                    });
    
    // 批处理大小，每批处理的图片数量
    private static final int BATCH_SIZE = 20;
    
    /**
     * 清除图片缓存
     */
    public static void clearImageCache() {
        IMAGE_CACHE.clear();
    }
    
    /**
     * 预加载图片到缓存中，用于批量处理前的预热
     * 优化版本：使用自定义线程池、分批处理、内存监控和自适应调整
     *
     * @param imagePaths 需要预加载的图片路径列表
     * @param width 目标宽度
     * @param height 目标高度
     */
    public static void preloadImages(List<String> imagePaths, int width, int height) {
        long startTime = System.currentTimeMillis();
        AtomicInteger totalImages = new AtomicInteger();
        AtomicInteger failedImages = new AtomicInteger();
        AtomicInteger cachedImages = new AtomicInteger();
        
        log.info("开始批量预加载图片, 数量: {}, 目标尺寸: {}x{}", imagePaths != null ? imagePaths.size() : 0, width, height);
        
        if (imagePaths == null || imagePaths.isEmpty()) {
            log.info("没有图片需要预加载");
            return;
        }
        
        try {
            // 分批处理图片，避免一次性处理过多图片导致内存压力
            List<List<String>> batches = new java.util.ArrayList<>();
            for (int i = 0; i < imagePaths.size(); i += BATCH_SIZE) {
                batches.add(imagePaths.subList(i, Math.min(i + BATCH_SIZE, imagePaths.size())));
            }
            
            log.info("图片预加载分为 {} 批进行处理，每批 {} 张图片", batches.size(), BATCH_SIZE);
            
            // 记录内存使用情况
            Runtime runtime = Runtime.getRuntime();
            long initialMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
            log.info("预加载开始前内存使用: {}MB", initialMemory);
            
            // 处理每一批图片
            for (int batchIndex = 0; batchIndex < batches.size(); batchIndex++) {
                List<String> batch = batches.get(batchIndex);
                log.info("开始处理第 {}/{} 批图片，包含 {} 张图片", batchIndex + 1, batches.size(), batch.size());
                
                // 使用CompletableFuture进行异步处理
                List<java.util.concurrent.CompletableFuture<Void>> futures = batch.stream()
                        .map(path -> java.util.concurrent.CompletableFuture.runAsync(() -> {
                            try {
                                // 检查缓存中是否已存在
                                String cacheKey = path + "_" + width + "_" + height;
                                synchronized (IMAGE_CACHE) {
                                    if (IMAGE_CACHE.containsKey(cacheKey)) {
                                        cachedImages.incrementAndGet();
                                        totalImages.incrementAndGet();
                                        return;
                                    }
                                }
                                
                                // 检查文件是否存在
                                File imageFile = new File(path);
                                if (!imageFile.exists()) {
                                    log.warn("图片文件不存在: {}", path);
                                    failedImages.incrementAndGet();
                                    return;
                                }
                                
                                // 预加载并缓存图片
                                resizeImageOptimized(path, width, height);
                                totalImages.incrementAndGet();
                            } catch (Exception e) {
                                // 记录错误但不中断处理
                                log.warn("预加载图片失败: {} 错误信息: {}", path, e.getMessage());
                                failedImages.incrementAndGet();
                            }
                        }, IMAGE_PROCESSING_EXECUTOR))
                        .collect(java.util.stream.Collectors.toList());
                
                // 等待当前批次完成
                java.util.concurrent.CompletableFuture.allOf(
                        futures.toArray(new java.util.concurrent.CompletableFuture[0]))
                        .join();
                
                // 批次间短暂暂停，让GC有机会回收内存
                if (batchIndex < batches.size() - 1) {
                    System.gc();
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                
                // 记录当前内存使用情况
                long currentMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
                log.info("第 {}/{} 批处理完成，当前内存使用: {}MB", batchIndex + 1, batches.size(), currentMemory);
            }
        } catch (Exception e) {
            log.error("批量预加载过程中发生异常", e);
        }
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        int processedCount = totalImages.get();
        
        log.info("批量图片预加载完成, 统计信息:");
        log.info("- 总处理图片数: {} 张", processedCount);
        log.info("- 缓存命中数: {} 张", cachedImages.get());
        log.info("- 处理失败数: {} 张", failedImages.get());
        log.info("- 总耗时: {}ms", totalTime);
        log.info("- 平均每张耗时: {}ms", processedCount > 0 ? totalTime / processedCount : 0);
        log.info("- 处理速度: {} 张/秒", totalTime > 0 ? (processedCount * 1000.0 / totalTime) : 0);
        
        // 记录最终内存使用情况
        Runtime runtime = Runtime.getRuntime();
        long finalMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        log.info("预加载结束后内存使用: {}MB", finalMemory);
    }

    /**
     * @param file 柱状图pdf文件
     * @Description: 接收pdf文件，并直接写回前端
     * @author cq
     * @date 2024/5/7
     */
    public static void exportPdf(File file, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        // 文件名
        String fileName = "钻孔柱状图.pdf";
        // URL编码文件名，使用UTF-8字符集
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString()).replace("+", "%20");
        // 设置响应头
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName);
        response.setContentLength((int) file.length());

        // 从文件中读取PDF内容并写入响应的输出流
        try (OutputStream outputStream = response.getOutputStream();
             FileInputStream fileInputStream = new FileInputStream(file)) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
    }

    public static void exportExcel(File file, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = "岩土工程钻探.xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString()).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName);
        response.setContentLength((int) file.length());

        try (OutputStream outputStream = response.getOutputStream();
             FileInputStream fileInputStream = new FileInputStream(file)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
    }


    /**
     * @Description: 传入照片路径，生成整孔照片PDF文件，每行六张
     * 性能优化点：
     * 1. 使用临时文件和缓冲输出流
     * 2. 图片预加载和缓存机制
     * 3. 优化内存使用和对象创建
     * 4. 异常处理和资源管理
     * 
     * @author cq
     * @date 2024/6/17
     */
    public static File createFullHolePhotographPdf(String header, String footer, String footerLogo, List<FullPhotoDto> photos, String pageFormat) throws DocumentException, IOException {
        long startTime = System.currentTimeMillis();
        log.info("开始生成整孔照片PDF文件, 页面尺寸: {}", pageFormat);
        // 创建一个临时文件而不是固定名称，避免并发问题
        File outputFile = File.createTempFile("full_hole_photo_", ".pdf");
        outputFile.deleteOnExit(); // 确保程序退出时删除临时文件
        log.info("创建临时文件: {}", outputFile.getAbsolutePath());
        
        // 根据页面尺寸选择合适的页面大小
        Rectangle pageRect = "A3".equalsIgnoreCase(pageFormat) ? PageSize.A3.rotate() : PageSize.A4.rotate();
        
        // 预计算常量值，避免重复计算
        float headerHeight = 30f;
        float footerHeight = 20f;
        float availableHeight = pageRect.getHeight() - headerHeight - footerHeight;
        float cellHeight = availableHeight / 2 - 55; // 减去边距
        float cellWidth = pageRect.getWidth() / 4 - 50; // 减去边距
        int roundedCellWidth = Math.round(cellWidth);
        int roundedCellHeight = Math.round(cellHeight);
        log.info("计算页面布局参数完成: 宽度={}, 高度={}", roundedCellWidth, roundedCellHeight);
        
        // 预加载所有图片，提高性能
        if (photos != null && !photos.isEmpty()) {
            log.info("开始预加载图片, 总数: {}", photos.size());
            List<String> imagePaths = new java.util.ArrayList<>();
            for (FullPhotoDto photo : photos) {
                if (photo != null && photo.getUrl() != null && !photo.getUrl().isEmpty()) {
                    imagePaths.add(photo.getUrl());
                }
            }
            preloadImages(imagePaths, roundedCellWidth, roundedCellHeight);
            log.info("图片预加载完成");
        }
        
        // 使用缓冲输出流提高写入性能
        try (FileOutputStream fos = new FileOutputStream(outputFile);
             BufferedOutputStream bos = new BufferedOutputStream(fos, 8192)) { // 使用8KB缓冲区
            
            // 创建文档和写入器
            Document document = new Document(pageRect);
            PdfWriter writer = PdfWriter.getInstance(document, bos);
            
            // 预加载字体，避免重复创建
            BaseFont baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            Font fontChina = new Font(baseFont, 8);
            fontChina.setColor(BaseColor.RED);
            
            // 设置页眉和页脚
            HeaderFooterPageEvent event = new HeaderFooterPageEvent(header + "岩芯照片", footer, footerLogo, baseFont, headerHeight, footerHeight, BaseColor.BLACK);
            writer.setPageEvent(event);
            
            document.open();
            
            // 创建 1px 水平分割线（颜色、样式可调整）
            LineSeparator line = new LineSeparator();
            line.setOffset(20f);
            line.setLineWidth(0.6f); // 1像素粗细
            line.setPercentage(80f); // 占页面可用宽度的80%
            line.setLineColor(BaseColor.BLACK); // 线条颜色
            
            // 添加到文档中（带间距）
            Paragraph p = new Paragraph();
            p.add(new Chunk(line));
            p.setSpacingBefore(0f); // 线上间距
            p.setSpacingAfter(0f);  // 线下间距
            document.add(p);
            
            // 创建一个4列的表格，用于存放图片和钻孔编号
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);  // 宽度100%填充页面
            table.setSpacingBefore(0f);    // 表格前间距
            table.setSpacingAfter(0f);     // 表格后间距
            log.info("创建表格完成, 开始添加照片");
            
            // 创建空白单元格的Phrase对象，避免重复创建
            Phrase emptyPhrase = new Phrase(" ");
            
            long photoProcessStartTime = System.currentTimeMillis();
            log.info("开始处理照片, 总数: {}", photos.size());
            
            for (int i = 0; i < photos.size(); i++) {
                if (i > 0 && i % 20 == 0) {
                    long currentTime = System.currentTimeMillis();
                    double avgTimePerPhoto = (currentTime - photoProcessStartTime) / (double)i;
                    log.info("已处理 {}/{} 张照片, 进度: {}%, 平均每张耗时: {:.2f}ms", 
                            i, photos.size(), Math.round((float)i/photos.size()*100), avgTimePerPhoto);
                }
                FullPhotoDto photo = photos.get(i);
                // 创建包含图片和编号的单元格
                PdfPCell cell = new PdfPCell();
                cell.setBorder(PdfPCell.NO_BORDER);  // 无边框
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);  // 水平居中
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);  // 垂直居中
                cell.setPadding(10);  // 单元格内边距
                
                try {
                    // 使用优化后的图片处理方法（已预加载到缓存）
                    Image image = resizeImageOptimized(photo.getUrl(), roundedCellWidth, roundedCellHeight);
                    // 添加图片
                    cell.addElement(image);
                    // 添加钻孔编号
                    Paragraph boreholeCode = new Paragraph(photo.getBoreholeCode(), fontChina);
                    boreholeCode.setAlignment(Element.ALIGN_CENTER);
                    cell.addElement(boreholeCode);
                } catch (Exception e) {
                    // 图片处理失败时添加错误提示
                    cell.addElement(new Paragraph("图片加载失败", fontChina));
                    Paragraph boreholeCode = new Paragraph(photo.getBoreholeCode(), fontChina);
                    boreholeCode.setAlignment(Element.ALIGN_CENTER);
                    cell.addElement(boreholeCode);
                }
                
                table.addCell(cell);
            }
            
            // 计算需要填充的空单元格数目
            int cellsToFill = 8 - (photos.size() % 8);
            if (cellsToFill < 8) {
                for (int i = 0; i < cellsToFill; i++) {
                    PdfPCell emptyCell = new PdfPCell(emptyPhrase);
                    emptyCell.setBorder(PdfPCell.NO_BORDER);
                    table.addCell(emptyCell);
                }
            }
            
            // 将表格添加到文档中
            document.add(table);
            
            // 关闭文档和写入器
            document.close();
            writer.close();
            long endTime = System.currentTimeMillis();
            log.info("PDF文档生成完成, 文件大小: {}KB, 总耗时: {}ms", outputFile.length()/1024, endTime - startTime);
        } catch (Exception e) {
            // 确保在发生异常时删除临时文件
            if (outputFile.exists()) {
                outputFile.delete();
            }
            log.error("生成PDF文件时发生错误", e);
            throw new IOException("生成PDF文件时发生错误", e);
        }
        
        return outputFile;
    }

    /**
     * @Description: 传入照片路径，生成整孔照片PDF文件，每行六张
     * @author cq
     * @date 2024/6/17
     */
/*    public static File createCoreJointPhotographPdf(String header, String footer, List<FullPhotoDto> photos) throws DocumentException, IOException {
        BaseFont baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        Font fontChina = new Font(baseFont, 8);
        Document document = new Document(PageSize.A4.rotate());
        File outputFile = new File("output.pdf");
        PdfWriter writer = PdfWriter.getInstance(document, Files.newOutputStream(outputFile.toPath()));

        // 设置页眉和页脚
        float headerHeight = 30f;
        float footerHeight = 20f;
        HeaderFooterPageEvent event = new HeaderFooterPageEvent(header + "岩芯照片", footer, baseFont, headerHeight, footerHeight, BaseColor.RED);
        writer.setPageEvent(event);

        document.open();

        int photosPerColumn = 5;
        int totalPhotos = photos.size();
        int totalColumns = (int) Math.ceil((double) (totalPhotos + 1) / photosPerColumn);

        // 计算单元格的宽度和高度
        float availableHeight = PageSize.A4.rotate().getHeight() - headerHeight - footerHeight;
        float cellHeight = availableHeight / photosPerColumn - 20; // 减去边距
        float cellWidth = PageSize.A4.rotate().getWidth() / 3 - 20; // 减去边距

        int photoIndex = 0;
        // 创建一个表格，每页最多放三列
        for (int i = 0; i < totalColumns; i += 3) {
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);  // 宽度100%填充页面
            table.setSpacingBefore(10f);    // 表格前间距
            table.setSpacingAfter(10f);     // 表格后间距

            // 添加三列图片
            for (int col = 0; col < 3; col++) {
                PdfPTable innerTable = new PdfPTable(1);
                innerTable.setWidthPercentage(100);

                for (int row = 0; row < photosPerColumn; row++) {
//         zhushi           int photoIndex = (i + col) * photosPerColumn + row;
                    PdfPCell cell = new PdfPCell();
                    cell.setBorder(PdfPCell.NO_BORDER);  // 无边框
                    cell.setHorizontalAlignment(Element.ALIGN_LEFT);  // 水平居中
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);  // 垂直居中
//                    cell.setFixedHeight(cellHeight);  // 固定单元格高度
                    cell.setPadding(5);  // 单元格内边距

                    if (i == 0 && col == 0 && row == 0) {
                        // 第一列第一行显示钻孔编号
//                        Paragraph boreholeCode = new Paragraph(photos.get(0).getBoreholeCode(), fontChina);
//                        boreholeCode.setAlignment(Element.ALIGN_LEFT);
//
//                        cell.addElement(boreholeCode);
                        PdfPTable textTable = new PdfPTable(1);
                        textTable.setWidthPercentage(100);
                        PdfPCell textCell = new PdfPCell(new Paragraph(photos.get(0).getBoreholeCode(), new Font(baseFont, 16, Font.NORMAL, BaseColor.RED)));
                        textCell.setBorder(PdfPCell.NO_BORDER);  // 无边框
                        textCell.setHorizontalAlignment(Element.ALIGN_LEFT);  // 水平居中
                        textCell.setVerticalAlignment(Element.ALIGN_CENTER);  // 垂直居中
                        textCell.setFixedHeight(cellHeight);
                        textTable.addCell(textCell);
                        cell.addElement(textTable);
                        innerTable.addCell(cell);

                    } else {
                        // 其他单元格显示照片
                        if (photoIndex < totalPhotos) {
                            Image image = Image.getInstance(photos.get(photoIndex).getUrl());
//                            float width = PageSize.A4.rotate().getWidth() / 6 - 20; // 减去边距
//                            float height = image.getHeight() * (width / image.getWidth());  // 保持纵横比

                            float height = cellHeight; // 高度为页高度的五分之一
                            float width = image.getWidth() * (height / image.getHeight()); // 宽度适应
//                            float width = cellWidth; // 宽度适应
                            image.scaleToFit(width, height);
                            cell.addElement(image);
                            photoIndex++;
                        } else {
                            cell.addElement(new Paragraph(" ", fontChina)); // 填充空白单元格
                        }
                        innerTable.addCell(cell);
                    }


                }

                PdfPCell innerTableCell = new PdfPCell(innerTable);
                innerTableCell.setBorder(PdfPCell.NO_BORDER);
                table.addCell(innerTableCell);
            }

            // 如果列数不足三列，用空白单元格补齐
            int remainingColumns = 3 - (totalColumns % 3);
            if (remainingColumns < 3) {
                for (int j = 0; j < remainingColumns; j++) {
                    PdfPCell emptyCell = new PdfPCell(new Paragraph(" "));
                    emptyCell.setBorder(PdfPCell.NO_BORDER);
                    table.addCell(emptyCell);
                }
            }

            document.add(table);

            // 如果还有剩余列，新增一页
            if (i + 3 < totalColumns) {
                document.newPage();
            }
        }

        document.close();
        writer.close();

        return outputFile;
    }*/
    /**
     * 优化后的createCoreJointPhotographPdf方法，提高性能和减少内存使用
     * 性能优化点：
     * 1. 使用临时文件和缓冲输出流
     * 2. 图片预加载和缓存机制
     * 3. 优化内存使用和对象创建
     * 4. 异常处理和资源管理
     * 
     * @param header 页眉文本
     * @param footer 页脚文本
     * @param footerLogo 页脚logo路径
     * @param photosMap 钻孔照片映射
     * @return 生成的PDF文件
     * @throws DocumentException PDF生成异常
     * @throws IOException IO异常
     */
    public static File createCoreJointPhotographPdf(String header, String footer, String footerLogo, Map<String, List<FullPhotoDto>> photosMap, String pageFormat) throws DocumentException, IOException {
        long startTime = System.currentTimeMillis();
        log.info("开始生成岩芯接合照片PDF文件, 页面尺寸: {}", pageFormat);
        // 创建一个临时文件而不是固定名称，避免并发问题
        File outputFile = File.createTempFile("core_joint_photo_", ".pdf");
        outputFile.deleteOnExit(); // 确保程序退出时删除临时文件
        log.info("创建临时文件: {}", outputFile.getAbsolutePath());
        
        // 根据页面尺寸选择合适的页面大小
        Rectangle pageRect = "A3".equalsIgnoreCase(pageFormat) ? PageSize.A3.rotate() : PageSize.A4.rotate();
        
        // 预计算常量值，避免重复计算
        float headerHeight = 30f;
        float footerHeight = 20f;
        int photosPerColumn = 5;
        float availableHeight = pageRect.getHeight() - headerHeight - footerHeight;
        float cellHeight = availableHeight / photosPerColumn - 10;
        float cellWidth = pageRect.getWidth() / 3 - 40;
        int roundedCellWidth = Math.round(cellWidth);
        int roundedCellHeight = Math.round(cellHeight);
        log.info("计算页面布局参数完成: 宽度={}, 高度={}, 每列照片数={}", roundedCellWidth, roundedCellHeight, photosPerColumn);
        
        // 预加载所有图片，提高性能
        log.info("开始预加载图片, 钻孔数量: {}", photosMap.size());
        preloadImagesFromMap(photosMap, roundedCellWidth, roundedCellHeight);
        log.info("图片预加载完成");
        
        // 使用缓冲输出流提高写入性能
        try (FileOutputStream fos = new FileOutputStream(outputFile);
             BufferedOutputStream bos = new BufferedOutputStream(fos, 8192)) { // 使用8KB缓冲区
            
            // 创建文档和写入器
            Document document = new Document(pageRect);
            PdfWriter writer = PdfWriter.getInstance(document, bos);
            
            // 预加载字体，避免重复创建
            BaseFont baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            Font fontChina = new Font(baseFont, 8);
            Font titleFont = new Font(baseFont, 16, Font.NORMAL, BaseColor.RED);
            
            // 设置页眉页脚
            HeaderFooterPageEvent event = new HeaderFooterPageEvent(header + "岩芯照片", footer, footerLogo, baseFont, headerHeight, footerHeight, BaseColor.RED);
            writer.setPageEvent(event);
            
            // 打开文档
            document.open();
            
            // 创建空白单元格的Phrase对象，避免重复创建
            Phrase emptyPhrase = new Phrase(" ");
            
            int boreholeCount = 0;
            int totalBoreholes = photosMap.size();
            long photoProcessStartTime = System.currentTimeMillis();
            log.info("开始处理钻孔照片, 总钻孔数: {}", totalBoreholes);
            
            // 处理每个钻孔的照片
            for (Map.Entry<String, List<FullPhotoDto>> entry : photosMap.entrySet()) {
                String boreholeCode = entry.getKey();
                List<FullPhotoDto> photos = entry.getValue();
                int totalPhotos = photos.size();
                int totalColumns = (int) Math.ceil((double) (totalPhotos + 1) / photosPerColumn);
                
                int photoIndex = 0;
                // 每页最多放三列
                for (int i = 0; i < totalColumns; i += 3) {
                    // 创建表格并设置属性
                    PdfPTable table = new PdfPTable(3);
                    table.setWidthPercentage(100);
                    table.setSpacingBefore(0f);
                    table.setSpacingAfter(0f);
                    
                    // 添加三列图片
                    for (int col = 0; col < 3 && col + i < totalColumns; col++) {
                        PdfPTable innerTable = new PdfPTable(1);
                        innerTable.setWidthPercentage(100);
                        
                        for (int row = 0; row < photosPerColumn; row++) {
                            PdfPCell cell = new PdfPCell();
                            cell.setBorder(PdfPCell.NO_BORDER);
                            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                            cell.setPadding(0);
                            
                            if (i == 0 && col == 0 && row == 0) {
                                // 第一列第一行显示钻孔编号
                                PdfPTable textTable = new PdfPTable(1);
                                textTable.setWidthPercentage(100);
                                textTable.setHorizontalAlignment(Element.ALIGN_CENTER);
                                
                                PdfPCell textCell = new PdfPCell(new Paragraph(boreholeCode, titleFont));
                                textCell.setBorder(PdfPCell.NO_BORDER);
                                textCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                textCell.setFixedHeight(roundedCellHeight);
                                
                                textTable.addCell(textCell);
                                cell.addElement(textTable);
                            } else if (photoIndex < totalPhotos) {
                                // 其他单元格显示照片
                                try {
                                    // 使用优化后的图片处理方法（已预加载到缓存）
                                    Image image = resizeImageOptimized(photos.get(photoIndex).getUrl(), roundedCellWidth, roundedCellHeight);
                                    cell.addElement(image);
                                    photoIndex++;
                                } catch (Exception e) {
                                    // 图片处理失败时添加错误提示
                                    cell.addElement(new Paragraph("图片加载失败", fontChina));
                                    photoIndex++;
                                }
                            } else {
                                // 填充空白单元格
                                cell.addElement(new Paragraph("", fontChina));
                            }
                            
                            innerTable.addCell(cell);
                        }
                        
                        PdfPCell innerTableCell = new PdfPCell(innerTable);
                        innerTableCell.setBorder(PdfPCell.NO_BORDER);
                        table.addCell(innerTableCell);
                    }
                    
                    // 如果列数不足三列，用空白单元格补齐
                    int remainingColumns = 3 - Math.min(3, totalColumns - i);
                    for (int j = 0; j < remainingColumns; j++) {
                        PdfPCell emptyCell = new PdfPCell(emptyPhrase);
                        emptyCell.setFixedHeight(roundedCellHeight);
                        emptyCell.setBorder(PdfPCell.NO_BORDER);
                        table.addCell(emptyCell);
                    }
                    
                    document.add(table);
                    
                    // 如果还有剩余列，新增一页
                    if (i + 3 < totalColumns) {
                        document.newPage();
                    }
                }
                
                boreholeCount++;
                long currentTime = System.currentTimeMillis();
                double avgTimePerBorehole = (currentTime - photoProcessStartTime) / (double)boreholeCount;
                log.info("完成处理钻孔 {}/{}: {}, 照片数: {}, 平均每个钻孔耗时: {:.2f}ms", 
                        boreholeCount, totalBoreholes, boreholeCode, photos.size(), avgTimePerBorehole);
                // 每个钻孔的新页面，除非是最后一个钻孔
                if (boreholeCount < totalBoreholes) {
                    document.newPage();
                }
            }
            
            // 关闭文档和写入器
            document.close();
            writer.close();
            long endTime = System.currentTimeMillis();
            log.info("PDF文档生成完成, 文件大小: {}KB, 总耗时: {}ms", outputFile.length()/1024, endTime - startTime);
        } catch (Exception e) {
            // 确保在发生异常时删除临时文件
            if (outputFile.exists()) {
                outputFile.delete();
            }
            log.error("生成PDF文件时发生错误", e);
            throw new IOException("生成PDF文件时发生错误", e);
        } finally {
            // 清理图片缓存，释放内存
            // 注意：如果需要连续生成多个PDF，可以注释掉这行，让缓存在多次调用之间共享
            // clearImageCache();
        }
        
        return outputFile;
    }
    
    /**
     * 从照片映射中预加载所有图片
     * 优化版本：提供更详细的日志记录，并过滤无效路径
     * 
     * @param photosMap 钻孔照片映射
     * @param width 目标宽度
     * @param height 目标高度
     */
    private static void preloadImagesFromMap(Map<String, List<FullPhotoDto>> photosMap, int width, int height) {
        long startTime = System.currentTimeMillis();
        
        if (photosMap == null || photosMap.isEmpty()) {
            log.info("照片映射为空，无需预加载");
            return;
        }
        
        log.info("开始从照片映射中收集图片路径，钻孔数量: {}", photosMap.size());
        
        // 收集所有需要预加载的图片路径
        List<String> imagePaths = new java.util.ArrayList<>();
        int totalHoles = photosMap.size();
        int totalPhotos = 0;
        int invalidPaths = 0;
        
        for (Map.Entry<String, List<FullPhotoDto>> entry : photosMap.entrySet()) {
            String holeId = entry.getKey();
            List<FullPhotoDto> photos = entry.getValue();
            
            if (photos == null || photos.isEmpty()) {
                log.debug("钻孔 {} 没有照片", holeId);
                continue;
            }
            
            int validPhotosInHole = 0;
            for (FullPhotoDto photo : photos) {
                if (photo != null && photo.getUrl() != null && !photo.getUrl().isEmpty()) {
                    // 检查文件是否存在
                    File imageFile = new File(photo.getUrl());
                    if (imageFile.exists() && imageFile.isFile() && imageFile.length() > 0) {
                        imagePaths.add(photo.getUrl());
                        validPhotosInHole++;
                    } else {
                        log.warn("钻孔 {} 的照片文件不存在或无效: {}", holeId, photo.getUrl());
                        invalidPaths++;
                    }
                } else {
                    invalidPaths++;
                }
            }
            
            totalPhotos += photos.size();
            log.debug("钻孔 {} 有 {} 张有效照片，共 {} 张照片", holeId, validPhotosInHole, photos.size());
        }
        
        log.info("照片路径收集完成，统计信息:");
        log.info("- 总钻孔数: {} 个", totalHoles);
        log.info("- 总照片数: {} 张", totalPhotos);
        log.info("- 有效照片数: {} 张", imagePaths.size());
        log.info("- 无效照片数: {} 张", invalidPaths);
        log.info("- 路径收集耗时: {}ms", System.currentTimeMillis() - startTime);
        
        // 预加载图片
        if (!imagePaths.isEmpty()) {
            preloadImages(imagePaths, width, height);
        } else {
            log.warn("没有找到有效的照片路径，跳过预加载");
        }
    }


    /**
     * 根据给定的宽度和高度拉伸图片，并返回字节数组
     * 注意：此方法保留用于兼容性，新代码应使用resizeImageOptimized
     *
     * @param imagePath 图片路径
     * @param width     目标宽度（像素）
     * @param height    目标高度（像素）
     * @return 生成的字节数组
     * @throws IOException 图片读取和处理异常
     */
    public static byte[] resizeImage(String imagePath, int width, int height) throws IOException {
        long startTime = System.currentTimeMillis();
        log.info("开始处理图片(旧方法): {}, 目标尺寸: {}x{}", imagePath, width, height);
        
        try {
            // 读取图片文件
            BufferedImage originalImage = ImageIO.read(new File(imagePath));
            // 获取原始图片的宽高
            int originalWidth = originalImage.getWidth();
//            int originalHeight = originalImage.getHeight();

        int scaleHeight = (int) (((double) height /width)*originalWidth);

        // 创建一个新的图片缓冲区，按照指定的宽高调整
        BufferedImage resizedImage = new BufferedImage(originalWidth, scaleHeight, originalImage.getType());
        // 获取图形上下文并进行拉伸操作
        Graphics2D g2d = resizedImage.createGraphics();
        // 设置抗锯齿效果，提高图像质量
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        // 绘制拉伸后的图片
        g2d.drawImage(originalImage, 0, 0, originalWidth, scaleHeight, null);
        g2d.dispose();  // 释放资源
        // 将调整后的图像写入字节数组
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, "png", baos);  // 输出为jpg格式，你可以选择其他格式
        baos.flush();
        byte[] imageBytes = baos.toByteArray();
        baos.close();
        
        long endTime = System.currentTimeMillis();
        log.info("图片处理完成(旧方法): {}, 耗时: {}ms", imagePath, endTime - startTime);
        return imageBytes;
        } catch (Exception e) {
            log.error("处理图片时发生错误(旧方法): {}, 耗时: {}ms, 错误信息: {}", imagePath, System.currentTimeMillis() - startTime, e.getMessage());
            throw new IOException("处理图片时发生错误: " + imagePath, e);
        }
    }
    
    /**
     * 优化版的图片处理方法，直接返回iText的Image对象，减少内存使用
     * 性能优化点：
     * 1. 使用LRU图片缓存，自动淘汰最近最少使用的图片
     * 2. 直接返回Image对象，避免中间字节数组转换
     * 3. 使用更高效的图片缩放算法
     * 4. 使用JPEG格式而非PNG，减少内存占用
     * 5. 使用try-with-resources自动关闭资源
     * 6. 添加异常处理，提高稳定性
     * 7. 添加图片尺寸检查，避免不必要的缩放操作
     *
     * @param imagePath 图片路径
     * @param width     目标宽度（像素）
     * @param height    目标高度（像素）
     * @return iText的Image对象，已设置好尺寸
     * @throws IOException 图片处理异常
     * @throws DocumentException PDF文档异常
     */
    public static Image resizeImageOptimized(String imagePath, int width, int height) throws IOException, DocumentException {
        long startTime = System.currentTimeMillis();
        
        // 生成缓存键
        String cacheKey = imagePath + "_" + width + "_" + height;
        
        // 检查缓存中是否已有处理过的图片
        synchronized (IMAGE_CACHE) {
            Image cachedImage = IMAGE_CACHE.get(cacheKey);
            if (cachedImage != null) {
                log.debug("缓存命中: {}, 耗时: {}ms", imagePath, System.currentTimeMillis() - startTime);
                return cachedImage;
            }
        }
        
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            throw new IOException("图片文件不存在: " + imagePath);
        }
        
        // 获取文件大小，用于日志记录
        long fileSize = imageFile.length() / 1024; // KB
        
        // 使用缓存的方式读取图片，减少内存使用
        try (FileInputStream fis = new FileInputStream(imageFile);
             BufferedInputStream bis = new BufferedInputStream(fis, 16384)) { // 增大缓冲区
            
            // 读取原始图片
            BufferedImage originalImage = ImageIO.read(bis);
            if (originalImage == null) {
                throw new IOException("无法读取图片文件: " + imagePath);
            }
            
            // 获取原始尺寸
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            
            // 计算目标高度，保持宽高比
            int targetHeight = (int)(((double)height / width) * originalWidth);
            
            // 检查是否需要缩放
            // 如果原始尺寸与目标尺寸相差不大（误差在5%以内），直接使用原图
            boolean skipResize = Math.abs(originalWidth - width) < width * 0.05 && 
                                Math.abs(originalHeight - height) < height * 0.05;
            
            BufferedImage processedImage;
            if (skipResize) {
                log.debug("跳过缩放处理，原始尺寸({}x{})与目标尺寸({}x{})相近: {}", 
                        originalWidth, originalHeight, width, height, imagePath);
                processedImage = originalImage;
            } else {
                // 创建缩放后的图片，使用TYPE_INT_RGB减少内存占用
                processedImage = new BufferedImage(originalWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                
                // 获取图形上下文并设置高质量缩放
                Graphics2D g2d = processedImage.createGraphics();
                
                // 设置渲染提示，平衡质量和性能
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // 绘制缩放后的图片
                g2d.drawImage(originalImage, 0, 0, originalWidth, targetHeight, null);
                g2d.dispose();
                
                // 释放原始图片资源
                originalImage.flush();
            }
            
            // 将处理后的图片直接转换为iText的Image对象
            ByteArrayOutputStream baos = new ByteArrayOutputStream(32768); // 预分配更大的缓冲区
            
            // 使用JPEG格式，压缩率0.85，平衡质量和文件大小
            javax.imageio.ImageWriter writer = javax.imageio.ImageIO.getImageWritersByFormatName("jpeg").next();
            javax.imageio.ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(0.85f);
            
            javax.imageio.stream.ImageOutputStream ios = javax.imageio.ImageIO.createImageOutputStream(baos);
            writer.setOutput(ios);
            writer.write(null, new javax.imageio.IIOImage(processedImage, null, null), param);
            writer.dispose();
            ios.close();
            
            // 创建iText的Image对象
            Image pdfImage = Image.getInstance(baos.toByteArray());
            pdfImage.scaleAbsolute(width, height);
            
            // 将处理后的图片添加到缓存
            synchronized (IMAGE_CACHE) {
                IMAGE_CACHE.put(cacheKey, pdfImage);
            }
            
            // 清理资源
            baos.close();
            processedImage.flush();
            
            long processingTime = System.currentTimeMillis() - startTime;
            log.debug("图片处理完成: {}, 文件大小: {}KB, 原始尺寸: {}x{}, 目标尺寸: {}x{}, 耗时: {}ms", 
                    imagePath, fileSize, originalWidth, originalHeight, width, height, processingTime);
            
            return pdfImage;
        } catch (Exception e) {
            // 处理异常，确保不会因为单个图片处理失败而影响整个PDF生成
            throw new IOException("处理图片时发生错误: " + imagePath, e);
        }
    }


    public static byte[] createImageWithText(int width, int height, String text) throws IOException {
        // 创建一个指定大小的透明图片（RGBA模式）
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        // 获取图像的 Graphics2D 对象，以便绘制
        Graphics2D g2d = image.createGraphics();

        // 设置背景透明
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(0, 0, 0, 0));  // 透明背景
        g2d.fillRect(0, 0, width, height);

        // 设置字体颜色为红色
        g2d.setColor(Color.RED);

        // 设置字体和大小

        java. awt.Font font = new java. awt.Font("STSong-Light", java.awt.Font.BOLD, 12);
        g2d.setFont(font);

        // 获取文字的宽高，以便居中
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getHeight();

        // 计算文字绘制的起始位置，确保文字居中
        int x = (width - textWidth) / 2;
        int y = (height - textHeight) / 2 + fm.getAscent();

        // 在图像中间绘制文字
        g2d.drawString(text, x, y);

        // 释放资源
        g2d.dispose();

        // 将图片转换为字节数组并返回
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        return baos.toByteArray();
    }


}
