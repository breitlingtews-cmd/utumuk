package com.utum.transfer.domain.dto.pdf.resolver;


import com.utum.transfer.domain.dto.pdf.PdfConsumerD;

public abstract class PdfBaseResolver {

    public PdfBaseResolver() {
    }

    public abstract void handle(PdfConsumerD d) throws Exception;

    public String toPdf() {
        return DrillLogPdfResolver.createPdf(d -> {
            try {
                handle(d);
                return null;
            } catch (Exception e) {
                return e;
            }
        });

    }

    protected String text(Object value) {
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value).trim();
        return "null".equalsIgnoreCase(text) ? "" : text;
    }

    protected String prefixedText(String prefix, Object value) {
        String text = text(value);
        return text.isEmpty() ? "" : prefix + text;
    }

}
