package com.utum.transfer.domain.dto.pdf.resolver;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.NumberUtil;
import com.itextpdf.awt.FontMapper;
import com.itextpdf.awt.PdfGraphics2D;
import com.itextpdf.text.Font;
import com.itextpdf.text.*;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.*;
import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.domain.ZkSampling;
import com.utum.transfer.domain.dto.boreholeLog.DescriptionSkewLineInfo;
import com.utum.transfer.domain.dto.boreholeLog.DrillLogDataDTO;
import com.utum.transfer.domain.dto.boreholeLog.DrillStratumDTO;
import com.utum.transfer.domain.dto.pdf.PdfConsumerD;
import com.utum.transfer.utils.SPTCorrectionUtils;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.Image;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class PdfTypeRoadResolver extends PdfBaseResolver {

    private static BaseFont stSongBaseFont = null;

    private static java.awt.Font font;

    // 创建不同大小的字体
    private static java.awt.Font font7;
    private static java.awt.Font font6_5;
    private static java.awt.Font font6;
    private static java.awt.Font font5_5;
    private static java.awt.Font font5;
    private static java.awt.Font font4_5;
    private static java.awt.Font font4;

    static {
        InputStream is = PdfTypeRoadResolver.class.getClassLoader().getResourceAsStream("fonts/STSong.ttf");
        try {
            java.awt.Font font1 = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, is);
            font7 = font1.deriveFont(7f);
            font6_5 = font1.deriveFont(6.5f);
            font6 = font1.deriveFont(6f);
            font5_5 = font1.deriveFont(5.5f);
            font5 = font1.deriveFont(5f);
            font4_5 = font1.deriveFont(4.5f);
            font4 = font1.deriveFont(4f);
            
            // 默认使用字体大小7，后续会根据比例动态调整
            font = font7;
        } catch (Exception e) {
            font = new java.awt.Font("华文宋体", java.awt.Font.PLAIN, 7);
            throw new RuntimeException(e);
        }
    }


    private List<DrillLogDataDTO> data;
    private Boolean isCoordinateReversed;

    private Document document;
    private PdfWriter writer;
    private BaseFont baseFont;
    private BaseFont songBaseFont;
    private Font fontChina18 = null;
    private Font fontChina10 = null;
    private Font fontChina8 = null;
    private FontMapper fontMapper;

    private Graphics2D g2d;
    private PdfContentByte canvas;
    private PdfTemplate template;

    /**
     * 比例  1:300 则为10  1:150 则为 20  1:400 7.5
     */
    private final double ratio = 7.5;
//    private final double ratio = 10;

    public PdfTypeRoadResolver(List<DrillLogDataDTO> data) {
        this.data = data;
    }


    public PdfTypeRoadResolver(List<DrillLogDataDTO> data, Boolean isCoordinateReversed) {
        this.isCoordinateReversed = isCoordinateReversed;
        this.data = data;
    }

    @Override
    public void handle(PdfConsumerD d) throws Exception {


        document = d.getDocument();
        baseFont = d.getBaseFont();
        songBaseFont = getSTSongBaseFont();

        fontMapper = new FontMapper() {

            @Override
            public BaseFont awtToPdf(java.awt.Font font) {
                if (font.getName().equals("华文宋体")) {
                    return songBaseFont;
                }
                return baseFont;
            }

            @Override
            public java.awt.Font pdfToAwt(BaseFont font, int size) {
                return null;
            }
        };

        writer = d.getWriter();
        fontChina18 = new Font(d.getBaseFont(), 18);
        fontChina10 = new Font(d.getBaseFont(), 10);
        fontChina10.setColor(96, 96, 96);
        fontChina8 = new Font(d.getBaseFont(), 8);
        fontChina8.setColor(96, 96, 96);


        float width = PageSize.A4.getWidth();
        float height = PageSize.A4.getHeight();


        try {
            for (int i = 0; i < data.size(); i++) {
                canvas = writer.getDirectContent();
                template = canvas.createTemplate(width, height);   //绘制图形模板
                g2d = new PdfGraphics2D(template, width, height, fontMapper); //绘图接口，继承自Graphics2D

                if (i > 0) {
                    document.newPage();
                }
//		        addRuleLine();

                writeData(data.get(i), i + 1, data.size());
            }
        } catch (Exception e) {
            log.error("pdf数据处理失败======》", e);
            throw e;
        }
    }

    private BaseFont getSTSongBaseFont() {

        if (stSongBaseFont == null) {
            File dest = null;
            try {
                dest = File.createTempFile("itext2pdf_STSong", ".ttf");
                URL resource = PdfTypeRoadResolver.class.getClassLoader().getResource("fonts/STSong.ttf");

                InputStream is = PdfTypeRoadResolver.class.getClassLoader().getResourceAsStream("fonts/STSong.ttf");

                FileUtil.writeFromStream(is, dest);
                stSongBaseFont = BaseFont.createFont(dest.getAbsolutePath(), BaseFont.IDENTITY_H, true);

            } catch (Exception e) {
                log.error("加载字体失败", e);

            } finally {
                if (dest != null) {
                    boolean delete = dest.delete();
                }
            }
        }

        return stSongBaseFont;
    }

    private void writeData(DrillLogDataDTO dto, Integer current, Integer total) throws Exception {
        // 计算最大钻孔深度，用于确定比例
        double maxDepth = 0;
        if (dto.getStratums() != null && !dto.getStratums().isEmpty()) {
            for (DrillStratumDTO stratum : dto.getStratums()) {
                if (stratum.getDepth() != null && stratum.getDepth() > maxDepth) {
                    maxDepth = stratum.getDepth();
                }
            }
        }
        
        // 根据最大深度计算比例系数
        int ratio = calculateRatio(maxDepth);
        
        // 设置当前使用的字体
        font = getFontByRatio(ratio);
        
        String title = dto.getTitle();
        drawOutLine();
        canvas.addTemplate(template, 0, 0);

        addBlankRow(20);

        createTitle(title, current, total);
        createHeader(dto);
        
        // 更新表头中的比例显示
        createTableHeader(ratio);
        
        // 当前纵坐标
        createMainTable(dto, ratio);

        // 画地层编号
        drawStratumCode(dto);
        //画时代
        drawAge(dto);
        //
        //画层底高程
        drawElevation(dto);

        //画层底深度线
        drawBottomLines(dto);

        //画分层厚度线
        drawThicknessLines(dto);

        //画采取率
        drawRecoveryLines(dto);

        //画地质图
        drawStratumPic(dto);

        //画地层描述
        drawDescriptionUseSkewLine(dto);

//        drawStableWaterInfo(dto);

        drawInfo4InSituTest(dto, ratio);

        drawSamplingInfo(dto, ratio);
    }

    private final int range = 30;         // 一个大刻度尺高度
    private final int stHeight = 253;     // 开始高度
    private final int stLeftX = 36;       // 表格左侧边线x坐标位置
    private final int stRightX = 559;     // 表格右侧侧边线x坐标位置

    private void addRuleLine() {
        float width = PageSize.A4.getWidth();
        float height = PageSize.A4.getHeight();
//        System.out.println("A4 =>"+PageSize.A4.getHeight()+","+PageSize.A4.getWidth());

        PdfContentByte canvas = writer.getDirectContent();
        PdfTemplate template = canvas.createTemplate(width, height);   //绘制图形模板
        Graphics2D g2d = new PdfGraphics2D(template, width, height); //绘图接口，继承自Graphics2D
        // 画颜色
//        g2d.setColor(new Color(255, 0, 0));
        // 设置字体大小
        g2d.setFont(new java.awt.Font(null, 0, 8));

        for (int i = 0; i < 19; i++) {
            int _height = stHeight + i * range;
            // 左侧画刻度尺
            g2d.drawString("" + i * 3, stLeftX + (i * 3 < 10 ? -16 : -20), _height + 2);
            g2d.drawLine(stLeftX - 6, _height, stLeftX, _height);
            if (i < 18) {
                g2d.drawLine(stLeftX - 2, _height + range / 2, stLeftX, _height + range / 2);
            }

            // 右侧画刻度尺
            g2d.drawString("" + i * 3, stRightX + 10, _height + 2);
            g2d.drawLine(stRightX, _height, stRightX + 6, _height);
            if (i < 18) {
                g2d.drawLine(stRightX, _height + range / 2, stRightX + 2, _height + range / 2);
            }
        }

        g2d.dispose();
        canvas.addTemplate(template, 0, 0);
    }

    private void createTitle(String title, Integer current, Integer total) throws DocumentException {

        PdfPTable pdfPTable = new PdfPTable(1);
        float[] floats = {1f};
        pdfPTable.setWidths(floats);
        pdfPTable.setWidthPercentage(90);

        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.LEFT | Rectangle.RIGHT | Rectangle.TOP); // 保留上、左、右边框，去除下边框
        cell.setBorderWidth(0.5f);
        cell.setMinimumHeight(40);
        cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPhrase(new Paragraph(title, fontChina18));
        pdfPTable.addCell(cell);

        PdfPTable pdfPTable1 = new PdfPTable(1);
        pdfPTable1.setWidths(floats);
        pdfPTable1.setWidthPercentage(90);

        PdfPCell cell1 = new PdfPCell();
        cell1.setBorder(Rectangle.LEFT | Rectangle.RIGHT | Rectangle.BOTTOM); // 保留下、左、右边框，去除上边框
        cell1.setBorderWidth(0.5f);
        cell1.setMinimumHeight(20);
        cell1.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell1.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell1.setPhrase(new Paragraph("第 " + current + " 页" + " 共 " + total + " 页 ", fontChina10));
        pdfPTable1.addCell(cell1);

        document.add(pdfPTable);
        document.add(pdfPTable1);
    }


    private void createHeader(DrillLogDataDTO dto) throws DocumentException {


        PdfPTable row1 = new PdfPTable(2);
        float[] floats1 = {0.15f, 0.85f};
        row1.setWidths(floats1);
        row1.setWidthPercentage(90);

        PdfPCell r1cell1 = new PdfPCell();
        r1cell1.setBorderWidth(0.5f);
        r1cell1.setMinimumHeight(20);
        r1cell1.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        r1cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
        r1cell1.setPhrase(new Paragraph("工程名称", fontChina10));
        row1.addCell(r1cell1);

        PdfPCell r1cell2 = new PdfPCell();
        r1cell2.setBorderWidth(0.5f);
        r1cell2.setMinimumHeight(20);
        r1cell2.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        r1cell2.setHorizontalAlignment(Element.ALIGN_LEFT);
        r1cell2.setPhrase(new Paragraph(text(dto.getProjectName()), fontChina10));
        row1.addCell(r1cell2);


        PdfPTable row2 = new PdfPTable(6);
        float[] floats2 = {0.15f, 0.15f, 0.1f, 0.25f, 0.15f, 0.2f};
        row2.setWidths(floats2);
        row2.setWidthPercentage(90);

        PdfPCell r2cell1 = new PdfPCell();
        r2cell1.setBorderWidth(0.5f);
        r2cell1.setMinimumHeight(20);
        r2cell1.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        r2cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
        r2cell1.setPhrase(new Paragraph("钻孔编号", fontChina10));
        row2.addCell(r2cell1);

        PdfPCell r2cell2 = new PdfPCell();
        r2cell2.setBorderWidth(0.5f);
        r2cell2.setMinimumHeight(20);
        r2cell2.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        r2cell2.setHorizontalAlignment(Element.ALIGN_LEFT);
        r2cell2.setPhrase(new Paragraph(text(dto.getBoreholeNumber()), fontChina10));
        row2.addCell(r2cell2);

        PdfPCell r2cell3 = new PdfPCell();
        r2cell3.setBorderWidth(0.5f);
        r2cell3.setMinimumHeight(20);
        r2cell3.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        r2cell3.setHorizontalAlignment(Element.ALIGN_CENTER);
        r2cell3.setPhrase(new Paragraph("里程", fontChina10));
        row2.addCell(r2cell3);

        PdfPCell r2cell4 = new PdfPCell();
        r2cell4.setBorderWidth(0.5f);
        r2cell4.setMinimumHeight(20);
        r2cell4.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        r2cell4.setHorizontalAlignment(Element.ALIGN_CENTER);
        r2cell4.setPhrase(new Paragraph(text(dto.getStationName()), fontChina10));
        row2.addCell(r2cell4);

        PdfPCell r2cell5 = new PdfPCell();
        r2cell5.setBorderWidth(0.5f);
        r2cell5.setMinimumHeight(20);
        r2cell5.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        r2cell5.setHorizontalAlignment(Element.ALIGN_CENTER);
        r2cell5.setPhrase(new Paragraph("钻孔类型", fontChina10));
        row2.addCell(r2cell5);

        PdfPCell r2cell6 = new PdfPCell();
        r2cell6.setBorderWidth(0.5f);
        r2cell6.setMinimumHeight(20);
        r2cell6.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        r2cell6.setHorizontalAlignment(Element.ALIGN_CENTER);
        r2cell6.setPhrase(new Paragraph(text(dto.getBoreType()), fontChina10));
        row2.addCell(r2cell6);

        document.add(row1);
        document.add(row2);


        PdfPTable pdfPTable = new PdfPTable(8);


        float[] floats = {0.15f, 0.1f, 0.05f, 0.15f, 0.1f, 0.15f, 0.2f, 0.1f};
        pdfPTable.setWidths(floats);
        pdfPTable.setWidthPercentage(90);// 表格宽度为100%

        PdfPCell cell11 = new PdfPCell();
        cell11.setBorderWidth(0.5f);
        cell11.setMinimumHeight(20);
        cell11.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell11.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell11.setPhrase(new Paragraph("孔口高程(m)", fontChina10));
        pdfPTable.addCell(cell11);

        PdfPCell cell12 = new PdfPCell();
        cell12.setBorderWidth(0.5f);
        cell12.setMinimumHeight(20);
        cell12.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell12.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell12.setPhrase(new Paragraph(text(dto.getOrificeElevation()), fontChina10));
        pdfPTable.addCell(cell12);

        PdfPCell cell13 = new PdfPCell();
        cell13.setBorderWidth(0.5f);
        cell13.setMinimumHeight(20);
        cell13.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell13.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell13.setPhrase(new Paragraph("坐\n标\n(m)", fontChina10));
        cell13.setRowspan(2);
        pdfPTable.addCell(cell13);

        PdfPCell cell14 = new PdfPCell();
        cell14.setBorderWidth(0.5f);
        cell14.setMinimumHeight(20);
        cell14.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell14.setHorizontalAlignment(Element.ALIGN_CENTER);
        if (isCoordinateReversed != null && isCoordinateReversed) {
            cell14.setPhrase(new Paragraph(prefixedText("X=", dto.getY()), fontChina10));
        } else {
            cell14.setPhrase(new Paragraph(prefixedText("X=", dto.getX()), fontChina10));
        }

        pdfPTable.addCell(cell14);

        PdfPCell cell15 = new PdfPCell();
        cell15.setBorderWidth(0.5f);
        cell15.setMinimumHeight(20);
        cell15.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell15.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell15.setPhrase(new Paragraph("开工日期", fontChina10));
        pdfPTable.addCell(cell15);

        PdfPCell cell16 = new PdfPCell();
        cell16.setBorderWidth(0.5f);
        cell16.setMinimumHeight(20);
        cell16.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell16.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell16.setPhrase(new Paragraph(text(dto.getStartDate()), fontChina10));
        pdfPTable.addCell(cell16);

        PdfPCell cell17 = new PdfPCell();
        cell17.setBorderWidth(0.5f);
        cell17.setMinimumHeight(20);
        cell17.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell17.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell17.setPhrase(new Paragraph("初见水位深度(m)", fontChina10));
        pdfPTable.addCell(cell17);

        PdfPCell cell18 = new PdfPCell();
        cell18.setBorderWidth(0.5f);
        cell18.setMinimumHeight(20);
        cell18.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell18.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell18.setPhrase(new Paragraph(text(dto.getInitialWaterLevelDepth()), fontChina10));
        pdfPTable.addCell(cell18);


        PdfPCell cell21 = new PdfPCell();
        cell21.setBorderWidth(0.5f);
        cell21.setMinimumHeight(20);
        cell21.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell21.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell21.setPhrase(new Paragraph("孔口直径(mm)", fontChina10));
        pdfPTable.addCell(cell21);

        PdfPCell cell22 = new PdfPCell();
        cell22.setBorderWidth(0.5f);
        cell22.setMinimumHeight(20);
        cell22.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell22.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell22.setPhrase(new Paragraph(text(dto.getHoleDiameter()), fontChina10));
        pdfPTable.addCell(cell22);

        PdfPCell cell24 = new PdfPCell();
        cell24.setBorderWidth(0.5f);
        cell24.setMinimumHeight(20);
        cell24.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell24.setHorizontalAlignment(Element.ALIGN_CENTER);
        if (isCoordinateReversed != null && isCoordinateReversed) {
            cell24.setPhrase(new Paragraph(prefixedText("Y=", dto.getX()), fontChina10));
        } else {
            cell24.setPhrase(new Paragraph(prefixedText("Y=", dto.getY()), fontChina10));
        }
        pdfPTable.addCell(cell24);

        PdfPCell cell25 = new PdfPCell();
        cell25.setBorderWidth(0.5f);
        cell25.setMinimumHeight(20);
        cell25.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell25.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell25.setPhrase(new Paragraph("竣工日期", fontChina10));
        pdfPTable.addCell(cell25);

        PdfPCell cell26 = new PdfPCell();
        cell26.setBorderWidth(0.5f);
        cell26.setMinimumHeight(20);
        cell26.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell26.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell26.setPhrase(new Paragraph(text(dto.getEndDate()), fontChina10));
        pdfPTable.addCell(cell26);

        PdfPCell cell27 = new PdfPCell();
        cell27.setBorderWidth(0.5f);
        cell27.setMinimumHeight(20);
        cell27.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell27.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell27.setPhrase(new Paragraph("稳定水位深度(m)", fontChina10));
        pdfPTable.addCell(cell27);

        PdfPCell cell28 = new PdfPCell();
        cell28.setBorderWidth(0.5f);
        cell28.setMinimumHeight(20);
        cell28.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell28.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell28.setPhrase(new Paragraph(text(dto.getFixedWaterLevelDepth()), fontChina10));
        pdfPTable.addCell(cell28);

        document.add(pdfPTable);


    }

    private void createTableHeader(int ratio) throws DocumentException {
        // 计算比例尺文本
        String scaleText = "柱状图\n1：";
        if (ratio == 15 || ratio == 13) {
            scaleText += "200\n";
        } else if (ratio == 10 || ratio == 9) {
            scaleText += "300\n";
        } else if (ratio == 8 || ratio == 7) {
            scaleText += "400\n";
        } else {
            scaleText += "500\n";
        }
        
        PdfPTable table = new PdfPTable(10);
        float[] floats = {0.08f, 0.12f, 0.07f, 0.07f, 0.07f, 0.07f, 0.1f, 0.22f, 0.1f, 0.1f};
        table.setWidths(floats);
        table.setWidthPercentage(90);// 表格宽度为100%

        PdfPCell cell1 = new PdfPCell();
        cell1.setBorderWidth(0.5f);
        cell1.setMinimumHeight(60);
        cell1.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell1.setPhrase(new Paragraph("地\n层\n编\n号", fontChina10));
        table.addCell(cell1);

        PdfPCell cell2 = new PdfPCell();
        cell2.setBorderWidth(0.5f);
        cell2.setMinimumHeight(60);
        cell2.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell2.setPhrase(new Paragraph("时\n代\n成\n因", fontChina10));
        table.addCell(cell2);

        PdfPCell cell3 = new PdfPCell();
        cell3.setBorderWidth(0.5f);
        cell3.setMinimumHeight(60);
        cell3.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell3.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell3.setPhrase(new Paragraph("层\n底\n高\n程\n(m)", fontChina10));
        table.addCell(cell3);

//        PdfPCell cell4 = new PdfPCell();
//        cell4.setBorderWidth(0.5f);
//        cell4.setMinimumHeight(60);
//        cell4.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
//        cell4.setHorizontalAlignment(Element.ALIGN_CENTER);
//        cell4.setPhrase(new Paragraph("柱状图\n1：300\n", fontChina10));
//        table.addCell(cell4);
        PdfPCell cell4 = new PdfPCell();
        cell4.setBorderWidth(0.5f);
        cell4.setMinimumHeight(60);
        cell4.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell4.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell4.setPhrase(new Paragraph("层\n底\n深\n度\n(m)", fontChina10));
        table.addCell(cell4);

        PdfPCell cell5 = new PdfPCell();
        cell5.setBorderWidth(0.5f);
        cell5.setMinimumHeight(60);
        cell5.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell5.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell5.setPhrase(new Paragraph("分\n层\n厚\n度\n(m)", fontChina10));
        table.addCell(cell5);

        PdfPCell cell6 = new PdfPCell();
        cell6.setBorderWidth(0.5f);
        cell6.setMinimumHeight(60);
        cell6.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell6.setHorizontalAlignment(Element.ALIGN_CENTER);
//        cell6.setPhrase(new Paragraph("标\n贯\n击\n数\n(击)", fontChina10));
        cell6.setPhrase(new Paragraph("采\n取\n率\n%", fontChina10));
        table.addCell(cell6);

        PdfPCell cell7 = new PdfPCell();
        cell7.setBorderWidth(0.5f);
        cell7.setMinimumHeight(60);
        cell7.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell7.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell7.setPhrase(new Paragraph(scaleText, fontChina10));
        table.addCell(cell7);

        PdfPCell cell8 = new PdfPCell();
        cell8.setBorderWidth(0.5f);
        cell8.setMinimumHeight(60);
        cell8.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell8.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell8.setPhrase(new Paragraph("地层描述", fontChina10));
        table.addCell(cell8);

        PdfPCell cell9 = new PdfPCell();
        cell9.setBorderWidth(0.5f);
        cell9.setMinimumHeight(60);
        cell9.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell9.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell9.setPhrase(new Paragraph("取样", fontChina10));
        table.addCell(cell9);

        PdfPCell cell10 = new PdfPCell();
        cell10.setBorderWidth(0.5f);
        cell10.setMinimumHeight(60);
        cell10.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell10.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell10.setPhrase(new Paragraph("标\n贯\n击\n数\n(击)", fontChina10));
        table.addCell(cell10);

        document.add(table);
    }

    /**
     * 表单内部绘图区的顶端
     */
    private float tableTop;

    /**
     * 层底Y坐标
     */
    private List<Float> bottomList;


    /**
     * 主表每列X坐标
     */
    private List<Float> leftList;

    /**
     * 主表每列X坐标
     */
    private List<Float> lengthList;

    /**
     * 创建主要的表格并绘制纵向分隔线，同时计算单元格的坐标信息。
     *
     * @param dto 钻孔日志数据传输对象，包含地层信息用于填充表格。
     * @throws DocumentException 如果添加表格到文档中时发生错误。
     */
    private void createMainTable(DrillLogDataDTO dto, int ratio) throws DocumentException {
        // 创建一个具有10列的表格，并设置各列宽度
        PdfPTable table = new PdfPTable(10);
        float[] floats = {0.08f, 0.12f, 0.07f, 0.07f, 0.07f, 0.07f, 0.1f, 0.22f, 0.1f, 0.1f};
        table.setWidths(floats);
        table.setWidthPercentage(90); // 设置表格宽度为文档宽度的90%

        // 计算表格宽度和起始坐标
        float width = PageSize.A4.getWidth();
        float a4Height = PageSize.A4.getHeight();
        float tableWidth = (float) ((width - 36 - 36) * 0.9);
        tableTop = a4Height - writer.getVerticalPosition(true); // 表格顶部相对于页面顶部的距离
        // 初始化用于存储表格边界的列表
        bottomList = new ArrayList<>();
        leftList = new ArrayList<>();
        lengthList = new ArrayList<>();
        // 计算每一列的宽度和左边距
        for (int i = 0; i < floats.length; i++) {
            float v = floats[i];
            float v1 = v * tableWidth;
            lengthList.add(v1);
            if (i == 0) {
                leftList.add(62.15f); // 第一列的左边距
            } else {
                leftList.add(leftList.get(i - 1) + lengthList.get(i - 1)); // 其他列的左边距基于前一列计算
            }
        }
        // 获取地层数据列表
        List<DrillStratumDTO> stratums = dto.getStratums();
        // 初始化表格内容
        DrillStratumDTO stratum1DTO = stratums.get(0);
        bottomList.add(tableTop + (float) (stratum1DTO.getDepth() * ratio)); // 添加第一个地层的底部位置
        // 添加表格的头部单元格
        for (int i = 0; i < 10; i++) {
            PdfPCell cell = new PdfPCell();
            cell.setBorderWidth(0.5f); // 设置单元格边框宽度
            cell.setMinimumHeight(writer.getVerticalPosition(true) - 60); // 设置单元格最小高度
            table.addCell(cell);
        }
        // 添加表格的主体部分，为每个地层创建单元格并计算其高度
        for (int i = 1; i < stratums.size(); i++) {
            DrillStratumDTO el = stratums.get(i);
            float depth = (float) ((el.getDepth() - stratums.get(i - 1).getDepth()) * ratio); // 计算当前地层与前一个地层的深度差
            bottomList.add(bottomList.get(i - 1) + depth); // 更新地层底部位置列表
        }
        // 将表格添加到文档中
        document.add(table);
    }


    /**
     * 绘制地层年代的字母标识。
     * 此方法用于在指定位置绘制表示地层年代的字母，如"Q1"代表第一纪。
     * 绘制会根据提供的地层底界信息（bottomList）来确定字母的位置。
     *
     * @param dto DrillLogDataDTO 对象，包含绘制所需的数据，本方法中未使用该参数。
     */
    private void drawAge(DrillLogDataDTO dto) {
        // 获取地层列表
        List<DrillStratumDTO> stratums = dto.getStratums();
        // 设置线条宽度
        g2d.setStroke(new BasicStroke(0.5f));
        // 初始化信息列表
        ArrayList<DescriptionSkewLineInfo> infos = new ArrayList<>();
        // 设置字体
        g2d.setFont(font);
        // 计算起始点和结束点的X坐标
        Float x = leftList.get(1);
        Float length = lengthList.get(1);
        Float endX = x + length;
        // 遍历地层，为每个地层创建倾斜线信息对象并添加到列表中
        for (int i = 0; i < stratums.size(); i++) {
            DrillStratumDTO DrillStratumDTO = stratums.get(i);
            String age = DrillStratumDTO.getAge();
            int y = (int) tableTop;
            if (i > 0) {
                y = bottomList.get(i - 1).intValue() + 2;
            }
            int depth = bottomList.get(i).intValue();
            DescriptionSkewLineInfo info = new DescriptionSkewLineInfo(x.intValue(), y, endX.intValue(), depth, age, font, g2d);
            infos.add(info);
            // 为最后一层地层添加额外的结束标记
            if (i == stratums.size() - 1) {
                DescriptionSkewLineInfo endInfo = new DescriptionSkewLineInfo(x.intValue(), depth + 2, endX.intValue(), depth + 30, " ", font, g2d);
                infos.add(endInfo);
            }
        }
        // 遍历信息列表，绘制地层年代
        for (int i = 0; i < infos.size(); i++) {
            DescriptionSkewLineInfo info = infos.get(i);
            if (i != 0) {
                // 如果不是第一个地层，则绘制与上一个地层的连接线
                info.drawString4StratumName(infos.get(i - 1));
            } else {
                // 如果是第一个地层，则没有上一个地层连接
                info.drawString4StratumName(null);
            }
        }
    }

    /**
     * 画层底高程
     */
    private void drawElevation(DrillLogDataDTO dto) {
        int startX = leftList.get(2).intValue() + 1;
        int length = lengthList.get(2).intValue();

        g2d.setStroke(new BasicStroke(0.5f));
        List<DrillStratumDTO> stratums = dto.getStratums();

        for (int i = 0; i < bottomList.size(); i++) {

            int y = bottomList.get(i).intValue() + 2;
            DrillStratumDTO DrillStratumDTO = stratums.get(i);
            Double orificeElevation = dto.getOrificeElevation();
            Double depth = DrillStratumDTO.getDepth();
            if (orificeElevation != null && depth != null) {
                BigDecimal orificeElevationBD = new BigDecimal(orificeElevation.toString());
                BigDecimal depthBD = new BigDecimal(depth.toString());
                BigDecimal elevation = orificeElevationBD.subtract(depthBD);
                drawHorizontalLineWord(startX, y, length, text(elevation), null);
            } else {
                drawHorizontalLineWord(startX, y, length, "", null);
            }

        }
        g2d.dispose();
    }


    /**
     * 画层底深度线
     */
    private void drawBottomLines(DrillLogDataDTO dto) {
        int startX = leftList.get(3).intValue() + 1;
        int length = lengthList.get(3).intValue();

        g2d.setStroke(new BasicStroke(0.5f));
        List<DrillStratumDTO> stratums = dto.getStratums();

        for (int i = 0; i < bottomList.size(); i++) {

            int y = bottomList.get(i).intValue() + 2;
            DrillStratumDTO DrillStratumDTO = stratums.get(i);
            drawHorizontalLineWord(startX, y, length, text(DrillStratumDTO.getDepth()), null);

        }
        g2d.dispose();
    }


    /**
     * 画分层厚度线
     */
    private void drawThicknessLines(DrillLogDataDTO dto) {
        int startX = leftList.get(4).intValue() + 1;
        int length = lengthList.get(4).intValue();

        g2d.setStroke(new BasicStroke(0.5f));
        List<DrillStratumDTO> stratums = dto.getStratums();

        for (int i = 0; i < bottomList.size(); i++) {

            int y = bottomList.get(i).intValue() + 2;
            DrillStratumDTO DrillStratumDTO = stratums.get(i);
            Double depth = DrillStratumDTO.getDepth();
            Double topDepth = DrillStratumDTO.getTopDepth();
            if (depth != null && topDepth != null) {
                BigDecimal depthB = new BigDecimal(String.valueOf(depth));
                BigDecimal topDepthB = new BigDecimal(String.valueOf(topDepth));
                BigDecimal thickness = depthB.subtract(topDepthB);
//                double thickness = depth - topDepth;
                drawHorizontalLineWord(startX, y, length, thickness.toPlainString(), null);
            } else {
                drawHorizontalLineWord(startX, y, length, "", null);
            }

        }
        g2d.dispose();
    }

    /**
     * 画采取率线
     */
    private void drawRecoveryLines(DrillLogDataDTO dto) {
        int startX = leftList.get(5).intValue() + 1;
        int length = lengthList.get(5).intValue();

        g2d.setStroke(new BasicStroke(0.5f));
        List<DrillStratumDTO> stratums = dto.getStratums();

        for (int i = 0; i < bottomList.size(); i++) {

            int y = bottomList.get(i).intValue() + 2;
            DrillStratumDTO DrillStratumDTO = stratums.get(i);
            drawHorizontalLineWord(startX, y, length, DrillStratumDTO.getRecoveryRatio(), null);
        }
        g2d.dispose();
    }


    private void drawStratumPic(DrillLogDataDTO dto) throws IOException {
        List<DrillStratumDTO> stratums = dto.getStratums();
        int startX = leftList.get(6).intValue() + 1;
        int length = lengthList.get(6).intValue();
        g2d.setStroke(new BasicStroke(0.5f));

        for (int i = 0; i < bottomList.size(); i++) {
            int y = bottomList.get(i).intValue() + 2;
            DrillStratumDTO DrillStratumDTO = stratums.get(i);
            String name = DrillStratumDTO.getName();

            if (i == 0) {
                fillPattern(name, startX, (int) tableTop, length, (int) (y - tableTop - 1));
            } else {
                int lastY = bottomList.get(i - 1).intValue();
                fillPattern(name, startX, lastY + 3, length, y - lastY - 3);
            }
            drawHorizontalLineWord(startX, y, length, null, null);

        }

    }


    /**
     * 画框线
     */
    private void drawOutLine() {


        float width = PageSize.A4.getWidth();
        float height = PageSize.A4.getHeight();

        g2d.setStroke(new BasicStroke(0.3f));

        g2d.drawLine(40, 40, 40, (int) (height - 40));
        g2d.drawLine(40, (int) (height - 40), (int) (width - 40), (int) (height - 40));
        g2d.drawLine((int) (width - 40), (int) (height - 40), (int) (width - 40), 40);
        g2d.drawLine((int) (width - 40), 40, 40, 40);

        g2d.dispose();


    }


    /**
     * 画图片，然后图片进行裁剪绘画
     * 要求：源图片宽高 > 参数宽高
     *
     * @param picName 源图片地址
     * @param x       起始坐标X
     * @param y       起始坐标Y
     * @param width   宽
     * @param height  高
     * @throws IOException
     */

    void fillPattern(String picName, int x, int y, int width, int height) throws IOException {
        System.out.println("picName = " + picName);

        String fileName = "土";
        if (picName.indexOf("粘土") != -1 || picName.indexOf("黏土") != -1) {
            fileName = "粘土";
        } else if (picName.lastIndexOf('岩') == (picName.length() - 1)) {
            fileName = "岩";
        } else if (picName.lastIndexOf('砂') == (picName.length() - 1)) {
            fileName = "砂";
        } else if (picName.contains("溶洞")) {
            fileName = "溶洞";
        }else if (picName.contains("土洞")) {
            fileName = "土洞";
        }

        URL url = PdfTypeRoadResolver.class.getClassLoader().getResource("template/drillLog1/" + fileName + ".png");
        Image img = ImageIO.read(url);
        int imgWidth = img.getWidth(null);
        int imgHeight = img.getHeight(null);

        // 开始绘制图片，直到填满指定的高度
        int drawnHeight = 0;
        while (drawnHeight < height) {
            int remainingHeight = height - drawnHeight;
            if (remainingHeight < imgHeight) {
                // 如果剩余空间不足以绘制一整张图片，则进行裁剪
                BufferedImage subImage = ((BufferedImage) img).getSubimage(0, 0, imgWidth, remainingHeight);
                g2d.drawImage(subImage, x, y + drawnHeight, width, remainingHeight, null);
            } else {
                // 如果剩余空间足够绘制一整张图片，则直接绘制
                g2d.drawImage(img, x, y + drawnHeight, width, imgHeight, null);
            }
            drawnHeight += imgHeight;
        }

        g2d.dispose();
    }


    /**
     * 不进行任何处理，画单个图片，
     *
     * @param picName 源图片地址
     * @param x       起始坐标X
     * @param y       起始坐标Y
     * @throws IOException
     */
    void drawOnePic(String picName, int x, int y, int width, int height) throws IOException {
        URL url = PdfTypeRoadResolver.class.getClassLoader().getResource("template/singlePic/" + picName + ".png");
        Image img = ImageIO.read(url);
        g2d.drawImage(img, x, y, width, height, null);
        g2d.dispose();
    }

    void drawOneString(String str, int x, int y) throws IOException {
        g2d.drawString(str, x, y);
        g2d.dispose();
    }

    /**
     * 画一条线，在线上下添加文字，文字居中
     *
     * @param x          起始坐标X
     * @param y          起始坐标Y
     * @param length     line长度
     * @param topWord    顶部文字
     * @param bottomWord 底部文字
     */
    void drawHorizontalLineWord(int x, int y, int length, String topWord, String bottomWord) {
        g2d.drawLine(x, y, x + length, y);
        //  Font font = new Font("Comic Sans MS", Font.PLAIN, 14);

//        java.awt.Font font = new java.awt.Font("华文宋体", java.awt.Font.PLAIN, 8);
        g2d.setFont(font);
        topWord = text(topWord);
        bottomWord = text(bottomWord);

        if (!topWord.isEmpty()) {
            Rectangle2D stringBounds = font.getStringBounds(topWord, g2d.getFontRenderContext());
            int topTextWidth = (int) stringBounds.getWidth();
            int topLeftMargin = (length - topTextWidth) / 2;
            g2d.drawString(topWord, x + topLeftMargin, y - 3);
        }

        if (!bottomWord.isEmpty()) {
            int bottomTextWidth = (int) font.getStringBounds(bottomWord, g2d.getFontRenderContext()).getWidth();
            int bottomLeftMargin = (length - bottomTextWidth) / 2;
            g2d.drawString(bottomWord, x + bottomLeftMargin, y + 8);
        }

        g2d.dispose();

    }

    void drawSingleString(int x, int y, String str) {
        g2d.drawString(str, x, y);
        g2d.dispose();
    }

    /**
     * 画带偏移的水平线
     *
     * @param x1   起始x坐标
     * @param x2   终止x坐标
     * @param y    y坐标
     * @param skew 上下偏移像素 大于0向下偏移 小于0向上偏移
     */
    void drawHorizontalLineWithSkew(int x1, int x2, int y, int skew) {
        g2d.drawLine(x1, y, x1 + 5, y + skew);
        g2d.drawLine(x1 + 5, y + skew, x2 - 5, y + skew);
        g2d.drawLine(x2 - 5, y + skew, x2, y);
        g2d.dispose();
    }

    /**
     * 使用倾斜线绘制地层编号。
     *
     * @param dto 钻孔日志数据传输对象，包含地层信息。
     */
    void drawStratumCode(DrillLogDataDTO dto) {
        int startX = leftList.get(0).intValue() + 1;
        int length = lengthList.get(0).intValue();

        g2d.setStroke(new BasicStroke(0.5f));
        List<DrillStratumDTO> stratums = dto.getStratums();

        for (int i = 0; i < bottomList.size(); i++) {

            int y = bottomList.get(i).intValue() + 2;
            DrillStratumDTO DrillStratumDTO = stratums.get(i);
            drawHorizontalLineWord(startX, y, length, DrillStratumDTO.getCode(), null);

        }
        g2d.dispose();
    }

    /**
     * 使用斜线绘制钻孔描述
     *
     * @param dto 钻孔日志数据传输对象，包含钻孔的层次信息
     */
    void drawDescriptionUseSkewLine(DrillLogDataDTO dto) {
        // 获取钻孔层次信息列表
        List<DrillStratumDTO> stratums = dto.getStratums();


        // 初始化描述斜线信息的集合
        ArrayList<DescriptionSkewLineInfo> infos = new ArrayList<>();

//        设置绘制使用的字体
        g2d.setFont(font);

        // 计算起始X坐标和结束X坐标
        Float x = leftList.get(7) + 1;
        Float length = lengthList.get(7);
        Float endX = x + length;

        // 遍历钻孔层次，为每一层创建并添加描述斜线信息
        for (int i = 0; i < stratums.size(); i++) {
            DrillStratumDTO DrillStratumDTO = stratums.get(i);
            String description = DrillStratumDTO.getDescription();
            int y = (int) tableTop;
            if (i > 0) {
                y = bottomList.get(i - 1).intValue() + 2;
            }
            int depth = bottomList.get(i).intValue();
            DescriptionSkewLineInfo info = new DescriptionSkewLineInfo(x.intValue(), y, endX.intValue(), depth, description, font, g2d);
            infos.add(info);
            // 为最后一层添加额外的结束标识
            if (i == stratums.size() - 1) {
                DescriptionSkewLineInfo endInfo = new DescriptionSkewLineInfo(x.intValue(), depth + 2, endX.intValue(), depth + 30, " ", font, g2d);
                infos.add(endInfo);
            }
        }

        // 绘制所有斜线描述
        for (int i = 0; i < infos.size(); i++) {

            DescriptionSkewLineInfo info = infos.get(i);
            // 除了第一层，每一层都与上一层进行连接
            if (i != 0) {
                info.drawString(infos.get(i - 1));
            } else {
                // 第一层没有上一层作为参考，不连接
                info.drawString(null);
            }

        }

    }


    void addBlankRow(float height) throws DocumentException {

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1f});

        PdfPCell cell = new PdfPCell();
        cell.setBorderWidth(0);// Border宽度为1
        cell.setMinimumHeight(height);
        cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        table.addCell(cell);

        document.add(table);

    }

    /**
     * 画原位试验信息 line word
     */
    void drawInfo4InSituTest(DrillLogDataDTO dto, int ratio) throws IOException {

        List<ZkInsituTest> zkInsituTests = dto.getZkInsituTests();


        int startX = leftList.get(9).intValue() + 1;
        int length = lengthList.get(9).intValue();
        int startX4Pic = leftList.get(6).intValue() + 10;


        for (int i = 0; i < zkInsituTests.size(); i++) {
            ZkInsituTest zkInsituTest = zkInsituTests.get(i);
            int bottomDepth = depth2Y(zkInsituTest.getBottomDepth(), ratio);
//            double topDepth = zkInsituTest.getTopDepth();


            long totalBlowCount = zkInsituTest.getTotalBlowCount();

            /*if (!zkInsituTest.getTestType().contains("标贯")) {
                startX = leftList.get(6).intValue() + 1;
                length = lengthList.get(6).intValue();
                drawOnePic("动探", startX4Pic, bottomDepth - 5, 6, 7);

            } else {
                drawOnePic("标贯", startX4Pic, bottomDepth - 5, 7, 7);

            }*/

            drawOnePic("标贯", startX4Pic, bottomDepth - 5, 7, 7);

            Double correctionStroke = SPTCorrectionUtils.getCorrectionStroke(zkInsituTest.getRodLength(), zkInsituTest.getTotalBlowCount());
            String topWord = "=" + totalBlowCount;
            if (correctionStroke != null) {
                topWord = topWord + "/" + NumberUtil.decimalFormat("0.00", correctionStroke);
            }
            String bottomWord = NumberUtil.round(zkInsituTest.getTopDepth(), 2) + "-" + NumberUtil.round(zkInsituTest.getBottomDepth(), 2);
            drawHorizontalLineWord(startX, bottomDepth, length, topWord, bottomWord);

        }
    }

    /**
     * 画稳定水位和日期
     */
    void drawStableWaterInfo(DrillLogDataDTO dto) throws IOException {

        String fixedWaterLevelDepthStr = dto.getFixedWaterLevelDepth();
        if (fixedWaterLevelDepthStr == null) {
            return;
        }
        Double fixedWaterLevelDepthFloat = Double.valueOf(fixedWaterLevelDepthStr);
        String fixedWaterLevelDate = dto.getFixedWaterLevelDate();
        int startX = leftList.get(7).intValue() + 1;
        int length = lengthList.get(7).intValue();
        int y = depth2Y(fixedWaterLevelDepthFloat, 7);

        drawHorizontalLineWord(startX, y, length, fixedWaterLevelDepthStr, fixedWaterLevelDate);


        int startX4Pic = leftList.get(3).intValue() + 5;
        drawOnePic("稳定水位", startX4Pic, y - 5, 10, 10);


    }


    /**
     * 画取样信息
     *
     * @param dto
     */
    void drawSamplingInfo(DrillLogDataDTO dto, int ratio) throws IOException {
        List<ZkSampling> zkSamplings = dto.getZkSamplings();


        int startX = leftList.get(8).intValue() + 1;
        int length = lengthList.get(8).intValue();

        int startX4Pic = leftList.get(6).intValue() + 1;
        for (int i = 0; i < zkSamplings.size(); i++) {
            ZkSampling zkSampling = zkSamplings.get(i);
            double bottomDepth = zkSampling.getBottomDepth();
            String samplingType = zkSampling.getSamplingType();

            int y = depth2Y(bottomDepth, 7);
            if (samplingType.contains("土")) {
                drawOnePic("扰动样", startX4Pic, y - 5, 5, 5);
            } else if (samplingType.contains("岩")) {
                drawOnePic("岩样", startX4Pic, y - 5, 5, 5);
            } else if (samplingType.contains("水")) {
                drawOnePic("水样", startX4Pic, y - 5, 5, 5);
            }

            String topWord = zkSampling.getSamplingCode();
            String bottomWord = NumberUtil.round(zkSampling.getTopDepth(), 2) + "-" + NumberUtil.round(zkSampling.getBottomDepth(), 2);
            drawHorizontalLineWord(startX, y, length, topWord, bottomWord);

        }
    }


    int depth2Y(Double depth, int ratio) {
        Double v = depth * ratio + tableTop;
        return v.intValue();
    }

    // 保留原有方法但标记为过时
    @Deprecated
    int depth2Y(Double depth) {
        // 获取当前处理数据的最大深度
        double maxDepth = 0;
        if (data.size() > 0 && data.get(0).getStratums() != null && !data.get(0).getStratums().isEmpty()) {
            List<DrillStratumDTO> stratums = data.get(0).getStratums();
            maxDepth = stratums.get(stratums.size() - 1).getDepth();
        }
        int currentRatio = calculateRatio(maxDepth);
        return depth2Y(depth, currentRatio);
    }

    // 添加新方法
    int calculateRatio(double maxDepth) {
        if (maxDepth <= 30) {
            // 1:200 比例
            return 15;
        } else if (maxDepth <= 35) {
            // 过渡比例
            return 13;
        } else if (maxDepth <= 45) {
            // 1:300 比例
            return 10;
        } else if (maxDepth <= 50) {
            // 过渡比例
            return 9;
        } else if (maxDepth <= 60) {
            // 1:400 比例
            return 8;
        } else if (maxDepth <= 70) {
            // 过渡比例
            return 7;
        } else {
            // 1:500 比例
            return 6;
        }
    }

    // 获取对应比例的字体
    java.awt.Font getFontByRatio(int ratio) {
        if (ratio == 15) { // 1:200
            return font7;
        } else if (ratio == 13) { // 过渡比例
            return font6_5;
        } else if (ratio == 10) { // 1:300
            return font6;
        } else if (ratio == 9) { // 过渡比例
            return font5_5;
        } else if (ratio == 8) { // 1:400
            return font5;
        } else if (ratio == 7) { // 过渡比例
            return font4_5;
        } else { // 1:500
            return font4;
        }
    }

}
