package com.utum.soiltest.service.impl;

import java.util.List;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.soiltest.mapper.UkProjectSoilTestGeoOriginalMapper;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import com.utum.soiltest.domain.vo.SoilTestGeoOriginalExcelData;
import com.utum.soiltest.listener.SoilTestGeoOriginalListener;
import com.utum.soiltest.service.IUkProjectSoilTestGeoOriginalService;

/**
 * 土工试验数据表-原始记录Service业务层处理
 * 
 * @author viewer
 * @date 2025-12-15
 */
@Service
public class UkProjectSoilTestGeoOriginalServiceImpl implements IUkProjectSoilTestGeoOriginalService 
{
    @Autowired
    private UkProjectSoilTestGeoOriginalMapper ukProjectSoilTestGeoOriginalMapper;

    @Autowired
    private ExcelPdfConvertService excelPdfConvertService;

    /**
     * 查询土工试验数据表-原始记录
     * 
     * @param id 土工试验数据表-原始记录主键
     * @return 土工试验数据表-原始记录
     */
    @Override
    public UkProjectSoilTestGeoOriginal selectUkProjectSoilTestGeoOriginalById(String id)
    {
        return ukProjectSoilTestGeoOriginalMapper.selectUkProjectSoilTestGeoOriginalById(id);
    }

    /**
     * 查询土工试验数据表-原始记录列表
     * 
     * @param ukProjectSoilTestGeoOriginal 土工试验数据表-原始记录
     * @return 土工试验数据表-原始记录
     */
    @Override
    public List<UkProjectSoilTestGeoOriginal> selectUkProjectSoilTestGeoOriginalList(UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal)
    {
        return ukProjectSoilTestGeoOriginalMapper.selectUkProjectSoilTestGeoOriginalList(ukProjectSoilTestGeoOriginal);
    }

    /**
     * 新增土工试验数据表-原始记录
     * 
     * @param ukProjectSoilTestGeoOriginal 土工试验数据表-原始记录
     * @return 结果
     */
    @Override
    public int insertUkProjectSoilTestGeoOriginal(UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal)
    {
        ukProjectSoilTestGeoOriginal.setCreateTime(DateUtils.getnowDate());
        return ukProjectSoilTestGeoOriginalMapper.insertUkProjectSoilTestGeoOriginal(ukProjectSoilTestGeoOriginal);
    }

    /**
     * 修改土工试验数据表-原始记录
     * 
     * @param ukProjectSoilTestGeoOriginal 土工试验数据表-原始记录
     * @return 结果
     */
    @Override
    public int updateUkProjectSoilTestGeoOriginal(UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal)
    {
        ukProjectSoilTestGeoOriginal.setUpdateTime(DateUtils.getnowDate());
        return ukProjectSoilTestGeoOriginalMapper.updateUkProjectSoilTestGeoOriginal(ukProjectSoilTestGeoOriginal);
    }

    /**
     * 批量删除土工试验数据表-原始记录
     * 
     * @param ids 需要删除的土工试验数据表-原始记录主键
     * @return 结果
     */
    @Override
    public int deleteUkProjectSoilTestGeoOriginalByIds(String[] ids)
    {
        return ukProjectSoilTestGeoOriginalMapper.deleteUkProjectSoilTestGeoOriginalByIds(ids);
    }

    /**
     * 删除土工试验数据表-原始记录信息
     * 
     * @param id 土工试验数据表-原始记录主键
     * @return 结果
     */
    @Override
    public int deleteUkProjectSoilTestGeoOriginalById(String id)
    {
        return ukProjectSoilTestGeoOriginalMapper.deleteUkProjectSoilTestGeoOriginalById(id);
    }

    /**
     * 导入土工试验数据
     * 
     * @param file Excel文件
     * @param projectId 项目ID
     * @param entrustId 委托ID
     * @return 导入结果信息
     */
    @Override
    public String importData(org.springframework.web.multipart.MultipartFile file, String projectId, String entrustId) {
        // 自动检测模版类型
        return importData(file, projectId, entrustId, null);
    }

    /**
     * 导入土工试验数据（支持多模版）
     * 
     * @param file Excel文件
     * @param projectId 项目ID
     * @param entrustId 委托ID
     * @param templateType 模版类型：1=模版1(37列)，2=模版2(51列)，null=自动检测
     * @return 导入结果信息
     */
    @Override
    public String importData(org.springframework.web.multipart.MultipartFile file, String projectId, String entrustId, Integer templateType) {
        String originalFilename = file.getOriginalFilename();
        boolean isXls = originalFilename != null && originalFilename.toLowerCase().endsWith(".xls");
        org.springframework.web.multipart.MultipartFile fileToParse = file;
        
        java.io.File tempXlsFile = null;
        java.io.File tempXlsxFile = null;
        
        try {
            if (isXls) {
                // 创建临时目录
                java.io.File tempDir = new java.io.File(com.utum.common.config.UtumConfig.getProfile(), "soiltest/import/.tmp");
                if (!tempDir.exists() && !tempDir.mkdirs()) {
                    throw new java.io.IOException("无法创建临时导入目录: " + tempDir.getAbsolutePath());
                }
                
                // 将上传的 .xls 保存为临时文件
                tempXlsFile = java.io.File.createTempFile("import-", ".xls", tempDir);
                file.transferTo(tempXlsFile);
                
                // 构造导出的 .xlsx 临时文件
                tempXlsxFile = java.io.File.createTempFile("import-", ".xlsx", tempDir);
                
                // 执行转换
                excelPdfConvertService.convertXlsToXlsx(tempXlsFile, tempXlsxFile);
                
                // 替换后续要解析的文件为转换后的 .xlsx 包装对象
                fileToParse = new ConvertedXlsxMultipartFile(tempXlsxFile, originalFilename);
            }
            
            // 如果指定了委托ID，先删除该委托下的已有数据（实现覆盖）
            if (entrustId != null && !entrustId.isEmpty()) {
                ukProjectSoilTestGeoOriginalMapper.deleteByEntrustId(entrustId);
            }
            
            // 获取当前登录用户ID
            String userId = String.valueOf(SecurityUtils.getUserId());
            
            int successCount;
            int failCount;
            int detectedTemplateType;
            
            // 自动检测模版类型（如果未指定）
            if (templateType == null) {
                detectedTemplateType = detectTemplateType(fileToParse);
            } else {
                detectedTemplateType = templateType;
            }
            
            if (detectedTemplateType == 2) {
                // 使用模版2的监听器（51列）
                com.utum.soiltest.listener.SoilTestGeoOriginalListenerV2 listenerV2 = 
                    new com.utum.soiltest.listener.SoilTestGeoOriginalListenerV2(ukProjectSoilTestGeoOriginalMapper, projectId, userId, entrustId);
                
                com.alibaba.excel.EasyExcel.read(fileToParse.getInputStream(), 
                        com.utum.soiltest.domain.vo.SoilTestGeoOriginalExcelDataV2.class, listenerV2)
                        .sheet()
                        .headRowNumber(9)
                        .doRead();
                
                successCount = listenerV2.getSuccessCount();
                failCount = listenerV2.getFailCount();
            } else {
                // 使用模版1的监听器（37列）- 默认
                SoilTestGeoOriginalListener listener = new SoilTestGeoOriginalListener(ukProjectSoilTestGeoOriginalMapper, projectId, userId, entrustId);
                
                com.alibaba.excel.EasyExcel.read(fileToParse.getInputStream(), SoilTestGeoOriginalExcelData.class, listener)
                        .sheet()
                        .headRowNumber(9)
                        .doRead();
                
                successCount = listener.getSuccessCount();
                failCount = listener.getFailCount();
            }
            
            String templateName = detectedTemplateType == 2 ? "模版2(51列)" : "模版1(37列)";
            if (failCount > 0) {
                return String.format("使用%s导入完成，成功导入 %d 条数据，失败 %d 条", templateName, successCount, failCount);
            }
            return String.format("使用%s导入成功，共导入 %d 条数据", templateName, successCount);
        } catch (Exception e) {
            throw new RuntimeException("读取或转换Excel文件失败: " + e.getMessage(), e);
        } finally {
            // 清理临时文件
            if (tempXlsFile != null && tempXlsFile.exists()) {
                tempXlsFile.delete();
            }
            if (tempXlsxFile != null && tempXlsxFile.exists()) {
                tempXlsxFile.delete();
            }
        }
    }
    
    /**
     * 自动检测Excel模版类型
     * 通过读取Excel文件的列数来判断是模版1还是模版2
     * 模版1: 37列，模版2: 51列
     * 
     * @param file Excel文件
     * @return 模版类型：1=模版1，2=模版2
     */
    private int detectTemplateType(org.springframework.web.multipart.MultipartFile file) {
        try (java.io.InputStream inputStream = file.getInputStream()) {
            org.apache.poi.ss.usermodel.Workbook workbook;
            String fileName = file.getOriginalFilename();
            
            if (fileName != null && fileName.endsWith(".xlsx")) {
                workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(inputStream);
            } else {
                workbook = new org.apache.poi.hssf.usermodel.HSSFWorkbook(inputStream);
            }
            
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(0);
            // 读取表头行(第4行，索引3)来判断列数
            org.apache.poi.ss.usermodel.Row headerRow = sheet.getRow(3);
            int columnCount = 0;
            if (headerRow != null) {
                // 遍历单元格，计算有实际文本内容的列数
                for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                    org.apache.poi.ss.usermodel.Cell cell = headerRow.getCell(i);
                    if (cell != null && cell.getCellType() != org.apache.poi.ss.usermodel.CellType.BLANK) {
                        String val = "";
                        try {
                            val = cell.getStringCellValue();
                        } catch (Exception ignored) {}
                        if (val != null && !val.trim().isEmpty()) {
                            columnCount = i + 1;
                        }
                    }
                }
            }
            workbook.close();
            
            // 根据列数判断模版类型：列数>45使用模版2，否则使用模版1
            if (columnCount > 45) {
                return 2;
            }
            return 1;
        } catch (Exception e) {
            // 如果检测失败，默认使用模版1
            return 1;
        }
    }

    /**
     * 根据项目ID删除土工试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    @Override
    public int deleteByProjectId(String projectId)
    {
        return ukProjectSoilTestGeoOriginalMapper.deleteByProjectId(projectId);
    }

    @Override
    public int deleteByEntrustId(String entrustId)
    {
        return ukProjectSoilTestGeoOriginalMapper.deleteByEntrustId(entrustId);
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> selectDistinctEntrustByProjectId(String projectId)
    {
        return ukProjectSoilTestGeoOriginalMapper.selectDistinctEntrustByProjectId(projectId);
    }

    private static class ConvertedXlsxMultipartFile implements org.springframework.web.multipart.MultipartFile {
        private final java.io.File file;
        private final String originalFilename;

        public ConvertedXlsxMultipartFile(java.io.File file, String originalFilename) {
            this.file = file;
            if (originalFilename != null && originalFilename.toLowerCase().endsWith(".xls")) {
                this.originalFilename = originalFilename.substring(0, originalFilename.length() - 4) + ".xlsx";
            } else {
                this.originalFilename = originalFilename != null ? originalFilename + ".xlsx" : "converted.xlsx";
            }
        }

        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        }

        @Override
        public boolean isEmpty() {
            return file == null || file.length() == 0;
        }

        @Override
        public long getSize() {
            return file.length();
        }

        @Override
        public byte[] getBytes() throws java.io.IOException {
            return java.nio.file.Files.readAllBytes(file.toPath());
        }

        @Override
        public java.io.InputStream getInputStream() throws java.io.IOException {
            return new java.io.FileInputStream(file);
        }

        @Override
        public void transferTo(java.io.File dest) throws java.io.IOException, IllegalStateException {
            java.nio.file.Files.copy(file.toPath(), dest.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
