package com.utum.system.service;

import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.Result;
import com.utum.system.domain.bo.ProjectFile;
import com.utum.system.domain.bo.ProjectFileCopy;
import com.utum.system.domain.bo.ProjectFileMove;
import com.utum.system.domain.bo.ProjectFolder;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * @创建时间 : 2024/4/29-15:29
 * @作者 : huangboran
 * @类描述 : 项目资料归档
 **/
public interface IUkProjectFileService {

    /**
     *
     * <p>描述: 加载文件夹</p>
     * @author huangboran
     * @date 2024-04-29 15:30:59
     * @param path 文件夹路径
     * @return com.utum.common.core.domain.Result 结果
     **/
    AjaxResult loadFolder(ProjectFolder path);

    /**
     *
     * <p>描述: 添加文件夹</p>
     * @author huangboran
     * @date 2024-04-29 15:31:42
     * @param folder 文件夹名称
     * @return com.utum.common.core.domain.Result 结果
     **/
    AjaxResult addFolder(ProjectFolder folder);



    /**
     *
     * <p>描述: 上传文件</p>
     * @author huangboran
     * @date 2024-04-29 15:45:58
     * @param file 文件
     * @param projectFile 文件参数
     * @return com.utum.common.core.domain.Result 结果
     **/
    AjaxResult upLoadFile(MultipartFile file, ProjectFile projectFile);

    /**
     *
     * <p>描述: 删除文件（文件夹）</p>
     * @author huangboran
     * @date 2024-04-29 15:45:58
     * @param projectFile 文件参数
     * @return com.utum.common.core.domain.Result 结果
     **/
    AjaxResult deleteFile( ProjectFile projectFile);


    /**
     *
     * <p>描述: 下载文件</p>
     * @author huangboran
     * @date 2024-04-29 15:49:05
     * @param res 文件结果
     * @param projectFile 下载文件参数
     * @return void
     **/
    void downLoadFile(HttpServletResponse res, ProjectFile projectFile);

    /**
     *
     * <p>描述: 移动文件</p>
     * @author huangboran
     * @date 2024-04-29 15:49:05
     * @param projectFileMove 移动参数
     * @return Result 结果
     **/
    AjaxResult moveFile(ProjectFileMove projectFileMove);

    /**
     *
     * <p>描述: 复制文件</p>
     * @author huangboran
     * @date 2024-04-29 15:49:05
     * @param projectCopy 复制参数
     * @return Result 结果
     **/
    AjaxResult copyFile(ProjectFileCopy projectCopy);

    /**
     *
     * <p>描述: 文件或文件夹重命名</p>
     * @author huangboran
     * @date 2024-04-29 19:54:30
     * @param move 重命名参数
     * @return com.utum.common.core.domain.Result 结果
     **/
    AjaxResult rename(ProjectFile move);
}
