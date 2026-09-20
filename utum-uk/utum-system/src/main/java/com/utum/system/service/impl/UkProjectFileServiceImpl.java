package com.utum.system.service.impl;

import com.utum.common.config.UtumConfig;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.Result;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.file.FileUtils;
import com.utum.system.domain.bo.ProjectFile;
import com.utum.system.domain.bo.ProjectFileCopy;
import com.utum.system.domain.bo.ProjectFileMove;
import com.utum.system.domain.bo.ProjectFolder;
import com.utum.system.service.IUkProjectFileService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author : huangboran
 * @date : 2024/4/29-15:56
 * @description : 项目文件管理实现
 **/
@Service
public class UkProjectFileServiceImpl implements IUkProjectFileService {


    private final String projectPath= UtumConfig.getProjectFilePath();

    /**
     * <p>描述: 加载文件夹</p>
     * @param path
     * @return AjaxResult
     * @author huangboran
     * @date 2024-04-29 15:30:59
     **/
    @Override
    public AjaxResult loadFolder(ProjectFolder path) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String,Object>> directoryList = new ArrayList<>();
        List<Map<String,Object>>   fileList = new ArrayList<>();
        File file = new File(projectPath + File.separator + path.getPath());
        if (file.exists()) {
            File[] files = file.listFiles();

            for (File chirenFile : files) {

                if (chirenFile.isDirectory()) {
                    Map<String,Object> tempMap = new HashMap<>();
                    tempMap.put("name",chirenFile.getName());
//                    文件大小
                    tempMap.put("length",null);
//                    文件最后修改时间
                    long milliSecond = chirenFile.lastModified();
                    Date date = new Date();
                    date.setTime(milliSecond);
                    tempMap.put("lastTime",new SimpleDateFormat("yyyy-MM-dd hh:mm").format(date));
                    tempMap.put("isDirectory",1);
                    directoryList.add(tempMap);

                } else {
                    Map<String,Object> tempMap = new HashMap<>();
                    tempMap.put("name",chirenFile.getName());
                    double i =  chirenFile.length()/(1024.0*1024.0);
                    i = (double) Math.round(i * 100) / 100;
                    tempMap.put("length",i);
                    long milliSecond = chirenFile.lastModified();
                    Date date = new Date();
                    date.setTime(milliSecond);
                    tempMap.put("lastTime",new SimpleDateFormat("yyyy-MM-dd hh:mm").format(date));
                    tempMap.put("isDirectory",0);
                    fileList.add(tempMap);
                }
            }
        }
        sortDirectoryList(directoryList);

//        return Result.ok().data("fileList",fileList).data("directoryList",directoryList);
        return AjaxResult.success().put("fileList",fileList).put("directoryList",directoryList);

    }

    /**
     * <p>描述: 添加文件夹</p>
     * @param folder 文件夹参数
     * @return AjaxResult
     * @author huangboran
     * @date 2024-04-29 15:31:42
     **/
    @Override
    public AjaxResult addFolder(ProjectFolder folder) {
       try {
           String path = folder.getPath();
           String folderName = folder.getFolderName();
           String   directoryPath = projectPath + File.separator + path + File.separator + folderName;
           return AjaxResult.success(FileUtils.createDirectory(directoryPath)?"添加成功":"添加失败");
//           return Result.ok().data("mkdir", FileUtils.createDirectory(directoryPath));
       } catch (Exception e) {
           throw new ServiceException("创建文件夹失败");
       }

    }

    /**
     * <p>描述: 上传文件</p>
     * @param file 文件
     * @param projectFile 项目文件参数
     * @return com.utum.common.core.domain.Result
     * @author huangboran
     * @date 2024-04-29 15:45:58
     **/
    @Override
    public AjaxResult upLoadFile(MultipartFile file, ProjectFile projectFile) {
        try {
            String uploadFilePathFolder = projectFile.getFilePath();
            if(projectFile.getFileName()==null){
                projectFile.setFileName(file.getOriginalFilename());
            }
            String uploadFilePath = projectPath + File.separator + uploadFilePathFolder+File.separator+ projectFile.getFileName();
            file.transferTo(new File(uploadFilePath));
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("上传文件失败");
        }

        return AjaxResult.success("上传文件成功");
    }

    /**
     * <p>描述: 删除文件（文件夹）</p>
     * @param projectFile
     * @return com.utum.common.core.domain.Result
     * @author huangboran
     * @date 2024-04-29 15:45:58
     **/
    @Override
    public AjaxResult deleteFile(ProjectFile projectFile) {
        try {
            String filePath = projectPath + File.separator+ projectFile.getFilePath();
            FileUtils.deleteFilesInDirectory(new File(filePath));
        } catch (Exception e) {
            throw new ServiceException("删除文件或文件夹失败");
        }
        return AjaxResult.success("删除成功");
    }

    /**
     * <p>描述: 下载文件</p>
     * @param res
     * @param projectFile
     * @return void
     * @author huangboran
     * @date 2024-04-29 15:49:05
     **/
    @Override
    public void downLoadFile(HttpServletResponse res, ProjectFile projectFile) {

        try {
            String filePath = projectPath + File.separator + projectFile.getFilePath();
            res.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(res, filePath.split("/")[filePath.split("/").length - 1]);
            FileUtils.writeBytes(filePath, res.getOutputStream());
        } catch (IOException e) {
            throw new ServiceException("文件下载失败");
        }
    }

    /**
     * <p>描述: 移动文件</p>
     * @param projectFileMove
     * @return Result
     * @author huangboran
     * @date 2024-04-29 15:49:05
     **/
    @Override
    public AjaxResult moveFile(ProjectFileMove projectFileMove) {
        try {
            String originalFile = projectPath + File.separator+ projectFileMove.getFromFileFullPath();
            String targetFile = projectPath + File.separator+ projectFileMove.getToFileFullPath();
            // 复制文件
            FileUtils.moveFile(originalFile,targetFile);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("移动文件失败");
        }
        return AjaxResult.success("移动文件成功");
    }

    /**
     * <p>描述: 复制文件</p>
     * @param projectCopy
     * @return Result
     * @author huangboran
     * @date 2024-04-29 15:49:05
     **/
    @Override
    public AjaxResult copyFile(ProjectFileCopy projectCopy) {

        try {
            String originalFile = projectPath + File.separator+ projectCopy.getFromFileFullPath();
            String targetFile = projectPath + File.separator+ projectCopy.getToFileFullPath();
            // 复制文件
            FileUtils.copyFile(originalFile,targetFile);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("复制文件失败");
        }
        return AjaxResult.success("复制文件成功");
    }

    /**
     * <p>描述: 文件或文件夹重命名</p>
     * @param move
     * @return com.utum.common.core.domain.Result
     * @author huangboran
     * @date 2024-04-29 19:54:30
     **/
    @Override
    public AjaxResult rename(ProjectFile move) {
        try {
            String originalFilePath = projectPath + File.separator+ move.getFilePath();
            String name = move.getFileName();
            // 复制文件
            FileUtils.rename(originalFilePath,name);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException("重命名失败");
        }
        return AjaxResult.success("重命名成功");
    }

    /**
     *
     * <p>描述: 只对文件夹进行排序 文件不需要排序</p>
     * @author huangboran
     * @date 2024-04-29 19:02:26
     * @param directoryList
     * @return void
     **/
    void sortDirectoryList(List<Map<String,Object>> directoryList){
        directoryList.sort((o1, o2) -> {

            int isDirectory1 = (int) o1.get("isDirectory");
            int isDirectory2 = (int) o1.get("isDirectory");
            if(isDirectory1 != isDirectory2){
                return isDirectory1 - isDirectory2;
            }else if(isDirectory1 == 1){
                String name1 = (String) o1.get("name");
                String name2 = (String) o2.get("name");

                int name1PointIndex = name1.indexOf(".");
                int name2PointIndex = name2.indexOf(".");
                if(name1PointIndex != name2PointIndex){
                    return  name1PointIndex - name2PointIndex ;
                }else {
                    return 0;
                }
            }else {
                return 0;
            }



        });
    }
}
