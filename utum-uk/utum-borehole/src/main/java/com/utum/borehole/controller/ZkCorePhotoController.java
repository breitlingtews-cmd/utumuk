package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.borehole.domain.ZkCorePhoto;
import com.utum.borehole.domain.vo.Ids;
import com.utum.borehole.service.IZkCorePhotoService;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.utils.poi.ExcelUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;

import com.utum.common.core.page.TableDataInfo;

/**
 * 岩芯照片Controller
 * 
 * @author huangboran
 * @date 2024-06-11
 */
@RestController
@RequestMapping("/borehole/core-photo")
public class ZkCorePhotoController extends BaseController
{
    @Autowired
    private IZkCorePhotoService zkCorePhotoService;

    /**
     * 查询岩芯照片列表
     */
//    @PreAuthorize("@ss.hasPermi('borehole:core-photo:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkCorePhoto zkCorePhoto)
    {
        startPage();
        List<ZkCorePhoto> list = zkCorePhotoService.selectZkCorePhotoList(zkCorePhoto);
        return getDataTable(list);
    }

    /**
     * 导出岩芯照片列表
     */
//    @PreAuthorize("@ss.hasPermi('borehole:core-photo:export')")
    @Log(title = "岩芯照片", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkCorePhoto zkCorePhoto)
    {
        List<ZkCorePhoto> list = zkCorePhotoService.selectZkCorePhotoList(zkCorePhoto);
        ExcelUtil<ZkCorePhoto> util = new ExcelUtil<ZkCorePhoto>(ZkCorePhoto.class);
        util.exportExcel(response, list, "岩芯照片数据");
    }

    /**
     * 获取岩芯照片详细信息
     */
//    @PreAuthorize("@ss.hasPermi('borehole:core-photo:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(zkCorePhotoService.selectZkCorePhotoById(id));
    }

    /**
     * 新增岩芯照片
     */
//    @PreAuthorize("@ss.hasPermi('borehole:core-photo:add')")
    @Log(title = "岩芯照片", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ZkCorePhoto zkCorePhoto)
    {
        return toAjax(zkCorePhotoService.insertZkCorePhoto(zkCorePhoto));
    }

    /**
     * 修改岩芯照片
     */
//    @PreAuthorize("@ss.hasPermi('borehole:core-photo:edit')")
    @Log(title = "编辑岩芯照片", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody ZkCorePhoto zkCorePhoto)
    {
        return toAjax(zkCorePhotoService.updateZkCorePhoto(zkCorePhoto));
    }

    /**
     * 删除岩芯照片
     */
//    @PreAuthorize("@ss.hasPermi('borehole:core-photo:remove')")
    @Log(title = "删除岩芯照片", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
	@PostMapping("/delete")
    public AjaxResult remove(@RequestBody Ids ids)
    {
        return toAjax(zkCorePhotoService.deleteZkCorePhotoByIds(ids));
    }
}
