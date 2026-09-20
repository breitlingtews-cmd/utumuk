package com.utum.transfer.service.impl;

import com.healthmarketscience.jackcess.*;
import com.utum.transfer.domain.dto.DataImportEntitysDTO;
import com.utum.transfer.domain.dto.SaveResult;
import com.utum.transfer.service.IDataImportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

import static com.utum.transfer.utils.EntityCheckUtils.allAttributesNull;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/6
 */
@Service
@Slf4j
public abstract class AbstractDataImportService implements IDataImportService {
    @Autowired
    ProjectDataServiceImpl projectDataServiceService;

    private static final long MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB

    /**
     * @Description 验证上传文件的有效性，检查文件是否为空、是否为.mdb格式以及文件大小是否超过100MB。
     * @param file 上传的文件
     * @return boolean 返回文件是否通过验证
     * @Author gjh
     * @Date 2024/4/28
     */
    @Override  // 重写接口的 validate 方法，用于校验上传文件的合法性
    public boolean validate(MultipartFile file) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            log.error("文件为空，校验失败");
            return false;
        }

        // 验证文件扩展名是否为 .mdb
        String fileName = file.getOriginalFilename();
        boolean correctExtension = fileName != null && fileName.toLowerCase().endsWith(".mdb");
        if (!correctExtension) {
            log.error("文件扩展名不正确，应为 .mdb");
        }

        // 检查文件大小是否合理，例如小于100MB
        long size = file.getSize();
        boolean correctSize = size > 0 && size <= MAX_FILE_SIZE;
        if (!correctSize) {
            log.error("文件大小超过限制，应小于100MB");
        }

        return correctExtension && correctSize;
    }

    /**
     * @Description 解析上传的MDB文件，并将数据从各个表中转换成DTOs。
     * @param file 上传的文件
     * @param projectId 项目ID
     * @param epsg 坐标系统代码
     * @return List<DataImportEntitysDTO> 解析后的数据传输对象列表
     * @throws Exception 如果文件解析过程中出现错误
     * @Author gjh
     * @Date 2024/4/28
     */
    @Override // 重写接口的 parseFile 方法，用于解析文件
    public List<DataImportEntitysDTO> parseFile(MultipartFile file, String projectId,Integer epsg, Charset charset) throws Exception {
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty.");
        }
        // 将 MultipartFile 转换为 File 类型
        File tempFile = convertMultipartFileToFile(file);
        List<DataImportEntitysDTO> dtos = new ArrayList<>();

        // 使用Jackcess库打开和读取数据库
        Database db = DatabaseBuilder.open(tempFile);
//        db.setCharset(charset);
        Pattern nonAsciiPattern = Pattern.compile("[^\\p{ASCII}\\p{IsHan}\\p{L}\\p{P}]");

        if(charset!=null){
            db.setCharset(charset);
        }
        for (String tableName : db.getTableNames()) { // 遍历所有表
            if (nonAsciiPattern.matcher(tableName).find()) {
                log.info("Table name contains non-ASCII characters: " + tableName);
//                db.setCharset(charset); // 重新设置字符集
                break;
            }
            Table table = db.getTable(tableName);
            if (table == null) {
                break;
            }
            for (Row row : table) { // 遍历表中的所有行
                Map<String, String> fieldMapping = getFieldMapping();
                for (Map.Entry<String, String> entry : fieldMapping.entrySet()) {
                    String mdbField = entry.getValue();
                    Object value = row.get(mdbField);
                    if (value instanceof String && nonAsciiPattern.matcher((String)value).find()) {
//                        db.setCharset(charset); // 重新设置字符集
                        break;
                    }
                }
            }

        }
        try {
            for (String tableName : db.getTableNames()) { // 遍历所有表
                Table table = db.getTable(tableName);
                System.out.println(tableName);
                if (table != null) {
                    // 遍历表中的每一行数据
                    for (Row row : table) {
                        DataImportEntitysDTO dto = new DataImportEntitysDTO();
                        // 将每行数据映射到 DTO
                        mapRowToDTO(dto, row);
                        if (dto.getZkDesign().getBoreStatus()!=null){
                            System.out.println(dto.getZkDesign());
                        }
                        dtos.add(dto);
                    }
                }
            }
        }catch (Exception e){
            e.printStackTrace();

        } finally {
            // 关闭数据库并删除临时文件
            db.close();
            if (!tempFile.delete()) {
                log.error("Failed to delete temporary file.");
            }
        }

        // 特殊处理并收集键值对
        Map<String, String> boreholeCodeZkIdMap = new HashMap<>();

        // 特殊处理并收集键值对
        Map<String, String> pbimZKidAndUkzkid = new HashMap<>();
        for (DataImportEntitysDTO dto : dtos) {
            if (dto.getZkDesign().getId() != null){
                String pbimId = dto.getZkDesign().getId();
                if (dto.getZkDesign().getBoreholeCode() != null&&dto.getZkDesign().getCoordinateE()!=null) {
                    String zkId = performCustomCalculations(dto, projectId, epsg);
                    if (zkId != null) {
                        boreholeCodeZkIdMap.put(dto.getZkDesign().getBoreholeCode(), zkId);
                        pbimZKidAndUkzkid.put(pbimId, zkId);
                    }
                }
            }else {
                if (dto.getZkDesign().getBoreholeCode() != null&&dto.getZkDesign().getCoordinateE()!=null) {
                    String zkId = performCustomCalculations(dto, projectId, epsg);
                    if (zkId != null) {
                        boreholeCodeZkIdMap.put(dto.getZkDesign().getBoreholeCode(), zkId);
                    }
                }
            }

        }


        List<DataImportEntitysDTO> processedDtos =postProcessing(dtos, boreholeCodeZkIdMap, projectId, epsg,pbimZKidAndUkzkid);


        dtos.forEach(dto -> {
            if(dto.getZkStratumDescription().getStratumTopDepth()==null&&dto.getZkStratumDescription().getBoreholeId()!=null){
                System.out.println("-----------"+dto.getZkStratumDescription());
            }
        });
//        System.out.println(processedDtos);
        return processedDtos; // 返回解析得到的 DTO 列表
    }




    /**
     * @Description 将解析后的数据导入到数据库，统计导入成功和失败的记录数量。
     * @param dtos 要导入的数据传输对象列表
     * @return String 描述导入结果的消息
     * @Author gjh
     * @Date 2024/4/28
     */
    @Override // 重写接口的 importData 方法，用于导入数据
    public String importData(List<DataImportEntitysDTO> dtos) {
        SaveResult cumulativeResult = new SaveResult();
//        for (DataImportEntitysDTO dataImportEntitysDTO : dtos) {
//            if (!allAttributesNull(dataImportEntitysDTO.getZkStratumDescription())){
//                System.out.println(dataImportEntitysDTO);
//            }
//        }
        for (DataImportEntitysDTO dataImportEntitysDTO : dtos) {

            if (!allAttributesNull(dataImportEntitysDTO.getZkStratumDescription())){
                System.out.println(dataImportEntitysDTO.getZkStratumDescription().toString());
                System.out.println("测试理正导入BIM 地层数据");
            }
            SaveResult saveResult = projectDataServiceService.saveAll(dataImportEntitysDTO);
            cumulativeResult.accumulate(saveResult);

        }

        return cumulativeResult.toString();
    }

    /**
     * @Description 将上传的MultipartFile转换为File类型，用于后续的数据库操作。
     * @param file 上传的多媒体文件
     * @return File 转换后的临时文件
     * @throws Exception 如果文件转换失败
     * @Author gjh
     * @Date 2024/4/28
     */
    private File convertMultipartFileToFile(MultipartFile file) throws Exception {
        File convFile = File.createTempFile("upload_", ".mdb", new File(System.getProperty("java.io.tmpdir")));
        file.transferTo(convFile);
        return convFile;
    }




    /**
     * @Description 将从数据库中读取的行数据映射到 DTO 对象的相应属性。
     * @param dto 数据传输对象
     * @param row 数据库行数据
     * @Author gjh
     * @Date 2024/4/28
     */
    protected void mapRowToDTO(DataImportEntitysDTO dto, Row row) {
        Map<String, String> fieldMapping = getFieldMapping();

        for (Map.Entry<String, String> entry : fieldMapping.entrySet()) {
            String entityField = entry.getKey();  // 如 "ZkDesign.boreId"
            String mdbField = entry.getValue();   // 如 "ZKBH"
            if (mdbField=="ZKX"){
                if (row.get(mdbField)!=null){
                    System.out.println(row.get(mdbField));
                }
            }
            boolean b = row.containsKey(mdbField);

            Object value = row.get(mdbField);

            String[] parts = entityField.split("\\.");
            String entityName = parts[0];         // 如 "ZkDesign"
            String propertyName = parts[1];       // 如 "boreId"

            try {
                // 使用反射设置 DTO 对象的属性
                Object entity = getEntity(dto, entityName);
                if (value != null){
                    if ( LocalDateTime.class.equals(PropertyUtils.getPropertyType(entity, propertyName))) {
                        LocalDateTime localDateTime = parseToLocalDateTime((String) value, "yyyy-MM-dd HH:mm:ss");
                        BeanUtils.setProperty(entity, propertyName, localDateTime);
                    } else{
                        // 否则，直接设置属性值
                        BeanUtils.setProperty(entity, propertyName, value);
                        System.out.println(entity.toString());

                    }
//                    if (entityName.equals("ZkStratumDescription")&&propertyName.equals("stratumName")){
//                        // 打印成功消息
//                        System.out.println("属性设置成功: " + entityName + "." + propertyName + " = " + value);
//                        System.out.println("属性设置成功: " + dto.getZkDesign().getCoordinateE());
//                    }
                }
            } catch (IllegalAccessException | InvocationTargetException e) {
                // 记录更详细的错误信息
                System.err.println("访问属性出错: " + entityName + "." + propertyName);
                e.printStackTrace();
                // 可以选择记录日志或抛出自定义异常
            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * @Description 从DTO中获取指定实体名称对应的实体对象，使用反射。
     * @param dto 数据传输对象
     * @param entityName 要获取的实体的名称
     * @return Object 反射得到的实体对象，如果字段不存在返回null
     * @throws IllegalAccessException 如果实体访问失败
     * @Author gjh
     * @Date 2024/4/28
     */
    private Object getEntity(DataImportEntitysDTO dto, String entityName) throws IllegalAccessException {
        Field field = null;
        try {

            String fieldName = Character.toLowerCase(entityName.charAt(0)) + entityName.substring(1);
            field = dto.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(dto);
        } catch (NoSuchFieldException e) {
            System.err.println("No such field: " );
            return null;
        }
    }


    private LocalDateTime parseToLocalDateTime(String value, String format) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            return LocalDateTime.parse(value, formatter);
        } catch (DateTimeParseException e) {
            System.err.println("Failed to parse LocalDateTime: " + value);
            return null;
        }
    }

    /**
     * @Description 返回一个映射表，其中包含从数据库字段到 DTO 属性的映射关系。此映射表用于帮助将数据库表的列值转换成对应的 DTO 属性值。
     * @return Map<String, String> 映射表，键为 DTO 的属性路径（包含实体类名和属性名），值为数据库中对应的列名。
     * @Author gjh
     * @Date 2024/4/28
     */
    protected abstract Map<String, String> getFieldMapping();

    /**
     * @Description 处理特定的业务逻辑，为 DTO 对象执行自定义计算和属性设置。
     * @param dto 数据传输对象
     * @param projectId 项目ID
     * @param epsg EPSG坐标系统代码
     * @Author gjh
     * @Date 2024/4/28
     */
    protected abstract String performCustomCalculations(DataImportEntitysDTO dto, String projectId,Integer epsg);

    protected List<DataImportEntitysDTO> postProcessing(List<DataImportEntitysDTO> dtos, Map<String, String> boreholeCodeZkIdMap, String projectId, Integer epsg, Map<String, String> pbimZKidAndUkzkid) {
        Iterator<DataImportEntitysDTO> iterator = dtos.iterator();
        while (iterator.hasNext()) {
            DataImportEntitysDTO dto = iterator.next();
            String boreholeCode = dto.getZkDesign().getBoreholeCode();

            if (boreholeCode != null && boreholeCodeZkIdMap.containsKey(boreholeCode)) {
                String zkId = boreholeCodeZkIdMap.get(boreholeCode);
                // 根据 zkId 和 boreholeCode 进行后置操作
                performPostProcessing(dto, zkId, projectId, epsg);
            } else if (dto.getUkStandardStratum().getLayerCode() != null) {
                performPostProcessing(dto, null, projectId, epsg);
            } else if (pbimZKidAndUkzkid.containsKey(dto.getZkStratumDescription().getBoreholeId())) {
                String zkId = pbimZKidAndUkzkid.get(dto.getZkStratumDescription().getBoreholeId());
                // 根据 zkId 和 boreholeCode 进行后置操作
                if (zkId != null) {
                    performPostProcessing(dto, zkId, projectId, epsg);
                }else {
                    iterator.remove();
                }
            } else {
                // 如果不满足任何条件，则从列表中移除 dto
                iterator.remove();
            }
        }

        return dtos;
    }


    // 实现后置操作方法
    protected abstract void performPostProcessing(DataImportEntitysDTO dto, String zkId,String projectId,Integer epsg);



}
