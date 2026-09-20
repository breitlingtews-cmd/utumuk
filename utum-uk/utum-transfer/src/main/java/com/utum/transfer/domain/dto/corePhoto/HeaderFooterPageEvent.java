package com.utum.transfer.domain.dto.corePhoto;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPageEventHelper;

import java.io.File;
import java.io.IOException;


/**
 * @author cq
 * @description 页眉页脚
 * @date 2024/6/17
 */
public class HeaderFooterPageEvent extends PdfPageEventHelper {
    private String header;
    private String footer;
    private String footerLogo;
    private BaseFont baseFont;
    private float headerHeight;
    private float footerHeight;
    private BaseColor baseColor;

    public HeaderFooterPageEvent(String header, String footer,String footerLogo, BaseFont baseFont, float headerHeight, float footerHeight, BaseColor baseColor) {
        this.header = header;
        this.footer = footer;
        this.footerLogo = footerLogo;
        this.baseFont = baseFont;
        this.headerHeight = headerHeight;
        this.footerHeight = footerHeight;
        this.baseColor = baseColor;
    }

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        PdfContentByte cb = writer.getDirectContent();
        Rectangle pageSize = document.getPageSize();

        // 添加页眉
        ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                new Phrase(header, new Font(baseFont, 15, Font.NORMAL, baseColor)),
                (pageSize.getLeft() + pageSize.getRight()) / 2,
                pageSize.getTop() - headerHeight + 10, 0);

        // 绘制页脚的 logo
        try {
            if(footerLogo!=null&&!footerLogo.isEmpty()){
                Image logo = Image.getInstance(footerLogo);
                logo.scaleToFit(14, 14); // 控制 logo 尺寸
                logo.setAbsolutePosition((pageSize.getLeft() + pageSize.getRight()) / 2 - logo.getScaledWidth() / 2 - 100, pageSize.getBottom() + footerHeight- 12 );
                cb.addImage(logo); // 添加 logo 到页脚
            }
        } catch (IOException | DocumentException e) {
            e.printStackTrace();  // 如果图片加载失败，可以进行处理
        }



        // 添加页脚
        ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                new Phrase(footer, new Font(baseFont, 10)),
                (pageSize.getLeft() + pageSize.getRight()) / 2,
                pageSize.getBottom() + footerHeight - 10, 0);
    }
}
