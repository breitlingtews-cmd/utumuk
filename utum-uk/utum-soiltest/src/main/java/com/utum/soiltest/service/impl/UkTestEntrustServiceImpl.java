package com.utum.soiltest.service.impl;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.borehole.mapper.ZkSamplingMapper;
import com.utum.common.core.domain.entity.SysDictData;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.DictUtils;
import com.utum.common.utils.JasperUtil;
import com.utum.common.utils.PageUtils;
import com.utum.common.utils.bean.BeanUtils;
import com.utum.common.utils.bean.ModelTableSource;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.domain.UkTestEntrust;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.EntrustProjectVo;
import com.utum.soiltest.domain.vo.RockOrSolidTestVo;
import com.utum.soiltest.domain.vo.ZkEntrustSampingJasperReportVo;
import com.utum.soiltest.mapper.UkEntrustBatchMapper;
import com.utum.soiltest.mapper.UkTestEntrustMapper;
import com.utum.soiltest.mapper.ZkEntrustSampingMapper;
import com.utum.soiltest.service.IUkTestEntrustService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.type.OrientationEnum;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ResourceUtils;

import javax.servlet.http.HttpServletResponse;


/**
 * 【请填写功能名称】Service业务层处理
 *
 * @author pxp
 * @date 2024-06-13
 */
@Service
@Slf4j
public class UkTestEntrustServiceImpl implements IUkTestEntrustService {
    @Autowired
    private UkTestEntrustMapper ukTestEntrustMapper;

    @Autowired
    private ZkEntrustSampingMapper zkEntrustSampingMapper;

    @Autowired
    private UkEntrustBatchMapper ukEntrustBatchMapper;

    @Value("${utum.profile}")
    private String urlPreFix;

    /**
     * 查询【请填写功能名称】
     *
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    @Override
    public UkTestEntrust selectUkTestEntrustById(String id) {
        return ukTestEntrustMapper.selectUkTestEntrustById(id);
    }

    /**
     * 查询【请填写功能名称】列表
     *
     * @param ukTestEntrust 【请填写功能名称】
     * @return 【请填写功能名称】
     */
    @Override
    public List<UkTestEntrust> selectUkTestEntrustList(UkTestEntrust ukTestEntrust) {
        return ukTestEntrustMapper.selectUkTestEntrustList(ukTestEntrust);
    }

    /**
     * 新增【请填写功能名称】
     *
     * @param ukTestEntrust 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int insertUkTestEntrust(UkTestEntrust ukTestEntrust) {
        ukTestEntrust.setId(IdUtils.fastSimpleUUID());
        // 获取当前日期
        Date currentDate = new Date(System.currentTimeMillis());

        // 设置当前日期到 createTime 字段
        ukTestEntrust.setCreateTime(currentDate);
        ukTestEntrust.setUpdateTime(currentDate);
        return ukTestEntrustMapper.insertUkTestEntrust(ukTestEntrust);
    }

    /**
     * 修改【请填写功能名称】
     *
     * @param ukTestEntrust 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int updateUkTestEntrust(UkTestEntrust ukTestEntrust) {
        Date currentDate = new Date(System.currentTimeMillis());
        ukTestEntrust.setUpdateTime(currentDate);
        return ukTestEntrustMapper.updateUkTestEntrust(ukTestEntrust);
    }



    /**
     * 批量删除【请填写功能名称】
     *
     * @param ids 需要删除的【请填写功能名称】主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteUkTestEntrustByIds(ArrayList<String> ids) {

        for (String id : ids) {
            // 删除委托样品
            zkEntrustSampingMapper.deleteByEntrustId(id);
            // 删除委托批次
            ukEntrustBatchMapper.deleteByEntrustId(id);
        }


        return ukTestEntrustMapper.deleteUkTestEntrustByIds(ids);


    }

    /**
     * 删除【请填写功能名称】信息
     *
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteUkTestEntrustById(String id) {
        return ukTestEntrustMapper.deleteUkTestEntrustById(id);
    }


    /**
     * @param response TODO  导出委托单
     * @author pxp
     * @date 2024/6/17 20:16
     * * @param ukTestEntrust
     */
    @Override
    public void downEntrustExcel(UkTestEntrust ukTestEntrust, HttpServletResponse response) throws IOException {
        List<JasperPrint> l= new ArrayList<>();
        File sourceFile = null;
        Map<String, Object> params ;
        
        // 默认页大小为17
        final int PAGE_SIZE = 17;

//        log.info("试验类型:{}",ukTestEntrust.getTestType());
//            if("土样".equals(ukTestEntrust.getTestType())){
//                sourceFile = ResourceUtils.getFile("classpath:jasper/report_entrust_soil.jrxml");
//            } else if("岩样".equals(ukTestEntrust.getTestType())){
//                sourceFile = ResourceUtils.getFile("classpath:jasper/report_entrust_rock.jrxml");
//            } else {
//                //水样
//                sourceFile = ResourceUtils.getFile("classpath:jasper/report_entrust_water.jrxml");
//            }

            log.info("试验类型:{}",ukTestEntrust.getTestType());
            if("土样".equals(ukTestEntrust.getTestType())){
            String path = ukTestEntrustMapper.getSysConfig("report.entrust.soil");
            String [] arr = path.split(",");
            if(arr.length>0){
                String filePath = urlPreFix+ arr[0].replace("/profile","");
                log.info("===============委托模版文件路径:{}==============",filePath);
                sourceFile = new File(filePath);
                log.info("===============委托模版文件绝对路径:{}==============",sourceFile.getAbsolutePath());
            }
            } else if("岩样".equals(ukTestEntrust.getTestType())){
                String path = ukTestEntrustMapper.getSysConfig("report.entrust.rock");
                String [] arr = path.split(",");
                if(arr.length>0){
                    String filePath = urlPreFix+ arr[0].replace("/profile","");
                    log.info("===============委托模版文件路径:{}==============",filePath);
                    sourceFile = new File(filePath);
                    log.info("===============委托模版文件绝对路径:{}==============",sourceFile.getAbsolutePath());
                }
            } else {
                //水样
                String path = ukTestEntrustMapper.getSysConfig("report.entrust.water");
                String [] arr = path.split(",");
                if(arr.length>0){
                    String filePath = urlPreFix+ arr[0].replace("/profile","");
                    log.info("===============委托模版文件路径:{}==============",filePath);
                    sourceFile = new File(filePath);
                    log.info("===============委托模版文件绝对路径:{}==============",sourceFile.getAbsolutePath());
                }
            }
            if(sourceFile == null){
                throw new ServiceException("请上传对应模版文件");
            }

        //封装数据

        // 获取委托批次信息
         params  = getEntrustBatchParams(ukTestEntrust);
        // 获取所有样品委托列表信息
         List<ModelTableSource> allDataList  = getEntrustDataListSourceForPagination(ukTestEntrust);
         
        // 计算总页数
        int totalRecords = 0;
        if (!allDataList.isEmpty() && allDataList.get(0).getTableData() != null) {
            totalRecords = allDataList.get(0).getTableData().getData().size();
        }
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);
        
        log.info("总记录数: {}, 总页数: {}, 每页大小: {}", totalRecords, totalPages, PAGE_SIZE);
        
        // 为每页生成JasperPrint
        List<String> sheetsNames = new ArrayList<>();
        
        for (int pageIndex = 0; pageIndex < totalPages; pageIndex++) {
            // 获取当前页的数据
            List<ModelTableSource> pageDataList = getPagedDataList(ukTestEntrust, pageIndex, PAGE_SIZE);
            
            // 设置分页参数
            Map<String, Object> pageParams = new HashMap<>(params);
            pageParams.put(JRParameter.IS_IGNORE_PAGINATION, Boolean.TRUE);
            pageParams.put("currentPage", pageIndex + 1);
            pageParams.put("totalPages", totalPages);
            
            // 创建数据源
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(pageDataList);
            
            try {
                JasperPrint jasperPrint = JasperUtil.getJasperPrint(sourceFile, pageParams, dataSource);
                jasperPrint.setOrientation(OrientationEnum.LANDSCAPE);//横向打印
                l.add(jasperPrint);
                
                // 添加sheet名称
                String sheetName = ukTestEntrust.getTestType() + "试验委托_第" + (pageIndex + 1) + "页";
                sheetsNames.add(sheetName);
                
                log.info("生成第{}页，sheet名称: {}", pageIndex + 1, sheetName);
                
            } catch (FileNotFoundException e) {
                log.error("试验委托第{}页打印失败:{}", pageIndex + 1, e.getMessage());
                throw new ServiceException("委托第" + (pageIndex + 1) + "页打印失败");
            }
        }
        
        // 如果没有数据，生成一个空页
        if (totalPages == 0) {
            List<ModelTableSource> emptyDataList = getEmptyDataList(ukTestEntrust);
            Map<String, Object> emptyParams = new HashMap<>(params);
            emptyParams.put(JRParameter.IS_IGNORE_PAGINATION, Boolean.TRUE);
            emptyParams.put("currentPage", 1);
            emptyParams.put("totalPages", 1);
            
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(emptyDataList);
            
            try {
                JasperPrint jasperPrint = JasperUtil.getJasperPrint(sourceFile, emptyParams, dataSource);
                jasperPrint.setOrientation(OrientationEnum.LANDSCAPE);
                l.add(jasperPrint);
                sheetsNames.add(ukTestEntrust.getTestType() + "试验委托_第1页");
            } catch (FileNotFoundException e) {
                log.error("试验委托空页打印失败:{}", e.getMessage());
                throw new ServiceException("委托打印失败");
            }
        }
        
        // 导出Excel
        try {
            JasperUtil.exportToExcels(l, response.getOutputStream(), sheetsNames);
            log.info("成功导出{}页Excel文件", sheetsNames.size());
        } catch (Exception e) {
            log.error("Excel导出失败:{}", e.getMessage());
            throw new ServiceException("Excel导出失败");
        }

//        List<SysDictData> testEntrustType = DictUtils.getDictCache("test_entrust_type");
//
//        SysDictData dictData = null;
//        for (SysDictData sysDictData : testEntrustType) {
//            if (sysDictData.getDictValue().equals(ukTestEntrust.getTestType())) {
//                dictData = sysDictData;
//                break;
//            }
//        }
//
//        if (dictData != null) {
//            JSONObject jsonObject = JSONObject.parseObject(dictData.getRemark());
//            Integer row = jsonObject.getInteger("row");
//            Integer colNum = jsonObject.getInteger("colNum");
//            JSONObject setting = jsonObject.getJSONObject("setting");
//            JSONArray data = setting.getJSONArray("data");
//            JSONArray mergeCells = setting.getJSONArray("mergeCells");
//
//            // 创建Excel文件
//            XSSFWorkbook workbook = new XSSFWorkbook();
//            XSSFSheet sheet = workbook.createSheet("委托单");
//
//            // 创建标题行
//            Row titleRow = sheet.createRow(0);
//            Cell titleCell = titleRow.createCell(0);
//            String titleContent = "";
//            if ("水样".equals(ukTestEntrust.getTestType())) {
//                titleContent = "广东省建筑设计研究院集团股份有限公司水质分析试验样品送检委托单";
//            } else if ("岩样".equals(ukTestEntrust.getTestType())) {
//                titleContent = "广东省建筑设计研究院集团股份有限公司岩石芯样试验样品送检委托单";
//            } else {
//                titleContent = "广东省建筑设计研究院集团股份有限公司土工试验样品送检委托单";
//            }
//            titleCell.setCellValue(titleContent);
//
//            // 合并第一行所有列
//            int totalColumns = data.getJSONArray(0).size();
//            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, totalColumns - 1));
//
//            // 设置标题行样式
//            CellStyle titleStyle = workbook.createCellStyle();
//            Font titleFont = workbook.createFont();
//            titleFont.setFontHeightInPoints((short) 16);
//            titleFont.setBold(true);
//            titleStyle.setFont(titleFont);
//            titleStyle.setAlignment(HorizontalAlignment.CENTER);
//            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
//            titleCell.setCellStyle(titleStyle);
//            // 假设屏幕宽度为1200像素
//            int screenWidth = 1920;
//            // 计算平均列宽
//            int averageColumnWidth = screenWidth / totalColumns;
//
//            // 设置所有列宽度
//            for (int i = 0; i < totalColumns; i++) {
//                // 土样和岩样增加试样批号
//                if(i==2&&!"水样".equals(ukTestEntrust.getTestType())){
//                    sheet.setColumnWidth(i, averageColumnWidth * 256*2 / 7); // Excel列宽单位是1/256个字符宽度
//                } else {
//                    sheet.setColumnWidth(i, averageColumnWidth * 256 / 7); // Excel列宽单位是1/256个字符宽度
//                }
//
//            }
//
//            String entrustId = ukTestEntrust.getId();
//            //获取批次信息
//            UkEntrustBatch ukEntrustBatch = ukEntrustBatchMapper.selectUkEntrustBatchByEntrustId(entrustId);
//            boolean hasBatch = (ukEntrustBatch!=null);
//
//
//            // 创建委托信息行
//            Row infoRow = sheet.createRow(1);
//            Cell infoCell = infoRow.createCell(0);
//
//            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy年MM月dd日");
//            String infoText = String.format("委托单位: %s          试验批号: %s          试验编号: %s           送样日期: %s",
//                    nonNull(ukTestEntrust.getEntrustingOrganization()),
//                    nonNull(hasBatch?ukEntrustBatch.getTestBatchNumber():""),
//                    nonNull(hasBatch?ukEntrustBatch.getTestNumber():""),
////                    nonNull(dateFormat.format(ukTestEntrust.getRequiresCompletionDate())),
//                    nonNull(hasBatch?DateUtils.parseDateToStr("yyyy年MM月dd日",ukEntrustBatch.getSampleDeliveryDate()):"")
//            );
//
//            infoCell.setCellValue(infoText);
//
//
//            // 创建委托信息行第二行
//            Row infoRow2 = sheet.createRow(2);
//            Cell infoCell2 = infoRow2.createCell(0);
//
//            String infoText2 = String.format("工程名称: %s          工程地点: %s           收样日期: %s",
//                    nonNull(ukTestEntrust.getProjectName()),
//                    nonNull(""),
//                    nonNull(hasBatch?DateUtils.parseDateToStr("yyyy年MM月dd日",ukEntrustBatch.getSampleCollectionDate()):"")
//            );
//
//            infoCell2.setCellValue(infoText2);
//
//            // 合并第二行所有列
//            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, totalColumns - 1));
//            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, totalColumns - 1));
//
//            // 设置委托信息行样式
//            CellStyle infoStyle = workbook.createCellStyle();
//            infoStyle.setAlignment(HorizontalAlignment.LEFT);
//            infoStyle.setVerticalAlignment(VerticalAlignment.CENTER);
//            infoStyle.setWrapText(true);
//            infoCell.setCellStyle(infoStyle);
//
//            // 填充数据，从第三行开始
//            CellStyle dataStyle = workbook.createCellStyle();
//            dataStyle.setWrapText(true); // 设置单元格内容自动换行
//            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
//            // 设置水平居中
//            dataStyle.setAlignment(HorizontalAlignment.CENTER);
//
//            // 设置边框样式
//            dataStyle.setBorderTop(BorderStyle.THIN);
//            dataStyle.setBorderBottom(BorderStyle.THIN);
//            dataStyle.setBorderLeft(BorderStyle.THIN);
//            dataStyle.setBorderRight(BorderStyle.THIN);
//
//            for (int i = 0; i < data.size(); i++) {
//                JSONArray rowData = data.getJSONArray(i);
//                Row excelRow = sheet.createRow(i + 3); // 数据从第四行开始
//                for (int j = 0; j < rowData.size(); j++) {
//                    Cell cell = excelRow.createCell(j);
//                    Object value = rowData.get(j);
//                    if (value != null) {
//                        cell.setCellValue(value.toString());
//                    }
//                    cell.setCellStyle(dataStyle);
//                }
//            }
//
//            // 设置最后一行固定高度
//            int lastRowIndex = data.size() + 2; // 数据从第四行开始，因此最后一行索引需要加1
//            Row lastRow = sheet.getRow(lastRowIndex);
//            if (lastRow != null) {
//                lastRow.setHeightInPoints(60); // 将最后一行高度设置为40点
//            }
//
//            ZkEntrustSamping zkEntrustSamping = new ZkEntrustSamping();
//
//            zkEntrustSamping.setEntrustId(ukTestEntrust.getId());
//
//            List<ZkEntrustSamping> zkEntrustSampings = zkEntrustSampingMapper.selectZkEntrustSampingList(zkEntrustSamping);
//
//            int j = data.size() + 3;
//            for (ZkEntrustSamping entrustSamping : zkEntrustSampings) {
//
//                Row excelRow = sheet.createRow(j); // 数据从第六行开始
//
//                if ("土样".equals(ukTestEntrust.getTestType())) {
//                    Cell cell0 = excelRow.createCell(0);
//                    cell0.setCellStyle(dataStyle);
//                    cell0.setCellValue(entrustSamping.getStratumCode());
//
//                    Cell cell1 = excelRow.createCell(1);
//                    cell1.setCellStyle(dataStyle);
//                    cell1.setCellValue(entrustSamping.getSampingCode());
//
//
//                    Cell cell2 = excelRow.createCell(2);
//                    cell2.setCellStyle(dataStyle);
//                    cell2.setCellValue(entrustSamping.getBatchSampleNumber());
//
//                    Cell cell3 = excelRow.createCell(3);
//                    cell3.setCellValue(entrustSamping.getSampingDepth());
//                    cell3.setCellStyle(dataStyle);
//
//                    Cell cell4 = excelRow.createCell(4);
//                    cell4.setCellValue(entrustSamping.getSampingName());
//                    cell4.setCellStyle(dataStyle);
//
//                    Cell cell5 = excelRow.createCell(5);
//                    cell5.setCellValue(entrustSamping.getColor());
//                    cell5.setCellStyle(dataStyle);
//
//                    Cell cell6 = excelRow.createCell(6);
//                    cell6.setCellValue(entrustSamping.getStatus());
//                    cell6.setCellStyle(dataStyle);
//
//                    for (int k = 7; k < colNum; k++) {
//
//                        Cell cellK = excelRow.createCell(k);
//                        JSONArray rowData = JSONArray.parseArray(entrustSamping.getData());
//                        if (rowData.size() > k - 7) {
//                            Boolean aBoolean = rowData.getBoolean(k - 7);
//                            if (aBoolean != null && aBoolean) {
//                                cellK.setCellValue("√");
//                            } else {
//                                cellK.setCellValue(" ");
//                            }
//                        } else {
//                            cellK.setCellValue(" ");
//                        }
//
//                        cellK.setCellStyle(dataStyle);
//
//
//                    }
//                }
//                // 创建一个DateTimeFormatter来定义你想要的日期格式
//                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
//                if ("岩样".equals(ukTestEntrust.getTestType())) {
//
//                    Cell cell0 = excelRow.createCell(0);
//                    cell0.setCellStyle(dataStyle);
//                    cell0.setCellValue(entrustSamping.getStratumCode());
//
//                    Cell cell1 = excelRow.createCell(1);
//                    cell1.setCellStyle(dataStyle);
//                    cell1.setCellValue(entrustSamping.getSampingCode());
//
//                    Cell cell2 = excelRow.createCell(2);
//                    cell2.setCellStyle(dataStyle);
//                    cell2.setCellValue(entrustSamping.getBatchSampleNumber());
//
//
//                    Cell cell3 = excelRow.createCell(3);
//                    cell3.setCellValue(entrustSamping.getSampingDepth());
//                    cell3.setCellStyle(dataStyle);
//
//                    Cell cell4 = excelRow.createCell(4);
//                    cell4.setCellValue(entrustSamping.getSampingName());
//                    cell4.setCellStyle(dataStyle);
//
//                    Cell cell5 = excelRow.createCell(5);
//                    cell5.setCellValue(entrustSamping.getColor());
//                    cell5.setCellStyle(dataStyle);
//
//
//                    for (int k = 6; k < colNum; k++) {
//
//                        Cell cellK = excelRow.createCell(k);
//                        JSONArray rowData = JSONArray.parseArray(entrustSamping.getData());
//                        if (rowData.size() > k - 6) {
//                            if(k == 14){
//                                String text = rowData.getString(k - 6);
//                                if (text != null ) {
//                                    cellK.setCellValue(text);
//                                } else {
//                                    cellK.setCellValue("");
//                                }
//                            } else {
//                                Boolean aBoolean = rowData.getBoolean(k - 6);
//                                if (aBoolean != null && aBoolean) {
//                                    cellK.setCellValue("√");
//                                } else {
//                                    cellK.setCellValue(" ");
//                                }
//                            }
//
//                        } else {
//                            cellK.setCellValue(" ");
//                        }
//
//
//                        cellK.setCellStyle(dataStyle);
//
//
//                    }
//                }
//
//                if ("水样".equals(ukTestEntrust.getTestType())) {
//                    Cell cell = excelRow.createCell(0);
//                    cell.setCellStyle(dataStyle);
//                    cell.setCellValue(entrustSamping.getSampingCode());
//
//                    Cell cell1 = excelRow.createCell(1);
//                    cell1.setCellValue(entrustSamping.getSampingDepth());
//                    cell1.setCellStyle(dataStyle);
//
//                    Cell cell2 = excelRow.createCell(2);
//                    cell2.setCellValue(entrustSamping.getSamplingTime().format(formatter));
//                    cell2.setCellStyle(dataStyle);
//
//                    Cell cell3 = excelRow.createCell(3);
//                    cell3.setCellValue("");
//                    cell3.setCellStyle(dataStyle);
//
//
//                    for (int k = 4; k < colNum; k++) {
//
//                        Cell cellK = excelRow.createCell(k);
//                        JSONArray rowData = JSONArray.parseArray(entrustSamping.getData());
//                        if (rowData.size() > k - 4) {
//                            Boolean aBoolean = rowData.getBoolean(k - 4);
//                            if (aBoolean != null && aBoolean) {
//                                cellK.setCellValue("√");
//                            } else {
//                                cellK.setCellValue(" ");
//                            }
//                        } else {
//                            cellK.setCellValue(" ");
//                        }
//
//
//                        cellK.setCellStyle(dataStyle);
//
//
//                    }
//                }
//
//
//                j++;
//            }
//
//            int minRows = 20 + data.size() + 3; // 定义最少行数
//            // 检查行数是否达到最少需要的行数
//            while (j < minRows) {
//                Row extraRow = sheet.createRow(j); // 创建额外的空行
//                for (int i = 0; i < colNum; i++) {
//                    Cell newCell = extraRow.createCell(i);
//                    newCell.setCellValue(""); // 填充空字符串
//                    newCell.setCellStyle(dataStyle); // 应用样式
//                }
//                j++;
//            }
//
//            // 处理合并单元格，从第四行开始
//            for (int i = 0; i < mergeCells.size(); i++) {
//                JSONObject mergeCell = mergeCells.getJSONObject(i);
//                int mergeRow = mergeCell.getInteger("row") + 3; // 合并单元格行号加2
//                int mergeCol = mergeCell.getInteger("col");
//                int rowspan = mergeCell.getInteger("rowspan");
//                int colspan = mergeCell.getInteger("colspan");
//                sheet.addMergedRegion(new CellRangeAddress(mergeRow, mergeRow + rowspan - 1, mergeCol, mergeCol + colspan - 1));
//            }
//
//            // 假设你的sheet已经被创建并且数据已经被添加
//            int lastIndex = sheet.getLastRowNum();  // 获取最后一行的索引
//            int lastColIndex = colNum - 1;  // 假设colNum是你的总列数，最后一列的索引是colNum-1
//
//            // 检查是否有足够的行来进行合并（至少从第六行开始）
//            if (lastIndex >= 5) {
//                // 合并单元格，CellRangeAddress参数分别是：起始行号，终止行号，起始列号，终止列号
//                sheet.addMergedRegion(new CellRangeAddress(5, lastIndex, lastColIndex - 1, lastColIndex));
//
//                // 获取或创建合并后的单元格
//                Row row1 = sheet.getRow(5); // 获取第六行
//                if (row1 == null) row1 = sheet.createRow(5); // 如果不存在，则创建
//                Cell cell = row1.getCell(lastColIndex - 1); // 获取最后一列的单元格
//                if (cell == null) cell = row1.createCell(lastColIndex); // 如果单元格不存在，则创建
//                String content = "";
//                if ("土样".equals(ukTestEntrust.getTestType())) {
//                    content = "说明：\n" +
//                            "1、试验方法执行国标\n《土工试验方法标准》\nGB/T 50123-2019 ；\n土样分类与定名执行国标\n《岩土工程勘察规范》\nGB 50021-2001\n(2009年修订版)。 \n" +
//                            "2、 打√为需要试验项目。\n" +
//                            "3、 常规试验为：含水量，天然密度，液、塑限，比重，剪切试验，固结试验。\n" +
//                            "4、 本院保证检验的公正性、对检验数据负责，为委托方提供的样品及有关资料保密。\n" +
//                            "5、收样人核对样品后，若发现样品与委托单不符，应及时与委托方联系查验后方可试验。\n" +
//                            "6、本院地址：           广州市流花路97号，       联系电话：(020)86681471";
//                } else if ("水样".equals(ukTestEntrust.getTestType())) {
//                    content = "说明：\n" +
//                            "1、试验方法执行国标《岩土\n工程勘察规范》GB 50021-\n2001(2009年版)。\n" +
//                            "2、试验方法执行《水电水利\n工程地质勘察水质分析规程\n》NB/T 3052-2015。 \n" +
//                            "3、打√为需要试验项目。\n" +
//                            "4、保证检验的公正性、对检验数据负责，为委托方提供的样品及有关资料保密。\n" +
//                            "5、收样人核对样品后，若发现样品与委托单不符，应及时与委托方联系查验后方可试验。\n" +
//                            "6、本院地址：广州市流花路97号，联系电话：\n(020)86681471";
//                }else if ("岩样".equals(ukTestEntrust.getTestType())) {
//                    content = "说明：\n" +
//                            "1、试验方法执行《工程岩体试验方法标准》GB/T 50266-2013；岩样分类与定名执行   《城市轨道交通岩土工程勘察规范》 GB 50307-2012 。\n" +
//                            "2、打√为需要试验项目。\n" +
//                            "3、委托方确认检测项目、检验依据，保证所提供样品和资料的真实性。\n" +
//                            "4、本院保证检验的公正性、对检验数据负责，为委托方提供的样品及有关资料保密。\n" +
//                            "5、收样人核对样品后，若发现样品与委托单不符，应及时与委托方联系查验后方可试验。\n" +
//                            "6、本院地址：广州市流花路97号，联系电话：\n(020)86681471";
//                }
//                // 设置单元格内容
//                cell.setCellValue(content);
//
//                Font font = workbook.createFont();
//                font.setFontHeightInPoints((short) 10); // 设置字体大小为10点
//                font.setFontName("Arial"); // 可以设置字体类型，这里使用Arial
//
//                // 如果需要，也可以设置样式
//                CellStyle style = workbook.createCellStyle();
//                style.setFont(font);
//                style.setAlignment(HorizontalAlignment.LEFT);  // 水平
//                style.setVerticalAlignment(VerticalAlignment.CENTER);  // 垂直居中
//                cell.setCellStyle(style);
//            }
//
//            // 设置响应头
//            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//            response.setHeader("Content-Disposition", "attachment;filename=entrust_data.xlsx");
//
//            // 写入Excel文件并关闭
//            workbook.write(response.getOutputStream());
//            workbook.close();
//        } else {
//            // 处理字典数据为空的情况
//            response.sendError(HttpServletResponse.SC_NOT_FOUND, "没有找到相关的字典数据");
//        }
    }

    /**
     * 获取分页用的完整数据列表（不限制20行）
     * @param ukTestEntrust
     * @return
     */
    private List<ModelTableSource> getEntrustDataListSourceForPagination(UkTestEntrust ukTestEntrust) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        ZkEntrustSamping zkEntrustSamping = new ZkEntrustSamping();

        zkEntrustSamping.setEntrustId(ukTestEntrust.getId());

        List<ZkEntrustSamping> sampingList = zkEntrustSampingMapper.selectZkEntrustSampingList(zkEntrustSamping);
        
        // 根据batchSampleNumber排序，空值排在最后
        sortByBatchSampleNumberWithBlanksLast(sampingList);
        
        List<ZkEntrustSampingJasperReportVo> arrayList = sampingList.stream().map(samping -> {
            ZkEntrustSampingJasperReportVo jasperReportVo = new ZkEntrustSampingJasperReportVo();
            BeanUtils.copyBeanProp(jasperReportVo, samping);
            String sd = samping.getSamplingTime().format(formatter);
            jasperReportVo.setSamplingDate(sd);
            JSONArray arr = JSON.parseArray(samping.getData());
            if(arr!=null&&arr.size()>0){
                if("土样".equals(ukTestEntrust.getTestType())){

                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                Boolean a0 = (Boolean) arr.get(0);
                                jasperReportVo.setDataCommon(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataParticleAnalysis(a1);
                                break;
                            case 2:
                                Boolean a2 = (Boolean) arr.get(2);
                                jasperReportVo.setDataCoefficientConsolidation(a2);
                                break;
                            case 3:
                                Boolean a3 = (Boolean) arr.get(3);
                                jasperReportVo.setDataHighPressureConsolidation(a3);
                                break;
                            case 4:
                                Boolean a4 = (Boolean) arr.get(4);
                                jasperReportVo.setDataConsolidationQuickShear(a4);
                                break;
                            case 5:
                                Boolean a5 = (Boolean) arr.get(5);
                                jasperReportVo.setDataUnlimited(a5);
                                break;
                            case 6:
                                Boolean a6 = (Boolean) arr.get(6);
                                jasperReportVo.setDataContractionTest(a6);
                                break;
                            case 7:
                                Boolean a7 = (Boolean) arr.get(7);
                                jasperReportVo.setDataThermalPhysics(a7);
                                break;
                            case 8:
                                Boolean a8 = (Boolean) arr.get(8);
                                jasperReportVo.setDataOrganicMatter(a8);
                                break;
                            case 9:
                                Boolean a9 = (Boolean) arr.get(9);
                                jasperReportVo.setDataPenetrationTest(a9);
                                break;
                            case 10:
                                Boolean a10 = (Boolean) arr.get(10);
                                jasperReportVo.setDataTriaxialTest(a10);
                                break;
                            case 11:
                                Boolean a11 = (Boolean) arr.get(11);
                                jasperReportVo.setDataNaturalSlope(a11);
                                break;
                            case 12:
                                Boolean a12 = (Boolean) arr.get(12);
                                jasperReportVo.setDataFreeExpansion(a12);
                                break;
                            case 13:
                                Boolean a13 = (Boolean) arr.get(13);
                                jasperReportVo.setDataCorrosive(a13);
                                break;
                            case 14:
                                String a14 = (String) arr.get(14);
                                jasperReportVo.setDataOther(a14);
                                break;

                        }
                    }


                } else if("岩样".equals(ukTestEntrust.getTestType())){
                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                Boolean a0 = (Boolean) arr.get(0);
                                jasperReportVo.setDataNatural(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataAirDry(a1);
                                break;
                            case 2:
                                Boolean a2 = (Boolean) arr.get(2);
                                jasperReportVo.setDataSaturation(a2);
                                break;
                            case 3:
                                Boolean a3 = (Boolean) arr.get(3);
                                jasperReportVo.setDataSofteningCoefficient(a3);
                               break;
                            case 4:
                                Boolean a4 = (Boolean) arr.get(4);
                                jasperReportVo.setDataDensity(a4);
                                break;
                            case 5:
                                Boolean a5 = (Boolean) arr.get(5);
                                jasperReportVo.setDataThermalPhysics(a5);
                                break;
                            case 6:
                                Boolean a6 = (Boolean) arr.get(6);
                                jasperReportVo.setDataPointLoad(a6);
                                break;
                            case 7:
                                Boolean a7 = (Boolean) arr.get(7);
                                jasperReportVo.setDataWaveSpeed(a7);
                                break;
                            case 8:
                                String a8 = (String) arr.get(8);
                                jasperReportVo.setDataSpecialRequest(a8);
                                break;
                         }
                    }
                } else {

                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                String a0 = (String) arr.get(0);
                                jasperReportVo.setWaterSource(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataWater(a1);
                                break;
                            case 2:
                                String a2 = (String) arr.get(2);
                                jasperReportVo.setDataSpecialRequest(a2);
                                break;

                        }
                    }
                }
            }
            return jasperReportVo;
        }).collect(Collectors.toList());
        
        // 不限制行数，返回所有数据
        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        mts.setTableData(new JRBeanCollectionDataSource(arrayList));
        List<ModelTableSource> mlist = new ArrayList<ModelTableSource>();
        mlist.add(mts);
        return mlist;
    }

    /**
     * 获取指定页的数据列表
     * @param ukTestEntrust
     * @param pageIndex 页索引（从0开始）
     * @param pageSize 页大小
     * @return
     */
    private List<ModelTableSource> getPagedDataList(UkTestEntrust ukTestEntrust, int pageIndex, int pageSize) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        ZkEntrustSamping zkEntrustSamping = new ZkEntrustSamping();

        zkEntrustSamping.setEntrustId(ukTestEntrust.getId());

        List<ZkEntrustSamping> sampingList = zkEntrustSampingMapper.selectZkEntrustSampingList(zkEntrustSamping);
        
        // 根据batchSampleNumber排序，空值排在最后
        sortByBatchSampleNumberWithBlanksLast(sampingList);
        
        // 计算分页范围
        int startIndex = pageIndex * pageSize;
        int endIndex = Math.min(startIndex + pageSize, sampingList.size());
        
        // 获取当前页的数据
        List<ZkEntrustSamping> pagedSampingList = sampingList.subList(startIndex, endIndex);
        
        List<ZkEntrustSampingJasperReportVo> arrayList = pagedSampingList.stream().map(samping -> {
            ZkEntrustSampingJasperReportVo jasperReportVo = new ZkEntrustSampingJasperReportVo();
            BeanUtils.copyBeanProp(jasperReportVo, samping);
            String sd = samping.getSamplingTime().format(formatter);
            jasperReportVo.setSamplingDate(sd);
            JSONArray arr = JSON.parseArray(samping.getData());
            if(arr!=null&&arr.size()>0){
                if("土样".equals(ukTestEntrust.getTestType())){

                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                Boolean a0 = (Boolean) arr.get(0);
                                jasperReportVo.setDataCommon(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataParticleAnalysis(a1);
                                break;
                            case 2:
                                Boolean a2 = (Boolean) arr.get(2);
                                jasperReportVo.setDataCoefficientConsolidation(a2);
                                break;
                            case 3:
                                Boolean a3 = (Boolean) arr.get(3);
                                jasperReportVo.setDataHighPressureConsolidation(a3);
                                break;
                            case 4:
                                Boolean a4 = (Boolean) arr.get(4);
                                jasperReportVo.setDataConsolidationQuickShear(a4);
                                break;
                            case 5:
                                Boolean a5 = (Boolean) arr.get(5);
                                jasperReportVo.setDataUnlimited(a5);
                                break;
                            case 6:
                                Boolean a6 = (Boolean) arr.get(6);
                                jasperReportVo.setDataContractionTest(a6);
                                break;
                            case 7:
                                Boolean a7 = (Boolean) arr.get(7);
                                jasperReportVo.setDataThermalPhysics(a7);
                                break;
                            case 8:
                                Boolean a8 = (Boolean) arr.get(8);
                                jasperReportVo.setDataOrganicMatter(a8);
                                break;
                            case 9:
                                Boolean a9 = (Boolean) arr.get(9);
                                jasperReportVo.setDataPenetrationTest(a9);
                                break;
                            case 10:
                                Boolean a10 = (Boolean) arr.get(10);
                                jasperReportVo.setDataTriaxialTest(a10);
                                break;
                            case 11:
                                Boolean a11 = (Boolean) arr.get(11);
                                jasperReportVo.setDataNaturalSlope(a11);
                                break;
                            case 12:
                                Boolean a12 = (Boolean) arr.get(12);
                                jasperReportVo.setDataFreeExpansion(a12);
                                break;
                            case 13:
                                Boolean a13 = (Boolean) arr.get(13);
                                jasperReportVo.setDataCorrosive(a13);
                                break;
                            case 14:
                                String a14 = (String) arr.get(14);
                                jasperReportVo.setDataOther(a14);
                                break;

                        }
                    }


                } else if("岩样".equals(ukTestEntrust.getTestType())){
                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                Boolean a0 = (Boolean) arr.get(0);
                                jasperReportVo.setDataNatural(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataAirDry(a1);
                                break;
                            case 2:
                                Boolean a2 = (Boolean) arr.get(2);
                                jasperReportVo.setDataSaturation(a2);
                                break;
                            case 3:
                                Boolean a3 = (Boolean) arr.get(3);
                                jasperReportVo.setDataSofteningCoefficient(a3);
                               break;
                            case 4:
                                Boolean a4 = (Boolean) arr.get(4);
                                jasperReportVo.setDataDensity(a4);
                                break;
                            case 5:
                                Boolean a5 = (Boolean) arr.get(5);
                                jasperReportVo.setDataThermalPhysics(a5);
                                break;
                            case 6:
                                Boolean a6 = (Boolean) arr.get(6);
                                jasperReportVo.setDataPointLoad(a6);
                                break;
                            case 7:
                                Boolean a7 = (Boolean) arr.get(7);
                                jasperReportVo.setDataWaveSpeed(a7);
                                break;
                            case 8:
                                String a8 = (String) arr.get(8);
                                jasperReportVo.setDataSpecialRequest(a8);
                                break;
                         }
                    }
                } else {

                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                String a0 = (String) arr.get(0);
                                jasperReportVo.setWaterSource(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataWater(a1);
                                break;
                            case 2:
                                String a2 = (String) arr.get(2);
                                jasperReportVo.setDataSpecialRequest(a2);
                                break;

                        }
                    }
                }
            }
            return jasperReportVo;
        }).collect(Collectors.toList());
        
        // 如果当前页数据不足pageSize，用空行填充到pageSize
        while (arrayList.size() < pageSize) {
            arrayList.add(new ZkEntrustSampingJasperReportVo());
        }
        
        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        mts.setTableData(new JRBeanCollectionDataSource(arrayList));
        List<ModelTableSource> mlist = new ArrayList<ModelTableSource>();
        mlist.add(mts);
        return mlist;
    }

    /**
     * 获取空数据列表（用于没有数据时生成空页）
     * @param ukTestEntrust
     * @return
     */
    private List<ModelTableSource> getEmptyDataList(UkTestEntrust ukTestEntrust) {
        List<ZkEntrustSampingJasperReportVo> arrayList = new ArrayList<>();
        
        // 生成20个空行
        for(int i = 0; i < 20; i++){
            arrayList.add(new ZkEntrustSampingJasperReportVo());
        }
        
        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        mts.setTableData(new JRBeanCollectionDataSource(arrayList));
        List<ModelTableSource> mlist = new ArrayList<ModelTableSource>();
        mlist.add(mts);
        return mlist;
    }

    /**
     * 样品委托列表信息（保持原有方法兼容性）
     * @param ukTestEntrust
     * @return
     */
    private List<ModelTableSource> getEntrustDataListSource(UkTestEntrust ukTestEntrust) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        ZkEntrustSamping zkEntrustSamping = new ZkEntrustSamping();

        zkEntrustSamping.setEntrustId(ukTestEntrust.getId());

        List<ZkEntrustSamping> sampingList = zkEntrustSampingMapper.selectZkEntrustSampingList(zkEntrustSamping);
        
        // 根据batchSampleNumber排序，空值排在最后
        sortByBatchSampleNumberWithBlanksLast(sampingList);
        
        List<ZkEntrustSampingJasperReportVo> arrayList = sampingList.stream().map(samping -> {
            ZkEntrustSampingJasperReportVo jasperReportVo = new ZkEntrustSampingJasperReportVo();
            BeanUtils.copyBeanProp(jasperReportVo, samping);
            String sd = samping.getSamplingTime().format(formatter);
            jasperReportVo.setSamplingDate(sd);
            JSONArray arr = JSON.parseArray(samping.getData());
            if(arr!=null&&arr.size()>0){
                if("土样".equals(ukTestEntrust.getTestType())){

                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                Boolean a0 = (Boolean) arr.get(0);
                                jasperReportVo.setDataCommon(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataParticleAnalysis(a1);
                                break;
                            case 2:
                                Boolean a2 = (Boolean) arr.get(2);
                                jasperReportVo.setDataCoefficientConsolidation(a2);
                                break;
                            case 3:
                                Boolean a3 = (Boolean) arr.get(3);
                                jasperReportVo.setDataHighPressureConsolidation(a3);
                                break;
                            case 4:
                                Boolean a4 = (Boolean) arr.get(4);
                                jasperReportVo.setDataConsolidationQuickShear(a4);
                                break;
                            case 5:
                                Boolean a5 = (Boolean) arr.get(5);
                                jasperReportVo.setDataUnlimited(a5);
                                break;
                            case 6:
                                Boolean a6 = (Boolean) arr.get(6);
                                jasperReportVo.setDataContractionTest(a6);
                                break;
                            case 7:
                                Boolean a7 = (Boolean) arr.get(7);
                                jasperReportVo.setDataThermalPhysics(a7);
                                break;
                            case 8:
                                Boolean a8 = (Boolean) arr.get(8);
                                jasperReportVo.setDataOrganicMatter(a8);
                                break;
                            case 9:
                                Boolean a9 = (Boolean) arr.get(9);
                                jasperReportVo.setDataPenetrationTest(a9);
                                break;
                            case 10:
                                Boolean a10 = (Boolean) arr.get(10);
                                jasperReportVo.setDataTriaxialTest(a10);
                                break;
                            case 11:
                                Boolean a11 = (Boolean) arr.get(11);
                                jasperReportVo.setDataNaturalSlope(a11);
                                break;
                            case 12:
                                Boolean a12 = (Boolean) arr.get(12);
                                jasperReportVo.setDataFreeExpansion(a12);
                                break;
                            case 13:
                                Boolean a13 = (Boolean) arr.get(13);
                                jasperReportVo.setDataCorrosive(a13);
                                break;
                            case 14:
                                String a14 = (String) arr.get(14);
                                jasperReportVo.setDataOther(a14);
                                break;

                        }
                    }


                } else if("岩样".equals(ukTestEntrust.getTestType())){
                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                Boolean a0 = (Boolean) arr.get(0);
                                jasperReportVo.setDataNatural(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataAirDry(a1);
                                break;
                            case 2:
                                Boolean a2 = (Boolean) arr.get(2);
                                jasperReportVo.setDataSaturation(a2);
                                break;
                            case 3:
                                Boolean a3 = (Boolean) arr.get(3);
                                jasperReportVo.setDataSofteningCoefficient(a3);
                               break;
                            case 4:
                                Boolean a4 = (Boolean) arr.get(4);
                                jasperReportVo.setDataDensity(a4);
                                break;
                            case 5:
                                Boolean a5 = (Boolean) arr.get(5);
                                jasperReportVo.setDataThermalPhysics(a5);
                                break;
                            case 6:
                                Boolean a6 = (Boolean) arr.get(6);
                                jasperReportVo.setDataPointLoad(a6);
                                break;
                            case 7:
                                Boolean a7 = (Boolean) arr.get(7);
                                jasperReportVo.setDataWaveSpeed(a7);
                                break;
                            case 8:
                                String a8 = (String) arr.get(8);
                                jasperReportVo.setDataSpecialRequest(a8);
                                break;
                         }
                    }
                } else {

                    for (int i = 0; i < arr.size(); i++) {
                        switch (i) {
                            case 0:
                                String a0 = (String) arr.get(0);
                                jasperReportVo.setWaterSource(a0);
                                break;
                            case 1:
                                Boolean a1 = (Boolean) arr.get(1);
                                jasperReportVo.setDataWater(a1);
                                break;
                            case 2:
                                String a2 = (String) arr.get(2);
                                jasperReportVo.setDataSpecialRequest(a2);
                                break;

                        }
                    }
                }
            }
            return jasperReportVo;
        }).collect(Collectors.toList());
        //打印最多20行
        if(arrayList.size()<20){
            int leftSize = 18 - arrayList.size();
            for(int i = 0;i<leftSize;i++){
                arrayList.add(new ZkEntrustSampingJasperReportVo());
            }
        }
        ModelTableSource mts = new ModelTableSource();
        mts.setDate(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        mts.setTableData(new JRBeanCollectionDataSource(arrayList));
        List<ModelTableSource> mlist = new ArrayList<ModelTableSource>();
        mlist.add(mts);
        return mlist;
    }

    /**
     * 委托批次信息
     * @param ukTestEntrust
     * @return
     */
    private Map<String, Object> getEntrustBatchParams(UkTestEntrust ukTestEntrust) {
        Map<String, Object> params = new HashMap<>();
        // 若请求中未携带完整委托信息，优先补齐数据库记录，避免导出参数缺失
        if (!isBlank(ukTestEntrust.getId())
                && (isBlank(ukTestEntrust.getProjectId()) || isBlank(ukTestEntrust.getEntrustingOrganization()))) {
            UkTestEntrust dbEntrust = ukTestEntrustMapper.selectUkTestEntrustById(ukTestEntrust.getId());
            if (dbEntrust != null) {
                if (isBlank(ukTestEntrust.getProjectId())) {
                    ukTestEntrust.setProjectId(dbEntrust.getProjectId());
                }
                if (isBlank(ukTestEntrust.getEntrustingOrganization())) {
                    ukTestEntrust.setEntrustingOrganization(dbEntrust.getEntrustingOrganization());
                }
            }
        }

        EntrustProjectVo projectInfo = ukEntrustBatchMapper.getProjectInfo(ukTestEntrust.getProjectId());

        String entrustingOrganization = ukTestEntrust.getEntrustingOrganization();
        // 下载委托单时，若委托单位为空，则默认使用委托对应项目的业主单位
        if (isBlank(entrustingOrganization) && projectInfo != null) {
            entrustingOrganization = projectInfo.getOwnerCompany();
        }
        params.put("entrustingOrganization", entrustingOrganization);

        if (projectInfo != null) {
            // 去除 projectName 中空格、换行、制表符
            String projectName = projectInfo.getProjectName();
            if (projectName != null) {
                projectName = projectName.replaceAll("\\s+", "");
            }
            params.put("projectName", projectName);
        }

        String entrustId = ukTestEntrust.getId();
        // 获取批次信息
        UkEntrustBatch ukEntrustBatch = ukEntrustBatchMapper.selectUkEntrustBatchByEntrustId(entrustId);
        if (ukEntrustBatch != null) {
            params.put("testBatchNumber", ukEntrustBatch.getTestBatchNumber());
            params.put("testNumber", ukEntrustBatch.getTestNumber());
            params.put("sampleDeliveryDate", DateUtils.parseDateToStr("yyyy年MM月dd日", ukEntrustBatch.getSampleDeliveryDate()));
            params.put("sampleCollectionDate", DateUtils.parseDateToStr("yyyy年MM月dd日", ukEntrustBatch.getSampleCollectionDate()));
            params.put("sampleDeliveryUser", null);
            params.put("sampleCollectionUser", null);
            params.put("sampleDeliveryUserSign", null);
            params.put("sampleCollectionSign", null);
        }
        return params;
    }

    private String nonNull(Object obj) {
        return obj != null ? obj.toString() : "";
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void sortByBatchSampleNumberWithBlanksLast(List<ZkEntrustSamping> sampingList) {
        sampingList.sort(Comparator.comparing(
                samping -> isBlank(samping.getBatchSampleNumber()) ? null : samping.getBatchSampleNumber(),
                Comparator.nullsLast(Comparator.naturalOrder())
        ));
    }


    @Autowired
    ZkSamplingMapper zkSamplingMapper;


    @Autowired
    ZkDesignMapper zkDesignMapper;


    /**
     * @author pxp
     * @date 2024/6/17 9:34
     * * @param id
     * * @return String
     * TODO  获取项目中该委托 的样品及未委托的样品
     */
    @Override
    public HashMap<String, Object> getSampingByEntrustId(String entrustId, String projectId, String type) {

//        System.out.println(projectId);
//        System.out.println(entrustId);
//        System.out.println(type);
        log.info("项目Id：{}",projectId);
        log.info("委托Id：{}",entrustId);
        log.info("试验类型：{}",type);
        List<ZkSampling> zkSamplingByProject = zkSamplingMapper.getNoEntrustSamplingByProject(type, projectId);
        // 如果是土样还需要加入岩样的强风化地层样品
//        if("土样".equals(type)){
//            List<ZkSampling> zkStrongWeatheringSamplingByProject = zkSamplingMapper.getNoEntrustStrongWeatheringSamplingByProject( projectId);
//            zkSamplingByProject.addAll(zkStrongWeatheringSamplingByProject);
//        }
        List<ZkSampling> oldSampling = zkSamplingMapper.getEntrustSamplingByType(entrustId);
        // 初始化两个HashMap，分别用于存储所有样品和排除旧样品的样品
        HashMap<String, List<Option>> treeOptions = new HashMap<>();
        HashMap<String, List<Option>> treeOptionsExcludeOld = new HashMap<>();

        for (int i = 0; i < zkSamplingByProject.size(); i++) {
            ZkSampling zkSampling = zkSamplingByProject.get(i);
            String samplingType = zkSampling.getSamplingType();

//            if (samplingType.equals(zkSamplingType[addSamplingType]) || samplingType.equals(zkSamplingType4App[addSamplingType])) {
            String samplingCode = zkSampling.getSamplingCode();

            String belongOpenHoleId = zkSampling.getBoreholeId();
            ZkDesign zkDesign = zkDesignMapper.selectById(belongOpenHoleId);
            String boreCode = zkDesign.getBoreholeCode();

            Option option = new Option(samplingCode, zkSampling.getId().toString(), boreCode, samplingCode);
            // 为所有样品构建树形结构，内层仅使用样品编号
            treeOptions.computeIfAbsent(boreCode, k -> new ArrayList<>()).add(option);


//            }
        }

        for (int i = 0; i < oldSampling.size(); i++) {
            ZkSampling zkSampling = oldSampling.get(i);
            String samplingType = zkSampling.getSamplingType();

//            if (samplingType.equals(zkSamplingType[addSamplingType]) || samplingType.equals(zkSamplingType4App[addSamplingType])) {
            String samplingCode = zkSampling.getSamplingCode();

            String belongOpenHoleId = zkSampling.getBoreholeId();
            ZkDesign zkDesign = zkDesignMapper.selectById(belongOpenHoleId);
            String boreCode = zkDesign.getBoreholeCode();
            Option option = new Option(samplingCode, zkSampling.getId().toString(), boreCode, samplingCode);
            // 为所有样品构建树形结构，内层仅使用样品编号
            treeOptionsExcludeOld.computeIfAbsent(boreCode, k -> new ArrayList<>()).add(option);

//            }
        }
        List<Option> optionList = new ArrayList<>();
        List<Option> oldOptionList = new ArrayList<>();


        treeOptions.forEach((key, value) -> {
            Option option = new Option(key, key, null, null);
            option.children = value;
            optionList.add(option);
        });

        treeOptionsExcludeOld.forEach((key, value) -> {
            Option option = new Option(key, key, null, null);
            option.children = value;
            oldOptionList.add(option);
        });

        // 最后，将树形结构存储到HashMap中返回
        HashMap<String, Object> map = new HashMap<>();
        map.put("treeOptions", optionList);
        map.put("treeOptionsExcludeOld", oldOptionList);

        return map;


    }


    @Data
    public class Option {
        String label;

        String value;

        //存钻孔编号
        String boreCode;
        //存样品编号
        String samplingCode;

        List<Option> children;

        public Option(String label, String value, String boreCode, String samplingCode) {
            this.label = label;
            this.value = value;
            this.boreCode = boreCode;
            this.samplingCode = samplingCode;
        }

    }

    /**
     * 根据委托计算获取样和送样时间
     *
     * @param entrustId 委托id
     * @return 取样和送样时间
     */
    @Override
    public HashMap<String, Object> getSampingEntrustDateInfo(String entrustId) {
        HashMap<String, Object> map = new HashMap<>();
        //送样日期用委托单最后提交时间
        //收样日期用本委托单第一个扫码收样的时间
         String sampleCollectionDate =  zkEntrustSampingMapper.getLatestSampingDate(entrustId);
         DateUtils.parseDate(sampleCollectionDate);
         String sampleCollectionDateStr = sampleCollectionDate!=null?  DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD,DateUtils.parseDate(sampleCollectionDate)): DateUtils.getDate();
         map.put("sampleCollectionDate",sampleCollectionDateStr);

         UkTestEntrust ukTestEntrust = ukTestEntrustMapper.selectUkTestEntrustById(entrustId);
         String sampleDeliveryDateStr = ukTestEntrust.getEntrustDate()!=null? DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD,ukTestEntrust.getEntrustDate()):DateUtils.getDate();
        map.put("sampleDeliveryDate",sampleDeliveryDateStr);

         return map;
    }

    /**
     * 下载土工试验项目表
     * @param ukTestEntrust 委托信息
     * @param response      excel
     */
    @Override
    public void downEntrustTestExcel(UkTestEntrust ukTestEntrust, HttpServletResponse response) {
        try {
            // 查询委托样品数据
            List<RockOrSolidTestVo> dataList = zkEntrustSampingMapper.selectZkEntrustSampingListByEntrustId(ukTestEntrust.getId());
            
            // 从 classpath 读取模板文件
            java.io.InputStream templateStream = this.getClass().getClassLoader().getResourceAsStream("template/土工试验项目表-模板.xls");
            if (templateStream == null) {
                throw new ServiceException("土工试验项目表模板文件不存在: template/土工试验项目表-模板.xls");
            }
            
            org.apache.poi.hssf.usermodel.HSSFWorkbook workbook = new org.apache.poi.hssf.usermodel.HSSFWorkbook(templateStream);
            org.apache.poi.hssf.usermodel.HSSFSheet sheet = workbook.getSheetAt(0);
            templateStream.close();
            
            // 从第1行开始填充数据（索引0，无表头）
            int startRowIndex = 0;
            
            for (int i = 0; i < dataList.size(); i++) {
                RockOrSolidTestVo vo = dataList.get(i);
                org.apache.poi.ss.usermodel.Row row = sheet.getRow(startRowIndex + i);
                if (row == null) {
                    row = sheet.createRow(startRowIndex + i);
                }
                
                // 第一列（索引0）：空着
                org.apache.poi.ss.usermodel.Cell cell0 = row.getCell(0);
                if (cell0 == null) {
                    cell0 = row.createCell(0);
                }
                // 不设置值，保持空
                
                // 第二列（索引1）：试样编号 batchSampleNumber
                org.apache.poi.ss.usermodel.Cell cell1 = row.getCell(1);
                if (cell1 == null) {
                    cell1 = row.createCell(1);
                }
                cell1.setCellValue(vo.getBatchSampleNumber() != null ? vo.getBatchSampleNumber() : "");
                
                // 第三列（索引2）：深度 sampingDepth
                org.apache.poi.ss.usermodel.Cell cell2 = row.getCell(2);
                if (cell2 == null) {
                    cell2 = row.createCell(2);
                }
                cell2.setCellValue(vo.getSampingDepth() != null ? vo.getSampingDepth() : "");
                
                // 第四列（索引3）：野外编号 sampingCode
                org.apache.poi.ss.usermodel.Cell cell3 = row.getCell(3);
                if (cell3 == null) {
                    cell3 = row.createCell(3);
                }
                cell3.setCellValue(vo.getSampingCode() != null ? vo.getSampingCode() : "");
                
                // 第五列（索引4）：备注，空着
                org.apache.poi.ss.usermodel.Cell cell4 = row.getCell(4);
                if (cell4 == null) {
                    cell4 = row.createCell(4);
                }
                // 不设置值，保持空
            }
            
            // 设置响应头
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            String fileName = java.net.URLEncoder.encode("土工试验项目表", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xls");
            
            // 写出到响应流
            workbook.write(response.getOutputStream());
            workbook.close();
            
        } catch (IOException e) {
            log.error("导出土工试验项目表失败:{}", e.getMessage());
            throw new ServiceException("导出土工试验项目表失败: " + e.getMessage());
        }
    }


    /**
     * 导出岩样原始记录表
     * @param ukTestEntrust
     * @param response
     */
    @Override
    public void downRockRecordExcel(UkTestEntrust ukTestEntrust, HttpServletResponse response) throws IOException {
        List<JasperPrint> jasperPrintList = new ArrayList<>();
        File sourceFile = null;
        Map<String, Object> params;

        // 默认页大小为6行
        final int PAGE_SIZE = 6;

        String path = ukTestEntrustMapper.getSysConfig("report.rock.compression.record");
        String [] arr = path.split(",");
        if(arr.length>0){
            String filePath = urlPreFix+ arr[0].replace("/profile","");
            log.info("===============委托模版文件路径:{}==============",filePath);

            sourceFile = new File(filePath);
//            sourceFile = ResourceUtils.getFile("classpath:jasper/rock_compression_record.jrxml");
            log.info("===============委托模版文件绝对路径:{}==============",sourceFile.getAbsolutePath());
        } else {
            throw new ServiceException("岩样原始记录模板文件未找到");
        }

        // 查询委托样品数据
        ZkEntrustSamping query = new ZkEntrustSamping();
        query.setEntrustId(ukTestEntrust.getId());
        List<ZkEntrustSamping> rockEntrustSampingList = zkEntrustSampingMapper.selectZkEntrustSampingList(query);

        // 封装报表参数
        params = getRockRecordParams(ukTestEntrust);

        // 计算总页数
        int totalRecords = rockEntrustSampingList.size();
        int totalPages = totalRecords == 0 ? 1 : (int) Math.ceil((double) totalRecords / PAGE_SIZE);

        log.info("总记录数: {}, 总页数: {}, 每页大小: {}", totalRecords, totalPages, PAGE_SIZE);

        // 为每页生成JasperPrint
        List<String> sheetsNames = new ArrayList<>();

        for (int pageIndex = 0; pageIndex < totalPages; pageIndex++) {
            // 获取当前页的数据
            List<RockRecordTestData> pageDataList = getPagedRockRecordData(rockEntrustSampingList, pageIndex, PAGE_SIZE);

            // 设置分页参数
            Map<String, Object> pageParams = new HashMap<>(params);
            pageParams.put(JRParameter.IS_IGNORE_PAGINATION, Boolean.TRUE);
            pageParams.put("currentPage", pageIndex + 1);
            pageParams.put("totalPages", totalPages);

            // 创建数据源
            JRBeanCollectionDataSource testDataSource = new JRBeanCollectionDataSource(pageDataList);
            pageParams.put("testDataset", testDataSource);

            try {
                JasperPrint jasperPrint = JasperUtil.getJasperPrint(sourceFile, pageParams, new JRBeanCollectionDataSource(Collections.singletonList(new Object())));
                jasperPrint.setOrientation(OrientationEnum.LANDSCAPE);//横向打印
                jasperPrintList.add(jasperPrint);

                // 添加sheet名称
                String sheetName = "岩样原始记录_第" + (pageIndex + 1) + "页";
                sheetsNames.add(sheetName);

                log.info("生成第{}页，sheet名称: {}", pageIndex + 1, sheetName);

            } catch (FileNotFoundException e) {
                log.error("岩样原始记录第{}页打印失败:{}", pageIndex + 1, e.getMessage());
                throw new ServiceException("岩样原始记录第" + (pageIndex + 1) + "页打印失败");
            }
        }

        // 导出Excel
        try {
            JasperUtil.exportToExcels(jasperPrintList, response.getOutputStream(), sheetsNames);
            log.info("成功导出{}页Excel文件", sheetsNames.size());
        } catch (Exception e) {
            log.error("Excel导出失败:{}", e.getMessage());
            throw new ServiceException("Excel导出失败");
        }
    }

    /**
     * 获取岩样原始记录报表参数
     * @param ukTestEntrust
     * @return
     */
    private Map<String, Object> getRockRecordParams(UkTestEntrust ukTestEntrust) {
        Map<String, Object> params = new HashMap<>();

        // 获取项目信息
        EntrustProjectVo projectInfo = ukEntrustBatchMapper.getProjectInfo(ukTestEntrust.getProjectId());
        String projectName = "";
        if (projectInfo != null && projectInfo.getProjectName() != null) {
            projectName = projectInfo.getProjectName().replaceAll("\\s+", "");
        }
        params.put("projectName", projectName);

        UkEntrustBatch ukEntrustBatch = ukEntrustBatchMapper.selectUkEntrustBatchByEntrustId(ukTestEntrust.getId());
        params.put("testNumber", ukEntrustBatch != null ? nonNull(ukEntrustBatch.getTestNumber()) : "");
        params.put("testDate", "");
        params.put("tester", "");
        params.put("checker", "");

        return params;
    }

    /**
     * 获取指定页的岩样原始记录数据
     * @param samplingList 原始样品列表
     * @param pageIndex 页索引（从0开始）
     * @param pageSize 页大小
     * @return
     */
    private List<RockRecordTestData> getPagedRockRecordData(List<ZkEntrustSamping> samplingList, int pageIndex, int pageSize) {
        List<RockRecordTestData> result = new ArrayList<>();

        // 计算分页范围
        int startIndex = pageIndex * pageSize;
        int endIndex = Math.min(startIndex + pageSize, samplingList.size());

        // 获取当前页的数据
        for (int i = startIndex; i < endIndex; i++) {
            ZkEntrustSamping sampling = samplingList.get(i);
            RockRecordTestData testData = new RockRecordTestData();

            testData.setSampleCode(nonNull(sampling.getSampingCode()));
            testData.setBatchSampleNumber(nonNull(sampling.getBatchSampleNumber()));
            testData.setBoreholeCode(nonNull(sampling.getZkCode()));
            testData.setSamplingDepth(nonNull(sampling.getSampingDepth()));
            testData.setFieldName(nonNull(sampling.getSampingName()));
            testData.setRockColor(nonNull(sampling.getColor()));

            // 试验状态列按需求保持为空
            testData.setTestCondition("");
            testData.setSampleHeight("");
            testData.setSampleDiameter("");
            testData.setHeightDiameterRatio("");
            testData.setSampleMass("");
            testData.setNonparallelError("");
            testData.setVerticalDeviation("");
            testData.setFailureLoad("");
            testData.setUniaxialStrength("");
            testData.setConvertedStrength("");
            testData.setRemark("");

            result.add(testData);
        }

        // 如果当前页数据不足pageSize，用空行填充到pageSize
        while (result.size() < pageSize) {
            result.add(new RockRecordTestData());
        }

        return result;
    }

    /**
     * 岩样原始记录测试数据模型
     */
    @Data
    public static class RockRecordTestData {
        private String sampleCode;           // 试样编号
        private String batchSampleNumber;    // 批次试样编号
        private String boreholeCode;         // 钻孔编号
        private String samplingDepth;        // 取样深度(m)
        private String fieldName;            // 野外定名
        private String rockColor;            // 岩石颜色
        private String testCondition;        // 试验状态
        private String sampleHeight;         // 高(mm)
        private String sampleDiameter;       // 直径(mm)
        private String heightDiameterRatio;  // 高径比
        private String sampleMass;           // 质量(g)
        private String nonparallelError;     // 不平行度误差(mm)
        private String verticalDeviation;    // 垂直度偏差(°)
        private String failureLoad;          // 破坏荷载P(KN)
        private String uniaxialStrength;     // 单轴抗压强度R(MPa)
        private String convertedStrength;    // 单轴抗压强度换算值
        private String remark;               // 备注
    }
}
