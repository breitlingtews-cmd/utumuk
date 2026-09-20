package com.utum.system.controller;

import com.utum.common.annotation.Log;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.domain.Result;
import com.utum.common.core.page.TableDataInfo;
import com.utum.common.enums.BusinessType;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.system.domain.UkFeedback;
import com.utum.system.domain.bo.ProjectFile;
import com.utum.system.domain.bo.ProjectFileCopy;
import com.utum.system.domain.bo.ProjectFileMove;
import com.utum.system.domain.bo.ProjectFolder;
import com.utum.system.service.IUkFeedbackService;
import com.utum.system.service.IUkProjectFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 项目资料归档Controller
 * 
 * @author huangboran
 * @date 2024-04-28
 */
@RestController
@RequestMapping("/system/projectfile")
@RequiredArgsConstructor
public class UkProjectFileController extends BaseController
{

    private final IUkProjectFileService ukProjectFileService;


//    @Log(title = "项目归档", businessType = BusinessType.OTHER)
    @PostMapping("/loadFolder")
    @PreAuthorize("@ss.hasPermi('system:prjectfile:query')")
    public AjaxResult loadFolder(@RequestBody ProjectFolder folder)
    {
       return   ukProjectFileService.loadFolder(folder);
    }

    @PostMapping("/addFolder")
    @Log(title = "项目文件-创建文件夹", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:prjectfile:add')")
    public AjaxResult addFolder(@RequestBody ProjectFolder folder)
    {
       return ukProjectFileService.addFolder(folder);
    }

    @PostMapping("/deleteFile")
    @Log(title = "项目文件-删除文件", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:prjectfile:remove')")
    public AjaxResult deleteFile(@RequestBody ProjectFile fileorfolder)
    {
        return ukProjectFileService.deleteFile(fileorfolder);
    }

    @PostMapping("/uploadFile")
    @Log(title = "项目文件-上传文件", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:prjectfile:add')")
    public AjaxResult uploadFile(ProjectFile fileorfolder,@RequestParam(value = "file") MultipartFile file)
    {
        return ukProjectFileService.upLoadFile(file,fileorfolder);
    }

    @PostMapping("/downLoadFile")
    @PreAuthorize("@ss.hasPermi('system:prjectfile:download')")
    public void downLoadFile(HttpServletResponse res,@RequestBody ProjectFile fileorfolder)
    {
         ukProjectFileService.downLoadFile(res,fileorfolder);
    }

    @PostMapping("/copyFile")
    @Log(title = "项目文件-复制文件", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:prjectfile:copy')")
    public AjaxResult copyFile(@RequestBody ProjectFileCopy copy)
    {
        return ukProjectFileService.copyFile(copy);
    }

    @PostMapping("/moveFile")
    @Log(title = "项目文件-移动文件", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:prjectfile:move')")
    public AjaxResult moveFile(@RequestBody ProjectFileMove move)
    {
        return ukProjectFileService.moveFile(move);
    }

    @PostMapping("/rename")
    @Log(title = "项目文件-重命名文件", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:prjectfile:rename')")
    public AjaxResult rename(@RequestBody ProjectFile move)
    {
        return ukProjectFileService.rename(move);
    }

}
