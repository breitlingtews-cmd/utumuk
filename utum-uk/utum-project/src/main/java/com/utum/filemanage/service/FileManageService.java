package com.utum.filemanage.service;

import com.utum.common.core.domain.AjaxResult;
import com.utum.filemanage.domain.SoilTestFileDiffRequest;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/7
 */
public interface FileManageService {
    AjaxResult loadFolder(String path);

    AjaxResult uploadFile(String path, MultipartFile file);

    AjaxResult syncSoilTestDataFile(String projectId, String relativePath, String fileName, MultipartFile file);

    AjaxResult diffSoilTestDataFiles(SoilTestFileDiffRequest request);

    AjaxResult addFolder(String path,String folderName);

    AjaxResult deleteFiles(String path, List<Map<String, Object>> selectionJson);

    AjaxResult copyFile(String data);

    AjaxResult moveFile(String data);

    AjaxResult renameFile(String data);

    void downloadFile(HttpServletResponse res, String fileName, String filePath) throws IOException;
}
