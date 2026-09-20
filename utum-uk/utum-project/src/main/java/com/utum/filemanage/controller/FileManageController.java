package com.utum.filemanage.controller;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.utils.StringUtils;
import com.utum.common.utils.file.FileUploadUtils;
import com.utum.common.utils.file.FileUtils;
import com.utum.filemanage.domain.SoilTestFileDiffRequest;
import com.utum.filemanage.service.FileManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author gjh
 * @Date 2024/5/7
 */
@RestController
public class FileManageController {

    @Autowired
    FileManageService fileManageService;

    /**
     * @Description 根据提供的路径加载文件夹内容。
     * @param path 文件夹的路径。
     * @return 返回包含文件夹内容的AjaxResult。
     * @Author gjh
     * @Date 2024/5/7
     */
    @PreAuthorize("@ss.hasPermi('filemanage:loadFolder')")
    @PostMapping("/loadFolder")
    public AjaxResult loadFolder(@RequestParam("path") String path) {
        return fileManageService.loadFolder(path);
    }



    /**
     * @Description 将文件上传到指定路径。
     * @param path 文件将上传的路径。
     * @param file 要上传的文件。
     * @return 返回表示成功或失败的AjaxResult。
     * @Author gjh
     * @Date 2024/5/9
     */
    @PreAuthorize("@ss.hasPermi('filemanage:uploadfile')")
    @ProjectDataWriteAuthScope
    @PostMapping("/uploadFileByPath")
    public AjaxResult uploadFile(@RequestParam("path") String path, @RequestParam("file") MultipartFile file) {
        return fileManageService.uploadFile(path, file);
    }

    /**
     * @Description 桌面端同步土工试验数据文件到项目资料归档。
     * @param projectId 项目ID。
     * @param relativePath 本地同步目录内的相对路径。
     * @param fileName 文件名。
     * @param file 待同步文件。
     * @return 返回同步结果。
     */
    @PreAuthorize("@ss.hasPermi('filemanage:uploadfile')")
    @ProjectDataWriteAuthScope
    @PostMapping("/syncSoilTestDataFile")
    public AjaxResult syncSoilTestDataFile(@RequestParam("projectId") String projectId,
                                           @RequestParam(value = "relativePath", required = false) String relativePath,
                                           @RequestParam(value = "fileName", required = false) String fileName,
                                           @RequestParam("file") MultipartFile file) {
        return fileManageService.syncSoilTestDataFile(projectId, relativePath, fileName, file);
    }

    /**
     * @Description 比对桌面端本地清单与项目资料归档中的土工试验数据文件。
     * @param request 本地文件清单。
     * @return 返回远端缺失或内容不同的文件列表。
     */
    @PreAuthorize("@ss.hasPermi('filemanage:uploadfile')")
    @ProjectDataWriteAuthScope
    @PostMapping("/diffSoilTestDataFiles")
    public AjaxResult diffSoilTestDataFiles(@RequestBody SoilTestFileDiffRequest request) {
        return fileManageService.diffSoilTestDataFiles(request);
    }

    /**
     * @Description 在指定路径下添加新文件夹。
     * @param path 将创建新文件夹的路径。
     * @param folderName 新文件夹的名称。
     * @return 返回表示成功或失败的AjaxResult。
     * @Author gjh
     * @Date 2024/5/9
     */
    @PreAuthorize("@ss.hasPermi('filemanage:addfolder')")
    @ProjectDataWriteAuthScope
    @PostMapping("/addFolder")
    public AjaxResult addFolder(@RequestParam("path") String path, @RequestParam("folderName") String folderName) {
        return fileManageService.addFolder(path, folderName);
    }

    /**
     * @Description 从指定路径删除选定的文件。
     * @param data 包含路径和要删除的文件选择信息。
     * @return 返回表示成功或失败的AjaxResult。
     * @Author gjh
     * @Date 2024/5/9
     */
    @PreAuthorize("@ss.hasPermi('filemanage:deletefile')")
    @ProjectDataWriteAuthScope
    @PostMapping("/deleteFileByTableselection")
    public AjaxResult deleteFileByTableselection(@RequestBody Map<String, Object> data) {

        // 从data中提取path和selection
        String path = (String) data.get("path");
        List<Map<String, Object>> selection = (List<Map<String, Object>>) data.get("selection");
        // 调用服务层的方法处理删除操作
        return fileManageService.deleteFiles(path, selection);
    }

    /**
     * @Description 在文件系统内复制文件。
     * @param data 包含文件复制操作细节。
     * @return 返回表示成功或失败的AjaxResult。
     * @Author gjh
     * @Date 2024/5/9
     */
    @PreAuthorize("@ss.hasPermi('filemanage:copyfile')")
    @ProjectDataWriteAuthScope
    @PostMapping("/copyFile")
    public AjaxResult copyFile(@RequestBody String data) {
        return fileManageService.copyFile(data);
    }


    /**
     * @Description 在文件系统内移动文件。
     * @param data 包含文件移动操作的细节。
     * @return 返回表示成功或失败的AjaxResult。
     * @Author gjh
     * @Date 2024/5/9
     */
    @PreAuthorize("@ss.hasPermi('filemanage:movefile')")
    @ProjectDataWriteAuthScope
    @PostMapping("/moveFile")
    public AjaxResult moveFile(@RequestBody String data) {
        return fileManageService.moveFile(data);
    }


    /**
     * @Description 在文件系统中重命名文件。
     * @param data 包含文件新名称和路径的信息。
     * @return 返回表示成功或失败的AjaxResult。
     * @Author gjh
     * @Date 2024/5/9
     */
    @PreAuthorize("@ss.hasPermi('filemanage:filerename')")
    @ProjectDataWriteAuthScope
    @PostMapping("/fileRename")
    public AjaxResult fileRename(@RequestBody String data) {
        return fileManageService.renameFile(data);
    }


    @PreAuthorize("@ss.hasPermi('filemanage:downloadfile')")
    @PostMapping("/downloadFileByPath")
    public ResponseEntity<Object> downloadFileByPath(HttpServletResponse response,
                                                     @RequestParam("fileName") String fileName,
                                                     @RequestParam("filePath") String filePath) {
        try {
            fileManageService.downloadFile(response, fileName, filePath);
            return ResponseEntity.ok().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Error downloading file: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }







}
