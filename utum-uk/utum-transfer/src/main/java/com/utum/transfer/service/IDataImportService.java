package com.utum.transfer.service;

import com.utum.common.core.domain.AjaxResult;
import com.utum.transfer.domain.dto.DataImportEntitysDTO;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.Charset;
import java.util.List;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
public interface IDataImportService {
    boolean validate(MultipartFile file);
    List<DataImportEntitysDTO> parseFile(MultipartFile file, String projectId, Integer epsg, Charset charset) throws Exception;
    String importData(List<DataImportEntitysDTO> dataImportEntitysDTO);

}
