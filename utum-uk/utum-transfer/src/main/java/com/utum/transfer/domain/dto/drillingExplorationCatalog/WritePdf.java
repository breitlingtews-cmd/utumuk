package com.utum.transfer.domain.dto.drillingExplorationCatalog;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.utum.common.constant.Constants;
import com.utum.common.utils.StringUtils;
import com.utum.transfer.domain.dto.templateData.*;
import com.utum.transfer.mapper.TemplateMapper;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author pxp
 * @ClassName WritePdf
 * @Description TODO
 * @Date 2022/7/12 15:35
 * @Version 1.0
 **/
public class WritePdf extends WriteDoc {


    public WritePdf(String urlPreFix) {
        this.urlPreFix = urlPreFix;
    }

    private String urlPreFix;


    private Template template;

    private Font fontChinaTitle = null;
    private Font fontChinaLabel = null;
    private Font fontChinaTableTitle = null;
    private Font fontChinaTableData = null;


    private Document document = null;
    private PdfWriter writer = null;
    private File file = null;
    private BaseFont baseFont = null;

    private TemplateMapper templateMapper;

    private Integer tableTitleMaxDepth;

    private List<TableTitleCell4pdf> titleCell4pdfList;

    //主体表宽Map
    private Map<Integer, Float> tableWidthMap;

    //tableData SQl Map
    private Map<Integer, String> sqlMap;

    private List<Map<String, Object>> tableData;


    public File entrance(List<Template> templates) throws IOException, DocumentException {

        this.templateMapper = ApplicationContextProvider.getBean(TemplateMapper.class);
//        this.urlPreFix = PropertyUtil.getProperty("upload-image-base-path");


        try {
            this.document = new Document();
            // 2:建立一个PDF 写入器与document对象关联通过书写器(Writer)可以将文档写入到磁盘中
            this.file = File.createTempFile("uk-template", ".pdf");
            this.writer = PdfWriter.getInstance(document, new FileOutputStream(file.getAbsolutePath()));
            // 3:打开文档
            //解决中文不显示问题
            baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);

            for (int i = 0; i < templates.size(); i++) {
                this.template = templates.get(i);
                //确定文档是纵向还是横向
                if (template.getTemplateType().equals("pdf-A4-90")) {
                    Rectangle pageSize = new Rectangle(PageSize.A4.getHeight(), PageSize.A4.getWidth());
                    pageSize.rotate().rotate();
                    document.setPageSize(pageSize);
                }
                if (!document.isOpen()) {
                    document.open();
                }

                document.newPage();
                //4:向文档添加内容
                run();

            }


            // 5:关闭文档
            document.close();


        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        return file;

    }

    void run() throws DocumentException, IOException {

        //标题
        Integer titleFontSize = template.getTitleFontSize();
        fontChinaTitle = new Font(baseFont, titleFontSize);
        fontChinaLabel = new Font(baseFont, 10);
        Paragraph titleParagraph = new Paragraph(template.getTitle(), fontChinaTitle);
        titleParagraph.setAlignment(Element.ALIGN_CENTER);// 居中
        document.add(titleParagraph);

        //添加空行
        addBlankRow(20);


        //label头信息
        List<Row> startRow = template.getStartRow();
        handStartRow(startRow);

        //处理主体表信息
        Table table = template.getTable();
        if (null == table) {
            return;
        }

        tableTitleMaxDepth = table.getTitleMaxDepth();
        titleCell4pdfList = new ArrayList<>();
        tableWidthMap = new HashMap<>();
        sqlMap = new HashMap<>();

        //表头处理
        List<TableEl> tableEls = table.getTableElList();
        handleTableTitle(tableEls, 1, true, true);

        //表头填充
        PdfPTable mainTable = fillTableTitle();

        //表数据获取
        getTableData();

        fillTableData(mainTable);

        document.add(mainTable);


        //label 尾信息
        //尾信息处理允许加图片
        //label头信息
        List<Row> endRow = template.getEndRow();
        handleEndRow(endRow);


    }

    //处理开始行
    void handStartRow(List<Row> startRow) throws DocumentException {

        //遍历开始行
        for (int index = 0; index < startRow.size(); index++) {

            Row el = startRow.get(index);
            //确定几个单元格
            PdfPTable table = new PdfPTable(el.getSize() * 2);
            table.setWidthPercentage(100);
            List<SingleNode> childNode = el.getChildNode();

            float[] floats = new float[el.getSize() * 2];
            List<String> tableValueList = new ArrayList<>();

            //遍历单个行的元素
            for (int i = 0; i < childNode.size(); i++) {
                SingleNode elNode = childNode.get(i);
                Float labelLength = elNode.getLabelLength();
                Float dataLength = elNode.getDataLength();

                //设置宽度值
                floats[2 * i] = labelLength;
                floats[2 * i + 1] = dataLength;

                String label = elNode.getLabel();
                String value = templateMapper.selectSingle(elNode.getSqlTable(), elNode.getSqlField(), elNode.getSqlCondition());

                tableValueList.add(label);
                tableValueList.add(value);

            }

            table.setWidths(floats);
            for (int i = 0; i < el.getSize() * 2; i++) {

                if (i % 2 == 1) {
                    handleHeaderCell(table, tableValueList.get(i), Element.ALIGN_LEFT);
                } else {
                    handleHeaderCell(table, tableValueList.get(i), Element.ALIGN_RIGHT);

                }
            }

            document.add(table);
        }

    }

    void handleHeaderCell(PdfPTable table, String content, int elementAlign) {
        PdfPCell cell = new PdfPCell();
        cell.setBorderWidth(0);// Border宽度为1
        cell.setMinimumHeight(20);
        cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell.setHorizontalAlignment(elementAlign);
        cell.setPhrase(new Paragraph(content, fontChinaLabel));
        table.addCell(cell);
    }

    /**
     * @param tableEls    table 表头元素列表
     * @param depth       当前执行的层数
     * @param leftMargin  左边缘
     * @param rightMargin 右边缘 左右边缘主要为table 的border更美观 .2022年7月15日 12点07分 lu： 边缘没调好，也没用上，但出来效果还可以
     * @Description 递归调用元素 最终将 titleCell4pdfList 和 tableWidthMap 填充完整
     */
    void handleTableTitle(List<TableEl> tableEls, Integer depth, boolean leftMargin, boolean rightMargin) {

        //建立下一层级的List
        List<TableEl> nextTableEls = new ArrayList<>();

        //下一层级的左右是否为边缘
        boolean nextLeftMargin = false;
        boolean nextRightMargin = false;


        for (int index = 0; index < tableEls.size(); index++) {
            TableEl tableEl = tableEls.get(index);

            //content 信息
            String label = tableEl.getLabel();
            int childSize = 0;
            if (tableEl.getChildEls() != null) {
                childSize = tableEl.getChildEls().size();

            }


            Integer rowspan = tableEl.getRowspan();
            Integer colspan = tableEl.getColspan();

            TableTitleCell4pdf titleCell4pdf = new TableTitleCell4pdf(label, rowspan, colspan);

            //边缘优化
            if (index == 0 && leftMargin) {
                titleCell4pdf.setIsLeft(true);
            }
            if (index == tableEls.size() - 1 && rightMargin) {
                titleCell4pdf.setIsRight(true);
            }

            //table title单元格填充
            titleCell4pdfList.add(titleCell4pdf);

            //tableWidthMap 填充 只添加叶节点的宽度
            if (tableEl.getIsLeafNode()) {
                tableWidthMap.put(tableEl.getIndex(), tableEl.getLength());

                //拼接为table.field AS c+Index 的形式
                sqlMap.put(tableEl.getIndex(), tableEl.getSqlField());

            }

            //下一层级 margin填充
            if (index == 0 && childSize > 0) {
                nextLeftMargin = true;
            }
            if (index == tableEls.size() - 1 && childSize > 0) {
                nextRightMargin = true;
            }

            //下一层级list填充
            if (childSize > 0) {
                nextTableEls.addAll(tableEl.getChildEls());
            }
        }

        if (nextTableEls.size() > 0) {
            handleTableTitle(nextTableEls, depth + 1, nextLeftMargin, nextRightMargin);
        }
    }

    PdfPTable fillTableTitle() throws DocumentException {

        //设定表宽;
        float[] floats = new float[tableWidthMap.size()];
        for (int i = 0; i < floats.length; i++) {
            floats[i] = tableWidthMap.get(i + 1);
        }

        PdfPTable table = new PdfPTable(floats.length);
        table.setWidthPercentage(100);
        table.setWidths(floats);

        titleCell4pdfList.forEach(el -> {
            handleTableHeaderCell(table, el);
        });

        return table;
//        document.add(table);
    }

    //    void handleTableHeaderCell( PdfPTable table,Float border,String content,Font fontChina, int rowspan, int colspan){
    void handleTableHeaderCell(PdfPTable table, TableTitleCell4pdf cell4pdf) {
        Float border = 0.5f;
        String content = cell4pdf.getContent();
        int rowspan = cell4pdf.getRowspan();
        int colspan = cell4pdf.getColspan();
        Font fontChina = new Font(baseFont, 8);

        PdfPCell cell = new PdfPCell();

        cell.setBorderWidth(border);

//        边缘优化
//        if (null != cell4pdf.getIsLeft() && cell4pdf.getIsLeft()) {
//            cell.setBorderWidthLeft(0.5f);
//        }
//        if (null != cell4pdf.getIsRight() && cell4pdf.getIsRight()) {
//            cell.setBorderWidthRight(0.5f);
//        }

        cell.setMinimumHeight(20);
        cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPhrase(new Paragraph(content, fontChina));
        if (rowspan > 0) {
            cell.setRowspan(rowspan);
        }
        if (colspan > 0) {
            cell.setColspan(colspan);
        }
        table.addCell(cell);
    }

    void getTableData() {

        ArrayList<String> fieldList = new ArrayList<>();
        for (int i = 1; i <= sqlMap.size(); i++) {
            String sqlField = sqlMap.get(i);
            sqlField += (" AS c" + i);
            fieldList.add(sqlField);
        }
        Table table = template.getTable();

        String conditionF = table.getConditionF();
        String conditionW = table.getConditionW();
        String pre = table.getPre();

        tableData = templateMapper.selectMap(pre, fieldList, conditionF, conditionW);
        System.out.println(tableData);

    }

    void fillTableData(PdfPTable mainTable) {
        for (int i = 0; i < tableData.size(); i++) {
            Map<String, Object> map = tableData.get(i);
            for (int j = 1; j <= sqlMap.size(); j++) {
                Object o = map.get("c" + j);
                String value = " ";
                if (null != o) {
                    value = o.toString();
                }


                handleTableDataCell(mainTable, value, 0.5f);

            }
        }
    }

    void handleTableDataCell(PdfPTable mainTable, String content, Float border) {

        Font fontChina = new Font(baseFont, 8);
        PdfPCell cell = new PdfPCell();
        cell.setBorderWidth(border);// 边缘Border宽度为1
        cell.setMinimumHeight(20);
        cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPhrase(new Paragraph(content, fontChina));

        mainTable.addCell(cell);
    }

    //处理开始行
    void handleEndRow(List<Row> endRow) throws DocumentException, IOException {

        /**
         * 下面三行代码是让这个endRow 显示在纸张的底部，所以加指定高度的空白行
         *  36是纸张默认边缘值 我这里减去4 是为了留点余地
         *  verticalPosition 可以理解为当前纸张的纵坐标 ，不一定是从上往下的，我确定当前程序控制的纸张是从下往上的
         */
        float verticalPosition = writer.getVerticalPosition(true);
        float blankRowHeight = verticalPosition - 36 - 4 - (30 * endRow.size());
        addBlankRow(blankRowHeight);

        //遍历开始行
        for (int index = 0; index < endRow.size(); index++) {

            Row el = endRow.get(index);
            //确定几个单元格
            PdfPTable table = new PdfPTable(el.getSize() * 2);
            table.setWidthPercentage(100);
            List<SingleNode> childNode = el.getChildNode();

            //存储图片在tableValueList的坐标
            ArrayList<Integer> imageIndex = new ArrayList<>();

            float[] floats = new float[el.getSize() * 2];
            List<String> tableValueList = new ArrayList<>();

            //遍历单个行的元素
            for (int i = 0; i < childNode.size(); i++) {
                SingleNode elNode = childNode.get(i);
                Float labelLength = elNode.getLabelLength();
                Float dataLength = elNode.getDataLength();

                //设置宽度值
                floats[2 * i] = labelLength;
                floats[2 * i + 1] = dataLength;

                String label = elNode.getLabel();
                String value = templateMapper.selectSingle(elNode.getSqlTable(), elNode.getSqlField(), elNode.getSqlCondition());

                tableValueList.add(label);
                tableValueList.add(value);

                //如果是图片的话，在此处进行标注图片坐标位置
                DataType dataType = elNode.getDataType();
                if (dataType != null && dataType.equals(DataType.IMAGE)) {
                    imageIndex.add(tableValueList.size() - 1);
                }

            }

            table.setWidths(floats);
            for (int i = 0; i < el.getSize() * 2; i++) {

                if (imageIndex.contains(i)) {
                    handleEndCell(table, tableValueList.get(i), true);
                } else {
                    handleEndCell(table, tableValueList.get(i), false);
                }

            }


            document.add(table);
        }

    }

    void handleEndCell(PdfPTable table, String content, Boolean isImage) throws IOException, BadElementException {

        PdfPCell cell = null;
        if (isImage && null != content) {
//            Image image = Image.getInstance(urlPreFix + StringUtils.substringAfter(content, Constants.RESOURCE_PREFIX));
            Image image = null;
            try {
                image = Image.getInstance(urlPreFix + StringUtils.substringAfter(content, Constants.RESOURCE_PREFIX));
            } catch (BadElementException | IOException e) {
                System.err.println("Image creation failed: " + e.getMessage());
                cell = new PdfPCell(new Phrase(""));
                cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBorderWidth(0);
                table.addCell(cell);
                return;
            }
            image.scalePercent(3.3f);

            image.setRotation((float) (Math.PI / 2));
            cell = new PdfPCell(image);
            cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBorderWidth(0);

        } else {
            cell = new PdfPCell();
            cell.setBorderWidth(0);// Border宽度为1
            cell.setMinimumHeight(30);
            cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPhrase(new Paragraph(content, fontChinaLabel));

        }
        table.addCell(cell);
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

}
