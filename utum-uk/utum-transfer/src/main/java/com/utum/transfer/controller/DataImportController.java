package com.utum.transfer.controller;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.core.domain.AjaxResult;
import com.utum.transfer.domain.bo.DataImportBo;
import com.utum.transfer.domain.dto.DataImportEntitysDTO;
import com.utum.transfer.factory.DataImportFactory;
import com.utum.transfer.service.IDataImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
@RestController
@RequestMapping("/transfer")
public class DataImportController {

    @Autowired
    private DataImportFactory dataImportFactory;

    /**
     * @Description 导入数据的端点，负责处理文件导入请求
     * @param dataImportBo 业务对象，包含导入数据所需的信息
     * @param file 上传的文件，由前端提供
     * @return 返回操作的结果，成功或错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('transfer:import:import')")
    @ProjectDataWriteAuthScope
    @PostMapping("/import")
    public AjaxResult importData(DataImportBo dataImportBo, @RequestParam("file") MultipartFile file) {
        try {
            // 获取数据导入服务策略，基于导入类型
            IDataImportService dataImportService = dataImportFactory.getStrategy(dataImportBo.getType());
            if (dataImportService == null) {
                // 如果没有找到对应的数据导入服务，则返回错误信息
                return AjaxResult.error("未找到对应的数据导入服务");
            }
            // 验证文件是否符合导入要求
            if (!dataImportService.validate(file)) {
                return AjaxResult.error("文件验证失败，请检查文件类型或大小");
            }
            // 解析文件，并获取数据传输对象列表
            List<DataImportEntitysDTO> dtos = dataImportService.parseFile(file, dataImportBo.getProjectId(), dataImportBo.getEpsg(),dataImportFactory.getEncoding(dataImportBo.getType()));
            // 将解析得到的数据导入到系统中，并返回成功结果
            return AjaxResult.success(dataImportService.importData(dtos));
        } catch (Exception e) {
            e.printStackTrace();
            // 捕捉并返回处理过程中的异常信息
            return AjaxResult.error("文件导入过程中发生错误：" + e.getMessage());
        }
    }

}
