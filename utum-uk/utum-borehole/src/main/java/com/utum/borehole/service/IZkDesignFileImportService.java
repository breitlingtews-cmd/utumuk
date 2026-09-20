package com.utum.borehole.service;

import com.utum.common.core.domain.AjaxResult;
import com.utum.borehole.domain.dto.ZkDesignImportVerifyDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/4/28
 */
public interface IZkDesignFileImportService {
    ZkDesignImportVerifyDTO isValid(MultipartFile file, Class<?> dtoClass) throws IOException;

    Map<String, Object> dataConversion(List<String[]> result, Field[] fields, String[] title);

    AjaxResult processDataAndHandleErrors(List<?> dataList, List<String> errorList, Long belongProjectId, String epsg);
}
