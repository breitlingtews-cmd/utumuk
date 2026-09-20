package com.utum.project.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

/**
 * @author pxp
 * @ClassName TemplateTest
 * @Description TODO
 * @Date 2022/3/28 14:14
 * @Version 1.0
 **/
@Component
public class PDFGenerate {

    // upload-image-base-path=192.168.1.25
    @Value("${utum.profile}")
    private String templateFilePath;
    // private String drillTemplatePath = "D:\\template\\drill.pdf";
    // private String waterTemplatePath = "http://192.168.31.25/template/water.pdf";

    // 线上使用的时候无法使用相对路径
    private String drillTemplatePath = "/template/drill.pdf";
    private String rockOrSoilTemplatePath = "/template/rockOrSoil.pdf";
    private String rockOrSoilBarCodeTemplatePath = "/template/rockOrSoil-barCode.pdf";
    private String stratumTemplatePath = "/template/stratum.pdf";
    private String waterTemplatePath = "/template/water.pdf";
    private String waterBarCodeTemplatePath = "/template/water-barCode.pdf";

    // 位置域标记，单页存在8个位置域 自左上为11开始计数标记
    private String[] QRS = { "qr11", "qr12", "qr21", "qr22", "qr31", "qr32", "qr41", "qr42" };
    private String[] QRVS = { "qrv11", "qrv12", "qrv21", "qrv22", "qrv31", "qrv32", "qrv41", "qrv42" };
    private String[] RANDOMS = { "code11", "code12", "code21", "code22", "code31", "code32", "code41", "code42" };

    // 标签名称
    private String[] LABELNAMES = { "岩/土样标签", "水样标签", "地层标签", "钻机标签" };

    private String projectName;

    private int templateNum;

    /*
     * 填充模板方法
     * 
     * @author pxp
     * 
     * @Description 根据提供的模板编号、页码数、项目名和公司名，生成相应的PDF文件
     * 
     * @Params
     * pageStartNum - 需要生成的开始PDF页数
     * pageEndNum - 需要生成的结束PDF页数
     * templateNum - 模板编号，用于确定使用哪个模板
     * projectName - 项目名称，用于填充模板
     * projectCode - 合同编号，用于填充模板
     * professionalLeader - 专业负责人，用于填充模板
     * randomSampleCode - 4位随机取样编号，用于填充模板
     * response - HttpServletResponse对象，用于将生成的PDF作为附件返回给客户端
     * 
     * @Date 2022/3/29 12:09
     **/
    public void fillTemplate(int pageStartNum, int pageEndNum, int templateNum, String projectName, String projectCode,
            String professionalLeader, String randomSampleCode, String codeType, HttpServletResponse response)
            throws UnsupportedEncodingException {
        // 根据模板编号确定使用的模板路径
        String templatePath = Paths.get(templateFilePath, drillTemplatePath).toString();
        this.projectName = projectName;
        this.templateNum = templateNum;
        // 根据模板编号选择具体的模板路径
        switch (templateNum) {
            case 1:
                // templatePath = Paths.get(templateFilePath,
                // rockOrSoilTemplatePath).toString();
                if ("QR".equals(codeType)) {
                    templatePath = Paths.get(templateFilePath, rockOrSoilTemplatePath).toString();
                } else {
                    templatePath = Paths.get(templateFilePath, rockOrSoilBarCodeTemplatePath).toString();
                }
                break;
            case 2:
                if ("QR".equals(codeType)) {
                    templatePath = Paths.get(templateFilePath, waterTemplatePath).toString();
                } else {
                    templatePath = Paths.get(templateFilePath, waterBarCodeTemplatePath).toString();
                }
                break;
            case 3:
                templatePath = Paths.get(templateFilePath, stratumTemplatePath).toString();
                break;
            case 4:
                templatePath = Paths.get(templateFilePath, drillTemplatePath).toString();
                break;
        }
        // 设置生成的PDF文件名
        String title = LABELNAMES[templateNum - 1];
        // response.setHeader("Content-disposition", "attachment;
        // filename=".concat(String.valueOf(URLEncoder.encode(title + ".pdf",
        // "UTF-8"))));

        // 处理项目名称长度超过15个字符的情况，分两行显示
        // 根据名称总长度计算需要的字体大小（每行最多显示的字符数会随字体变化）
        String projectName1 = "";
        int totalLength = projectName.length();
        // 计算每行最多可显示的字符数（基于字体大小动态调整）
        // 默认12pt字体时每行约15个字符
        int charsPerLine = 15;
        float fontSize = 12.0f;
        boolean rockOrSoilBarcode = templateNum == 1 && "BARCODE".equals(codeType);

        // 如果总长度超过30个字符（两行各15字符），需要缩小字体
        if (totalLength > 30) {
            // 动态计算字体大小：根据总字符数调整，最小8pt
            // 每行最多显示的字符数与字体大小成反比
            fontSize = Math.max(8.0f, 12.0f * 30 / totalLength);
            // 土样条形码模板右侧有竖向条形码，第一行固定15字，避免挤占条形码区域。
            if (!rockOrSoilBarcode) {
                // 其他模板保持原逻辑：缩小字体后每行可显示更多字符
                charsPerLine = (int) Math.ceil(15 * 12.0f / fontSize);
            }
        }

        // 分行处理
        if (projectName.length() > charsPerLine) {
            projectName1 = projectName.substring(charsPerLine);
            projectName = projectName.substring(0, charsPerLine);
        }
        // 初始化用于生成PDF的Reader、OutputStream、ByteArrayOutputStream和PdfStamper对象
        PdfReader reader;
        OutputStream out;
        ByteArrayOutputStream bos;
        PdfStamper stamper;
        try {
            // 获取响应的输出流
            out = response.getOutputStream();
            Document doc = new Document();
            PdfCopy copy = new PdfCopy(doc, out);
            doc.open();
            reader = new PdfReader(templatePath);// 读取pdf模板
            bos = new ByteArrayOutputStream();
            // 循环将模板复制为指定页数，并填充相关信息
            for (int count = pageStartNum - 1; count < pageEndNum; count++) {
                byte[] pageContent = addOnePage(templatePath, templateNum, count, projectName, projectName1,
                        projectCode, professionalLeader, randomSampleCode, codeType, fontSize);
                PdfReader pageReader = new PdfReader(pageContent);
                PdfImportedPage page = copy.getImportedPage(pageReader, 1);
                copy.addPage(page);
                pageReader.close();
            }
            doc.close();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("e.getMessage() = " + e.getMessage());
        } catch (DocumentException e) {
            e.printStackTrace();
            System.out.println("e.getMessage() = " + e.getMessage());
        } catch (WriterException e) {
            e.printStackTrace();
            System.out.println("e.getMessage() = " + e.getMessage());
        }
    }

    /**
     * @param templateNum        模板编号，用于确定PDF模板的类型和填写内容
     * @param count              当前页索引，用于确定PDF模板的类型和填写内容
     * @param projectName        项目名称，用于填写PDF表单中的项目名称字段
     * @param projectName1       项目名称1，用于填写PDF表单中的另一个项目名称字段，可能与projectName重复或不同
     * @param projectCode        合同编号，用于填写PDF表单中的另一个项目名称字段，可能与projectName重复或不同
     * @param professionalLeader 项目负责人，用于填写PDF表单中的另一个项目名称字段，可能与projectName重复或不同
     * @param randomSampleCode   4位随机取样编号
     * @throws IOException       当处理PDF时发生IO错误
     * @throws DocumentException 当处理PDF文档结构时发生错误
     * @author pxp
     * @Description: 添加一页PDF
     * @Date: 2022/3/30 16:06
     **/
    public byte[] addOnePage(String templatePath, Integer templateNum, Integer count, String projectName,
            String projectName1, String projectCode, String professionalLeader, String randomSampleCode,
            String codeType, float projectNameFontSize) throws IOException, DocumentException, WriterException {
        PdfReader reader = new PdfReader(templatePath);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PdfStamper stamper = new PdfStamper(reader, bos);

        AcroFields form = stamper.getAcroFields();
        if (templateNum != 4 && templateNum != 3) {
            // 使用动态计算的字体大小显示项目名称
            form.setFieldProperty("project", "textsize", projectNameFontSize, null);
            form.setField("project", projectName);

            form.setFieldProperty("project_1", "textsize", projectNameFontSize, null);
            form.setField("project_1", projectName1);

            form.setFieldProperty("leader", "textsize", 12.0f, null);
            form.setField("leader", professionalLeader);

            form.setFieldProperty("project_code", "textsize", 12.0f, null);
            form.setField("project_code", projectCode);

            int pageno = form.getFieldPositions("qr11").get(0).page;
            PdfContentByte content = stamper.getOverContent(pageno);
            String separate = templateNum == 1 ? "-" : "-S-";
            for (int i = 0; i < 8; i++) {
                Integer order = count * 8 + i + 1;
                String code = randomSampleCode + separate + order;
                // 根据codeType参数决定生成二维码还是条形码
                if ("QR".equals(codeType)) {
                    generateQRcode(content, form, i, code);
                } else if ("BARCODE".equals(codeType)) {
                    generateBarcode(content, form, i, code);
                } else {
                    // 默认使用二维码
                    generateQRcode(content, form, i, code);
                }
                // generateQRcode(content, form, i,code);

                // generateQRcodeV2(content, form, i,code);
            }
        }
        stamper.setFormFlattening(true);
        stamper.close();
        reader.close();

        return bos.toByteArray();
    }

    /**
     * 生成QR码并将其添加到PDF表单中的指定位置。
     *
     * @param content PDF的内容字节，用于在指定位置添加QR码图像。
     * @param form    PDF的表单字段，用于设置和获取表单字段信息。
     * @param i       QR码信息的索引，用于从QRS和RANDOMS数组中获取相应的字段名和QR码名称。
     * @param code    二维码编号，用于从QRS和RANDOMS数组中获取相应的字段名和QR码名称。
     * @throws DocumentException 如果处理PDF内容时发生错误。
     * @throws IOException       如果读取或写入PDF文件时发生错误。
     */
    public void generateQRcode(PdfContentByte content, AcroFields form, int i, String code)
            throws DocumentException, IOException {
        // 根据索引获取QR码的字段名和名称
        String fieldName = QRS[i];
        String codeName = RANDOMS[i];

        // 获取字段在PDF中的位置
        Rectangle signrect = form.getFieldPositions(fieldName).get(0).position;
        float x = signrect.getLeft(); // QR码图像的X坐标
        float y = signrect.getBottom(); // QR码图像的Y坐标

        // 生成随机码
        // String code = randomCode();

        // 准备数据，根据模板类型设置QR码的类型
        Map<String, Object> map = new HashMap<>();
        if (templateNum == 1) {
            map.put("codeType", "rockOrSoil");
        } else if (templateNum == 2) {
            map.put("codeType", "water");
        }

        // 设置QR码的内容和所属项目名称
        map.put("sampleQRCode", code);
        // map.put("belongProjectName", projectName);
        JSONObject jsonObject = new JSONObject(map);

        // 将Map数据转换成JSON字符串
        String qrInfo = jsonObject.toJSONString();

        // 在表单中设置QR码的值
        form.setFieldProperty(codeName, "textsize", templateNum == 1 ? 12.0f : 10.0f, null);
        form.setField(codeName, code);

        // 设置QR码的编码类型
        Map<com.itextpdf.text.pdf.qrcode.EncodeHintType, Object> typeMap = new HashMap<>();
        typeMap.put(com.itextpdf.text.pdf.qrcode.EncodeHintType.CHARACTER_SET, "UTF-8");
        // 高纠错 L < M < Q < H
        // typeMap.put(com.itextpdf.text.pdf.qrcode.EncodeHintType.ERROR_CORRECTION,
        // com.itextpdf.text.pdf.qrcode.ErrorCorrectionLevel.Q);
        // typeMap.put(com.itextpdf.text.pdf.qrcode.EncodeHintType.ERROR_CORRECTION,
        // com.itextpdf.text.pdf.qrcode.ErrorCorrectionLevel.H);
        // typeMap.put(com.itextpdf.text.pdf.qrcode.EncodeHintType.ERROR_CORRECTION,
        // com.itextpdf.text.pdf.qrcode.ErrorCorrectionLevel.M);

        // 生成QR码图像
        BarcodeQRCode qrcode = new BarcodeQRCode(qrInfo.trim(), 1, 1, typeMap);
        Image qrcodeImage = qrcode.getImage();
        qrcodeImage.setAbsolutePosition(x, y); // 设置图像在PDF中的绝对位置
        qrcodeImage.scalePercent(templateNum == 1 ? 250 : 140); // 调整图像大小

        // 将QR码图像添加到PDF内容中
        content.addImage(qrcodeImage);

    }

    /**
     * 生成QR码并将其添加到PDF表单中的指定位置。(iText + ZXing混合，错等级、边距、尺寸等参数)
     *
     * @param content PDF的内容字节，用于在指定位置添加QR码图像。
     * @param form    PDF的表单字段，用于设置和获取表单字段信息。
     * @param i       QR码信息的索引，用于从QRS和RANDOMS数组中获取相应的字段名和QR码名称。
     * @param code    二维码编号，用于从QRS和RANDOMS数组中获取相应的字段名和QR码名称。
     * @throws DocumentException 如果处理PDF内容时发生错误。
     * @throws IOException       如果读取或写入PDF文件时发生错误。
     */
    public void generateQRcodeV2(PdfContentByte content, AcroFields form, int i, String code)
            throws DocumentException, IOException, WriterException {

        // 根据索引获取QR码的字段名和名称
        String fieldName = QRS[i];
        String codeName = RANDOMS[i];

        // 获取字段在PDF中的位置
        Rectangle signrect = form.getFieldPositions(fieldName).get(0).position;
        float x = signrect.getLeft();
        float y = signrect.getBottom();

        // 组装二维码内容
        Map<String, Object> map = new HashMap<>();
        if (templateNum == 1) {
            map.put("codeType", "rockOrSoil");
        } else if (templateNum == 2) {
            map.put("codeType", "water");
        }
        map.put("sampleQRCode", code);
        // map.put("belongProjectName", projectName);
        String qrInfo = new JSONObject(map).toJSONString();

        // 在表单中设置文字
        form.setField(fieldName, "");
        form.setFieldProperty(codeName, "textsize", templateNum == 1 ? 12.0f : 10.0f, null);
        form.setField(codeName, code);

        // ===== 用 ZXing 生成二维码 =====
        Map<EncodeHintType, Object> hints = new HashMap<>();

        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // 高纠错
        hints.put(EncodeHintType.MARGIN, 2); // 保留空白边
        // hints.put(EncodeHintType.QR_VERSION, 15);

        int size = 80;
        QRCodeWriter qrWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrWriter.encode(qrInfo, BarcodeFormat.QR_CODE, size, size, hints);

        BufferedImage qrImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        for (int xx = 0; xx < size; xx++) {
            for (int yy = 0; yy < size; yy++) {
                qrImage.setRGB(xx, yy, bitMatrix.get(xx, yy) ? 0x000000 : 0xFFFFFF);
            }
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(qrImage, "png", baos);
        Image qrcodeImage = Image.getInstance(baos.toByteArray());

        // ===== 保持位置和大小一致 =====
        qrcodeImage.setAbsolutePosition(x, y);
        // qrcodeImage.scalePercent(50);

        content.addImage(qrcodeImage);
    }

    /**
     * 生成条形码并将其添加到PDF表单中的指定位置。( ZXing)
     *
     * @param content PDF的内容字节，用于在指定位置添加条形码图像。
     * @param form    PDF的表单字段，用于设置和获取表单字段信息。
     * @param i       条形码信息的索引，用于从QRS和RANDOMS数组中获取相应的字段名和条形码名称。
     * @param code    条形码编号，用于从QRS和RANDOMS数组中获取相应的字段名和条形码名称。
     * @throws DocumentException 如果处理PDF内容时发生错误。
     * @throws IOException       如果读取或写入PDF文件时发生错误。
     */
    public void generateBarcode(PdfContentByte content, AcroFields form, int i, String code)
            throws DocumentException, IOException, WriterException {

        // 根据索引获取字段名和名称
        String fieldName = QRS[i];
        String codeName = RANDOMS[i];

        // 获取字段在PDF中的位置
        Rectangle signrect = form.getFieldPositions(fieldName).get(0).position;
        float x = signrect.getLeft();
        float y = signrect.getBottom();

        // 在表单中设置文字
        form.setFieldProperty(codeName, "textsize", templateNum == 1 ? 12.0f : 10.0f, null);
        form.setField(codeName, code);

        // Map<String, Object> map = new HashMap<>();
        String codeType = "rockOrSoil";
        if (templateNum == 1) {
            // map.put("codeType", "rockOrSoil");
            codeType = "rockOrSoil";
        } else if (templateNum == 2) {
            // map.put("codeType", "water");
            codeType = "water";
        }
        // map.put("sampleQRCode", code);

        // 使用更简单的格式，避免特殊字符
        String info = templateNum + "#" + code;

        // ===== 用 ZXing 生成 Code128 条形码 =====
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        // 设置合适的条形码尺寸，确保可读性
        int width = Math.round(signrect.getWidth());
        int height = Math.round(signrect.getHeight());

        com.google.zxing.oned.Code128Writer barcodeWriter = new com.google.zxing.oned.Code128Writer();
        BitMatrix bitMatrix = barcodeWriter.encode(info, BarcodeFormat.CODE_128, width, height, hints);

        BufferedImage barcodeImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int xx = 0; xx < width; xx++) {
            for (int yy = 0; yy < height; yy++) {
                barcodeImage.setRGB(xx, yy, bitMatrix.get(xx, yy) ? 0x000000 : 0xFFFFFF);
            }
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(barcodeImage, "png", baos);
        Image barcode = Image.getInstance(baos.toByteArray());

        // ===== 设置位置 =====
        barcode.setAbsolutePosition(x, y);

        content.addImage(barcode);

        if (templateNum == 1) {
            generateVerticalBarcode(content, form, i, info);
        }
    }

    private void generateVerticalBarcode(PdfContentByte content, AcroFields form, int i, String info)
            throws DocumentException, IOException, WriterException {
        String fieldName = QRVS[i];
        if (form.getFieldPositions(fieldName) == null || form.getFieldPositions(fieldName).isEmpty()) {
            return;
        }
        form.setField(fieldName, "");

        Rectangle signrect = form.getFieldPositions(fieldName).get(0).position;
        int targetWidth = Math.max(1, Math.round(signrect.getWidth()));
        int targetHeight = Math.max(1, Math.round(signrect.getHeight()));

        BufferedImage barcodeImage = createBarcodeImage(info, targetHeight, targetWidth);
        BufferedImage verticalBarcodeImage = rotateClockwise(barcodeImage);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(verticalBarcodeImage, "png", baos);
        Image barcode = Image.getInstance(baos.toByteArray());
        barcode.setAbsolutePosition(signrect.getLeft(), signrect.getBottom());
        barcode.scaleAbsolute(targetWidth, targetHeight);
        content.addImage(barcode);
    }

    private BufferedImage createBarcodeImage(String info, int width, int height) throws WriterException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        com.google.zxing.oned.Code128Writer barcodeWriter = new com.google.zxing.oned.Code128Writer();
        BitMatrix bitMatrix = barcodeWriter.encode(info, BarcodeFormat.CODE_128, width, height, hints);

        BufferedImage barcodeImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int xx = 0; xx < width; xx++) {
            for (int yy = 0; yy < height; yy++) {
                barcodeImage.setRGB(xx, yy, bitMatrix.get(xx, yy) ? 0x000000 : 0xFFFFFF);
            }
        }
        return barcodeImage;
    }

    private BufferedImage rotateClockwise(BufferedImage image) {
        BufferedImage rotated = new BufferedImage(image.getHeight(), image.getWidth(), image.getType());
        Graphics2D graphics = rotated.createGraphics();
        graphics.translate(image.getHeight(), 0);
        graphics.rotate(Math.toRadians(90));
        graphics.drawImage(image, 0, 0, null);
        graphics.dispose();
        return rotated;
    }

    /*
     * @author pxp
     * 
     * @Description 随机生成6位数字或字母
     * 
     * @Date 2022/3/29 15:58
     **/
    public String randomCode() {
        int n = 6;
        String val = "";
        Random random = new Random();

        for (int i = 0; i < n; i++) {

            String charOrNum = random.nextInt(2) % 2 == 0 ? "char" : "num";
            // 输出字母还是数字
            if ("char".equalsIgnoreCase(charOrNum)) {
                // 输出是大写字母还是小写字母
                int temp = random.nextInt(2) % 2 == 0 ? 65 : 97;
                val += (char) (random.nextInt(26) + temp);
            } else if ("num".equalsIgnoreCase(charOrNum)) {
                val += String.valueOf(random.nextInt(10));
            }
        }
        return val;
    }
}
