package com.utum.common.utils;


import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author : huangboran
 * @date : 2024-11-07-9:45
 * @description : Jasper报表导出工具
 **/
public class JasperUtil {

    private static final String BOREHOLE_FRAME_UUID = "a1b2c3d4-e5f6-7890-abcd-ef1234567890";
    private static final String BOREHOLE_COMPONENT_UUID = "46a33a40-9ca6-4b0b-b9bb-a5e46ea0e332";
    private static final int BOREHOLE_DETAIL_HEIGHT = 390;
    private static final int BOREHOLE_DETAIL_ROW_HEIGHT = 30;
    private static final Set<String> BOREHOLE_TEMPLATE_FILE_NAMES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList(
                    "borehole_field_logging.jrxml",
                    "borehole_field_logging_adjustment.jrxml"
            ))
    );
    private static final String[] BOREHOLE_FOOTER_VERTICAL_LINE_UUIDS = {
            "d1e2f3a4-b5c6-7890-def1-234567890abc",
            "e2f3a4b5-c6d7-8901-efa2-34567890abcd",
            "f3a4b5c6-d7e8-9012-fab3-4567890abcde",
            "a4b5c6d7-e8f9-0123-abc4-567890abcdef",
            "b5c6d7e8-f9a0-1234-bcd5-67890abcdef0",
            "c6d7e8f9-a0b1-2345-cde6-7890abcdef01",
            "d7e8f9a0-b1c2-3456-def7-890abcdef012",
            "e8f9a0b1-c2d3-4567-efa8-90abcdef0123",
            "f9a0b1c2-d3e4-5678-fab9-0abcdef01234",
            "a0b1c2d3-e4f5-6789-abca-bcdef0123456",
            "b1c2d3e4-f5a6-7890-bcdb-cdef01234567",
            "c2d3e4f5-a6b7-8901-cdec-def012345678",
            "d3e4f5a6-b7c8-9012-dedd-ef0123456789"
    };

    /**
     *  导出单个excel文件
     * @param sourceFile 源文件jrxml模版文件
     * @param outputStream 输出流
     * @param params 模版参数
     * @param dataSource 模版集合参数
     */
    public static void exportToExcel(File sourceFile, OutputStream outputStream, Map<String, Object> params, JRBeanCollectionDataSource dataSource ){
        try {
            //获取源文件输入流
            JasperReport jasperReport = compileJasperReport(sourceFile);
            // 填充报表
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);
            // 创建XLSX导出器
            JRXlsxExporter xlsExporter = new JRXlsxExporter();
            // 设置导出器输入和输出
            xlsExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            xlsExporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));

            // 设置XLSX报表配置
            SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
            // 根据需要设置其他配置，比如是否自动调整行高、是否检测单元格类型等
            configuration.setDetectCellType(true);
            configuration.setCollapseRowSpan(false);
            xlsExporter.setConfiguration(configuration);
            // 导出报表
            xlsExporter.exportReport();
        } catch (JRException e) {
            e.printStackTrace();
        }
    }




    /**
     *  导出单个pdf文件
     * @param sourceFile 源文件jrxml模版文件
     * @param outputStream 输出流
     * @param params 模版参数
     * @param dataSource 模版集合参数
     */
    public static void exportToPdf(File sourceFile, OutputStream outputStream, Map<String, Object> params, JRBeanCollectionDataSource dataSource ) throws FileNotFoundException {
        try {
            //获取源文件输入流
            JasperReport jasperReport = compileJasperReport(sourceFile);
            // 填充报表
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
        } catch (JRException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取PDFJasperPrint
     * @param sourceFile 源文件jrxml模版文件
     * @param params 模版参数
     * @param dataSource 模版集合参数
     * @return
     * @throws FileNotFoundException
     */
    public static JasperPrint getJasperPrint(File sourceFile, Map<String, Object> params, JRBeanCollectionDataSource dataSource ) throws FileNotFoundException {
        try {
            //获取源文件输入流
            JasperReport jasperReport = compileJasperReport(sourceFile);
            // 填充报表
           return JasperFillManager.fillReport(jasperReport, params, dataSource);
        } catch (JRException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 批量导出多个PDF模版
     * @param jasperPrintList 模版生成打印的文件
     * @param outputStream 输出流
     */
    public static void exportToPdfs(List<JasperPrint> jasperPrintList, OutputStream outputStream  ) {
        try {
         JRPdfExporter exporter = new JRPdfExporter();
         exporter.setParameter(JRExporterParameter.JASPER_PRINT_LIST, jasperPrintList);
         exporter.setParameter(JRExporterParameter.OUTPUT_STREAM, outputStream);
         exporter.exportReport();
    } catch (JRException e) {
        e.printStackTrace();
    }

    }

    /**
     * 批量导出多个Excel模版
     * @param jasperPrintList 模版生成打印的文件
     * @param sheetsNames sheet列表名称
     * @param outputStream 输出流
     */
    public static void exportToExcels(List<JasperPrint> jasperPrintList, OutputStream outputStream ,List<String> sheetsNames ) {
        try {
            JRXlsxExporter xlsExporter = new JRXlsxExporter();
            // 设置导出器输入和输出
            xlsExporter.setExporterInput(SimpleExporterInput.getInstance(jasperPrintList));
            xlsExporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
            SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
            String [] dNames =  sheetsNames.toArray(new String[0]);
            configuration.setSheetNames(dNames);
            xlsExporter.setConfiguration(configuration);
            xlsExporter.exportReport();
        } catch (JRException e) {
            e.printStackTrace();
        }

    }

    /**
     * 仅在内存中修正钻孔编录模板，避免修改磁盘上的上传文件。
     */
    private static JasperReport compileJasperReport(File sourceFile) throws JRException {
        if (sourceFile == null) {
            throw new JRException("模板文件为空");
        }
        if (!sourceFile.exists()) {
            throw new JRException("模板文件不存在: " + sourceFile.getAbsolutePath());
        }
        if (!shouldApplyBoreholeSanitizer(sourceFile)) {
            return JasperCompileManager.compileReport(sourceFile.getAbsolutePath());
        }
        try {
            byte[] raw = Files.readAllBytes(sourceFile.toPath());
            String content = new String(raw, StandardCharsets.UTF_8);
            String updated = sanitizeBoreholeFieldLoggingTemplateContent(content);
            if (!updated.equals(content)) {
                return JasperCompileManager.compileReport(
                        new ByteArrayInputStream(updated.getBytes(StandardCharsets.UTF_8))
                );
            }
        } catch (Exception ignored) {
            // 回退到原始模板编译，保证导出流程不中断
        }
        return JasperCompileManager.compileReport(sourceFile.getAbsolutePath());
    }

    private static boolean shouldApplyBoreholeSanitizer(File sourceFile) {
        return sourceFile != null && BOREHOLE_TEMPLATE_FILE_NAMES.contains(sourceFile.getName());
    }

    private static String sanitizeBoreholeFieldLoggingTemplateContent(String content) {
        if (content == null
                || !content.contains(BOREHOLE_FRAME_UUID)
                || !content.contains(BOREHOLE_COMPONENT_UUID)
                || !content.contains("<jr:table")) {
            return content;
        }
        String updated = content;
        // 修复极端情况下被错误替换后的残留占位符
        updated = updated.replaceAll("(?m)^\\s*\\$1330\"\\s+uuid=\"" + BOREHOLE_FRAME_UUID + "\">\\s*$",
                "                <reportElement x=\"0\" y=\"0\" width=\"802\" height=\"" + BOREHOLE_DETAIL_HEIGHT + "\" uuid=\"" + BOREHOLE_FRAME_UUID + "\">");
        updated = updated.replaceAll("(?m)^\\s*\\$1330\"\\s+isPrintInFirstWholeBand=\"(?:true|false)\"\\s+uuid=\"" + BOREHOLE_COMPONENT_UUID + "\">\\s*$",
                "                    <reportElement stretchType=\"ContainerHeight\" isPrintRepeatedValues=\"false\" x=\"0\" y=\"0\" width=\"802\" height=\"" + BOREHOLE_DETAIL_HEIGHT + "\" isPrintInFirstWholeBand=\"true\" uuid=\"" + BOREHOLE_COMPONENT_UUID + "\">");
        updated = updated.replaceAll("(?m)^\\s*\\$1330\">\\s*$", "\t<detail>\n\t\t<band height=\"" + BOREHOLE_DETAIL_HEIGHT + "\">");

        // 保持 detail/frame/component 同步高度，避免明细整体被推到下一页
        updated = updated.replaceAll("<detail>\\s*\\R\\s*<band height=\"\\d+\">",
                "<detail>\n\t\t<band height=\"" + BOREHOLE_DETAIL_HEIGHT + "\">");
        updated = updated.replaceAll("(?m)^\\s*<reportElement x=\"0\" y=\"0\" width=\"802\" height=\"\\d+\" uuid=\"" + BOREHOLE_FRAME_UUID + "\">\\s*$",
                "                <reportElement x=\"0\" y=\"0\" width=\"802\" height=\"" + BOREHOLE_DETAIL_HEIGHT + "\" uuid=\"" + BOREHOLE_FRAME_UUID + "\">");
        updated = updated.replaceAll("(?m)^\\s*<reportElement stretchType=\"ContainerHeight\" isPrintRepeatedValues=\"false\" x=\"0\" y=\"0\" width=\"802\" height=\"\\d+\" isPrintInFirstWholeBand=\"(?:true|false)\" uuid=\"" + BOREHOLE_COMPONENT_UUID + "\">\\s*$",
                "                    <reportElement stretchType=\"ContainerHeight\" isPrintRepeatedValues=\"false\" x=\"0\" y=\"0\" width=\"802\" height=\"" + BOREHOLE_DETAIL_HEIGHT + "\" isPrintInFirstWholeBand=\"true\" uuid=\"" + BOREHOLE_COMPONENT_UUID + "\">");
        updated = updated.replaceAll("<jr:detailCell style=\"Table 1_TD\" height=\"\\d+\">",
                "<jr:detailCell style=\"Table 1_TD\" height=\"" + BOREHOLE_DETAIL_ROW_HEIGHT + "\">");
        updated = updated.replaceAll("(<reportElement positionType=\"Float\" stretchType=\"RelativeToBandHeight\" x=\"0\" y=\"0\" width=\"\\d+\" height=\")\\d+(\" isPrintWhenDetailOverflows=\"true\" uuid=\")",
                "$1" + BOREHOLE_DETAIL_ROW_HEIGHT + "$2");
        // 移除页脚中手工竖线，避免侵占上一页空间与底线错位
        for (String uuid : BOREHOLE_FOOTER_VERTICAL_LINE_UUIDS) {
            updated = updated.replaceAll("(?s)\\s*<line>\\s*<reportElement[^>]*uuid=\"" + uuid + "\"[^>]*>.*?</line>", "");
        }
        return updated;
    }

}
