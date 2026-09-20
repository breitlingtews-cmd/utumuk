package com.utum.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.system.domain.UkAuthorityFile;
import com.utum.system.service.IUkAuthorityFileService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 规范文件Controller
 * 
 * @author huangboran
 * @date 2024-04-28
 */
@RestController
@RequestMapping("/system/authorityfile")
public class UkAuthorityFileController extends BaseController
{
    @Autowired
    private IUkAuthorityFileService ukAuthorityFileService;

    /**
     * 查询规范文件列表
     */
    @PreAuthorize("@ss.hasPermi('system:authorityfile:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkAuthorityFile ukAuthorityFile)
    {
        startPage();
        List<UkAuthorityFile> list = ukAuthorityFileService.selectUkAuthorityFileList(ukAuthorityFile);
        return getDataTable(list);
    }

    /**
     * 导出规范文件列表
     */
    @PreAuthorize("@ss.hasPermi('system:authorityfile:export')")
    @Log(title = "规范文件", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkAuthorityFile ukAuthorityFile)
    {
        List<UkAuthorityFile> list = ukAuthorityFileService.selectUkAuthorityFileList(ukAuthorityFile);
        ExcelUtil<UkAuthorityFile> util = new ExcelUtil<UkAuthorityFile>(UkAuthorityFile.class);
        util.exportExcel(response, list, "规范文件数据");
    }

    /**
     * 获取规范文件详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:authorityfile:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukAuthorityFileService.selectUkAuthorityFileById(id));
    }

    /**
     * 新增规范文件
     */
    @PreAuthorize("@ss.hasPermi('system:authorityfile:add')")
    @Log(title = "规范文件", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(UkAuthorityFile ukAuthorityFile,@RequestParam("file") MultipartFile file)
    {
        return toAjax(ukAuthorityFileService.insertUkAuthorityFile(ukAuthorityFile,file));
    }

    /**
     * 修改规范文件
     */
    @PreAuthorize("@ss.hasPermi('system:authorityfile:edit')")
    @Log(title = "规范文件", businessType = BusinessType.UPDATE)
    @PostMapping("/modify")
    public AjaxResult edit(UkAuthorityFile ukAuthorityFile,@RequestParam("file") MultipartFile file)
    {
        return toAjax(ukAuthorityFileService.updateUkAuthorityFile(ukAuthorityFile,file));
    }

    /**
     * 删除规范文件
     */
    @PreAuthorize("@ss.hasPermi('system:authorityfile:remove')")
    @Log(title = "规范文件", businessType = BusinessType.DELETE)
	@PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(ukAuthorityFileService.deleteUkAuthorityFileByIds(ids));
    }
}
