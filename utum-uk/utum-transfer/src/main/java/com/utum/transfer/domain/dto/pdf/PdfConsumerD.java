package com.utum.transfer.domain.dto.pdf;

import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.Data;

@Data
public class PdfConsumerD {

    private Document document;

    private PdfWriter writer;

    private BaseFont baseFont;

    public PdfConsumerD(Document document, PdfWriter writer, BaseFont baseFont) {
        this.document = document;
        this.writer = writer;
        this.baseFont = baseFont;
    }
}
