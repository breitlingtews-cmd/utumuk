package com.utum.transfer.domain.dto.drillingExplorationCatalog;


import com.utum.common.constant.Constants;
import com.utum.common.utils.StringUtils;
import com.utum.transfer.domain.dto.templateData.Row;
import com.utum.transfer.domain.dto.templateData.Table;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.xssf.streaming.*;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.utum.transfer.domain.dto.templateData.*;
import com.utum.transfer.mapper.TemplateMapper;

/**
 * @ClassName WriteExcel
 * @Description TODO
 * @author pxp
 * @Date 2022/7/18 10:25
 * @Version 1.0
 **/
public class WriteExcel extends WriteDoc {


    private String urlPreFix;

    public WriteExcel(String urlPreFix) {
        this.urlPreFix = urlPreFix;
    }

    private Template template;

    private Integer colCount;


    SXSSFWorkbook wb = null;
    private Font fontChinaTitle = null;
    private Font fontChinaLabel = null;
    private Font fontChinaTableTitle = null;
    private Font fontChinaTableData = null;

    private File file = null;

    private TemplateMapper templateMapper;

    private Integer tableTitleMaxDepth;

    private List<TableTitleCell4Excel> titleCell4ExcelList;

    SXSSFSheet sheet = null;

    //主体表宽Map
    private Map<Integer, Float> tableWidthMap;

    //tableData SQl Map
    private Map<Integer, String> sqlMap;

    private List<Map<String, Object>> tableData;



    public File entrance(List<Template> templates) throws IOException {

        this.templateMapper = ApplicationContextProvider.getBean(TemplateMapper.class);
//        this.urlPreFix = PropertyUtil.getProperty("upload-image-base-path");

        FileOutputStream out = null;
        try {
//            if (!template.getTemplateType().equals("excel")) {
//                return null;
//            }
            this.file = File.createTempFile("uk-template", ".xlsx");
            this.wb = new SXSSFWorkbook(9999);//限制只能处理这么9999行，再多了就显示不出来
            out = new FileOutputStream(file);


            for (int i = 0; i < templates.size(); i++) {
                this.template = templates.get(i);
                this.sheet = wb.createSheet();
                //如果这个模板没有总列数数据 赋默认值10 规避异常
                if (template.getTable() != null && template.getTable().getLeafCount() != null) {
                    this.colCount = template.getTable().getLeafCount();
                } else {
                    this.colCount = 10;
                }

                run();
            }


            wb.write(out);

//            return file.getName();
            return file;
        } finally {
            out.close();
            wb.dispose();
        }
    }

    void run() throws IOException {

        //标题
        handleTitle();

        //头部行信息
        handleStartRow();

        //处理主体表信息 如果一个模板中没有table，则直接return；
        Table table = template.getTable();
        if (null == table) {
            return;
        }

        tableWidthMap = new HashMap<>();
        sqlMap = new HashMap<>();

        //主体table头编写
        tableTitleMaxDepth = 0;
        titleCell4ExcelList = new ArrayList<>();
        List<TableEl> tableEls = table.getTableElList();
        handleTableTitle(tableEls, 1);

        //头信息填充
        fillTableTitle();

        //获取表数据
        getTableData();

        //添加表数据
        fillTableData();

        fontChinaTableTitle = wb.createFont();
        fontChinaTableTitle.setCharSet(134);
        fontChinaTableTitle.setFontHeightInPoints((short) 14);
        CellStyle cellStyle = getBorderCellStyle(HorizontalAlignment.CENTER_SELECTION, fontChinaTableTitle);
        //将所有table 头 所占有的单元格 全部填充 边框
        for (Integer i = 1; i <= 3; i++) {

            SXSSFRow row4FillBorder = sheet.createRow(sheet.getLastRowNum() + 1);
            for (Integer j = 0; j < colCount; j++) {
                SXSSFCell cell = row4FillBorder.createCell(j);
                cell.setCellValue("");
                cell.setCellStyle(cellStyle);
            }

        }

        //添加尾数据
        handleEndRow();
    }

    void handleTitle() {
        String title = template.getTitle();
        fontChinaTitle = wb.createFont();
        fontChinaTitle.setCharSet(134);
        fontChinaTitle.setFontHeightInPoints(template.getTitleFontSize().shortValue());
        CellStyle titleCellStyle = getBorderCellStyle(HorizontalAlignment.CENTER, fontChinaTitle);

        SXSSFRow row = sheet.createRow(0);
        SXSSFCell cell = row.createCell(0, CellType.STRING);
        cell.setCellStyle(titleCellStyle);
        cell.setCellValue(title);

        CellRangeAddress cellAddresses = new CellRangeAddress(0, 0, 0, colCount - 1);
        sheet.addMergedRegion(cellAddresses);

        //为合并后的单元格设置框线
        RegionUtil.setBorderBottom(BorderStyle.THIN, cellAddresses, sheet);
        RegionUtil.setBorderRight(BorderStyle.THIN, cellAddresses, sheet);

    }

    void handleStartRow() {
        List<Row> startRow = template.getStartRow();
        for (int index = 0; index < startRow.size(); index++) {
            Row el = startRow.get(index);
            List<SingleNode> childNode = el.getChildNode();
            /**
             * 需要表格整体的协调性，头行末尾的位置和表格整体的一致，要做两件事情
             * 1、确定头行元素的起始位置
             * 2、确定头行元素的colspan
             *
             */
            int size = childNode.size();
            SXSSFRow row = sheet.createRow(index + 1);

            //遍历单个行的元素
            for (int i = 0; i < size; i++) {
                SingleNode elNode = childNode.get(i);

                String label = elNode.getLabel();
                String value = templateMapper.selectSingle(elNode.getSqlTable(), elNode.getSqlField(), elNode.getSqlCondition());
                if (value == null || value.length() < 1) {
                    value = "";
                }

                //位置
                SXSSFCell cell = null;
                if (size >= colCount) {
                    cell = row.createCell(i, CellType.STRING);
                } else {
                    cell = row.createCell(i * (colCount / size), CellType.STRING);
                }

                //样式
                fontChinaTitle = wb.createFont();
                fontChinaTitle.setCharSet(134);
                fontChinaTitle.setFontHeightInPoints((short) 14);
                CellStyle cellStyle = getBorderCellStyle(HorizontalAlignment.LEFT, fontChinaTitle);
                cell.setCellStyle(cellStyle);

                //内容
                cell.setCellValue(label + value);

                //单元格合并情况
                CellRangeAddress cellAddresses = null;
                int lastCol = cell.getColumnIndex();//规避 lastCol 小于 lastRow 异常
                if (i != size - 1) {
                    if ((i + 1) * (colCount / size) - 1 > lastCol) {
                        lastCol = (i + 1) * (colCount / size) - 1;
                    }

                    if (lastCol > cell.getColumnIndex()) {
                        cellAddresses = new CellRangeAddress(cell.getRowIndex(), cell.getRowIndex(), cell.getColumnIndex(), lastCol);
                        sheet.addMergedRegion(cellAddresses);

                    }
//                    cellAddresses = new CellRangeAddress(cell.getRowIndex(), cell.getRowIndex(), cell.getColumnIndex(), lastCol);
                } else {
                    if (colCount - 1 > lastCol) {
                        lastCol = colCount - 1;
                    }

                    if (lastCol > cell.getColumnIndex()) {
                        cellAddresses = new CellRangeAddress(cell.getRowIndex(), cell.getRowIndex(), cell.getColumnIndex(), lastCol);
                        sheet.addMergedRegion(cellAddresses);

                    }


                }

                //为合并后的单元格设置框线
                RegionUtil.setBorderBottom(BorderStyle.THIN, cellAddresses, sheet);
                RegionUtil.setBorderLeft(BorderStyle.THIN, cellAddresses, sheet);
                RegionUtil.setBorderRight(BorderStyle.THIN, cellAddresses, sheet);
                RegionUtil.setBorderTop(BorderStyle.THIN, cellAddresses, sheet);

            }


        }
    }

    /**
     * @param tableEls
     * @param depth
     * @Description 这里逻辑和写pdf类似，主要是TableTitleCell4Excel的不同
     * 该对象需要index，也就是具体的列位置，模板是从1开始，此处需要-1
     * pdf这一步的操作中，是直接填充，pdf 的表格被合并之后，会默认为无法再被填充，因此可以以一个list的形式直接填充
     * 但excel并非如此，excel的表格被合并之后，若不知道index，根本无法获得cell。
     */
    void handleTableTitle(List<TableEl> tableEls, Integer depth) {

        //可以理解为这个递归结束之后， tableTitleMaxDepth也被设置了初始值
        tableTitleMaxDepth = depth;

        //建立下一层级的List
        List<TableEl> nextTableEls = new ArrayList<>();

        for (int index = 0; index < tableEls.size(); index++) {
            TableEl tableEl = tableEls.get(index);
            String label = tableEl.getLabel();
            int childSize = 0;
            if (tableEl.getChildEls() != null) {
                childSize = tableEl.getChildEls().size();

            }

            Integer rowspan = tableEl.getRowspan();
            Integer colspan = tableEl.getColspan();

            TableTitleCell4Excel titleCell4Excel = new TableTitleCell4Excel(depth, tableEl.getIndex() - 1, label, rowspan, colspan);

            //table title单元格填充
            titleCell4ExcelList.add(titleCell4Excel);

            //tableWidthMap 填充 只添加叶节点的宽度
            if (tableEl.getIsLeafNode()) {
                tableWidthMap.put(tableEl.getIndex(), tableEl.getLength());
                //拼接为table.field AS c+Index 的形式
                sqlMap.put(tableEl.getIndex(), tableEl.getSqlField());

            }

            //下一层级list填充
            if (childSize > 0) {
                nextTableEls.addAll(tableEl.getChildEls());
            }


        }

        if (nextTableEls.size() > 0) {
            handleTableTitle(nextTableEls, depth + 1);
        }
    }

    void fillTableTitle() {

        //设置列宽
        for (int i = 0; i < tableWidthMap.size(); i++) {
            Float f = tableWidthMap.get(i + 1);
            Float ratio = f * tableWidthMap.size() * 2560 * 1.5f;
            Integer width = ratio.intValue();
            if (width > 256 * 255) {
                width = 256 * 255 - 1;
            }
            sheet.setColumnWidth(i, width);

        }

        //表头字体等设置
        fontChinaTableTitle = wb.createFont();
        fontChinaTableTitle.setCharSet(134);
        fontChinaTableTitle.setFontHeightInPoints((short) 14);
        CellStyle cellStyle = getBorderCellStyle(HorizontalAlignment.CENTER_SELECTION, fontChinaTableTitle);


        //将所有table 头 所占有的单元格 全部填充 边框
        for (Integer i = 1; i <= tableTitleMaxDepth; i++) {
            SXSSFRow row4FillBorder = sheet.createRow(template.getStartRow().size() + i);
            for (Integer j = 0; j < colCount; j++) {
                SXSSFCell cell = row4FillBorder.createCell(j);
                cell.setCellValue("");
                cell.setCellStyle(cellStyle);
            }

        }

        cellStyle.setWrapText(true);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        //depth用于确定当前表头填的是哪一行
        int depth = 0;
        SXSSFRow row = null;
        for (int i = 0; i < titleCell4ExcelList.size(); i++) {

            TableTitleCell4Excel el = titleCell4ExcelList.get(i);

            if (el.getDepth() != depth) {
                depth++;
                row = sheet.getRow(template.getStartRow().size() + depth);
            }

            SXSSFCell cell = row.getCell(el.getIndex());
            cell.setCellStyle(cellStyle);
            cell.setCellValue(el.getContent());

            int lastRow = cell.getRowIndex();
            if (el.getRowspan() > 1) {
                lastRow = lastRow + el.getRowspan() - 1;
            }

            int lastCol = cell.getColumnIndex();
            if (el.getColspan() > 1) {
                lastCol = lastCol + el.getColspan() - 1;
            }

            if (lastRow > cell.getRowIndex() || lastCol > cell.getColumnIndex()) {
                CellRangeAddress cellAddresses = new CellRangeAddress(cell.getRowIndex(), lastRow, cell.getColumnIndex(), lastCol);
                sheet.addMergedRegion(cellAddresses);
            }

        }


    }

    void getTableData() {

        ArrayList<String> fieldList = new ArrayList<>();
        for (int i = 1; i <= sqlMap.size(); i++) {
            String sqlField = sqlMap.get(i);
            sqlField += (" AS C" + i);
            fieldList.add(sqlField);
        }
        Table table = template.getTable();

        String conditionF = table.getConditionF();
        String conditionW = table.getConditionW();
        String pre = table.getPre();

        tableData = templateMapper.selectMap(pre, fieldList, conditionF, conditionW);

    }

    void fillTableData() {

        fontChinaTableData = wb.createFont();
        fontChinaTableData.setCharSet(134);
        fontChinaTableData.setFontHeightInPoints((short) 13);
        CellStyle cellStyle = getBorderCellStyle(HorizontalAlignment.CENTER, fontChinaTableData);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderTop(BorderStyle.THIN);

        int firstRow = 0;
        if (template.getStartRow() != null) {
            firstRow += template.getStartRow().size();
        }

        firstRow += tableTitleMaxDepth;


        for (int i = 0; i < tableData.size(); i++) {
            Map<String, Object> map = tableData.get(i);
            SXSSFRow row = sheet.createRow(firstRow + i + 1);


            for (int j = 1; j <= map.size(); j++) {
                Object o = map.get("c" + j);
                String value = "";
                if (null != o) {
                    value = o.toString();
                }

                SXSSFCell cell = row.createCell(j - 1);
                cell.setCellStyle(cellStyle);
                cell.setCellValue(value);

            }
        }
    }

    void handleEndRow() throws IOException {
        List<Row> endRow = template.getEndRow();
        for (int index = 0; index < endRow.size(); index++) {
            Row el = endRow.get(index);
            List<SingleNode> childNode = el.getChildNode();
            /**
             * 需要表格整体的协调性，头行末尾的位置和表格整体的一致，要做两件事情
             * 1、确定头行元素的起始位置
             * 2、确定头行元素的colspan
             *
             */
            int size = childNode.size();
            SXSSFRow row = sheet.createRow(sheet.getLastRowNum() + 1);

            //遍历单个行的元素
            for (int i = 0; i < size; i++) {
                SingleNode elNode = childNode.get(i);

                String label = elNode.getLabel();
                String value = templateMapper.selectSingle(elNode.getSqlTable(), elNode.getSqlField(), elNode.getSqlCondition());
                if (value == null || value.length() < 1) {
                    value = "";
                }

                //位置
                SXSSFCell cell = null;
                CellType cellType = null;
                DataType dataType = elNode.getDataType();


                if (size >= colCount) {
                    cell = row.createCell(i, CellType.STRING);
                } else {
                    cell = row.createCell(i * (colCount / size), CellType.STRING);
                }

                //样式
                fontChinaTitle = wb.createFont();
                fontChinaTitle.setCharSet(134);
                fontChinaTitle.setFontHeightInPoints((short) 14);
                CellStyle cellStyle = getBorderCellStyle(HorizontalAlignment.LEFT, fontChinaTitle);
                cell.setCellStyle(cellStyle);

                //内容
                if (dataType != null && dataType.equals(DataType.IMAGE) && value != null && value.length() > 5) {

                    addCellImage(cell.getRowIndex(), cell.getColumnIndex(), value, row);
                } else {
                    cell.setCellValue(label + ": " + value);
                }

                //单元格合并情况
                CellRangeAddress cellAddresses = null;
                int lastCol = cell.getColumnIndex();//规避 lastCol 小于 lastRow 异常
                if (i != size - 1) {
                    if ((i + 1) * (colCount / size) - 1 > lastCol) {
                        lastCol = (i + 1) * (colCount / size) - 1;
                    }

                    if (lastCol > cell.getColumnIndex()) {
                        cellAddresses = new CellRangeAddress(cell.getRowIndex(), cell.getRowIndex(), cell.getColumnIndex(), lastCol);
                        sheet.addMergedRegion(cellAddresses);

                    }
                } else {
                    if (colCount - 1 > lastCol) {
                        lastCol = colCount - 1;
                    }

                    if (lastCol > cell.getColumnIndex()) {
                        cellAddresses = new CellRangeAddress(cell.getRowIndex(), cell.getRowIndex(), cell.getColumnIndex(), lastCol);
                        sheet.addMergedRegion(cellAddresses);

                    }

                }

                //为合并后的单元格设置框线
                RegionUtil.setBorderBottom(BorderStyle.THIN, cellAddresses, sheet);
                RegionUtil.setBorderLeft(BorderStyle.THIN, cellAddresses, sheet);
                RegionUtil.setBorderRight(BorderStyle.THIN, cellAddresses, sheet);
                RegionUtil.setBorderTop(BorderStyle.THIN, cellAddresses, sheet);

            }


        }
    }

    CellStyle getBorderCellStyle(HorizontalAlignment alignment, Font font) {
        CellStyle cellStyle = wb.createCellStyle();
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setAlignment(alignment);
        cellStyle.setFont(font);
        return cellStyle;
    }


    void addCellImage(int rowIndex, int colIndex, String value, SXSSFRow row) throws IOException {
        if (value == null || value.length() < 5) {
            return;
        }

        SXSSFDrawing sxssfDrawing = sheet.createDrawingPatriarch();
        ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
        //anchor主要用于设置图片的属性
        XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 255, 255, colIndex, rowIndex, colIndex + 1, rowIndex + 1);
        anchor.setAnchorType(ClientAnchor.AnchorType.DONT_MOVE_DO_RESIZE);


        //获取文件
//        String urlStr =  urlPreFix  + value;
        //todo
        String urlStr =  urlPreFix  + StringUtils.substringAfter(value, Constants.RESOURCE_PREFIX);


//        URL url = new URL(urlStr);
//
//        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//        conn.setRequestMethod("GET");
//        conn.setConnectTimeout(5 * 1000);
//        InputStream inputStream = conn.getInputStream();


        //旋转图片
        BufferedImage bufferedImage = null;
        try {
            bufferedImage = ImageIO.read(new File(urlStr));
        } catch (IOException e) {
            System.err.println("Image reading failed: " + e.getMessage());
            return ;
        }


        BufferedImage rotated = rotateImage(bufferedImage, 270);
        ImageIO.write(rotated, "png", byteArrayOut);
        sxssfDrawing.createPicture(anchor, wb.addPicture(byteArrayOut
                .toByteArray(), HSSFWorkbook.PICTURE_TYPE_PNG));
    }

    //对缓存图片进行旋转操作
    public static BufferedImage rotateImage(final BufferedImage bufferedimage,
                                            final int degree) {
        int w = bufferedimage.getWidth();
        int h = bufferedimage.getHeight();
        int type = bufferedimage.getColorModel().getTransparency();
        BufferedImage img;
        Graphics2D graphics2d;
        (graphics2d = (img = new BufferedImage(h, w, type))
                .createGraphics()).setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        graphics2d.rotate(Math.toRadians(degree), h / 5, w / 2);
        graphics2d.drawImage(bufferedimage, 0, 0, null);
        graphics2d.dispose();
        return img;
    }
}
