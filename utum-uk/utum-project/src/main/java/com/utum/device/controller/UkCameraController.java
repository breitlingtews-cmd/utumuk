package com.utum.device.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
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
import com.utum.device.domain.UkCamera;
import com.utum.device.service.IUkCameraService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 项目视频设备Controller
 * 
 * @author huangboran
 * @date 2024-04-26
 */
@RestController
@RequestMapping("/device/camera")
public class UkCameraController extends BaseController
{
    @Autowired
    private IUkCameraService ukCameraService;

    /**
     * 查询项目视频设备列表
     */
//    //@PreAuthorize("@ss.hasPermi('device:camera:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkCamera ukCamera)
    {
        startPage();
        List<UkCamera> list = ukCameraService.selectUkCameraList(ukCamera);
        return getDataTable(list);
    }

    /**
     * 导出项目视频设备列表
     */
//    //@PreAuthorize("@ss.hasPermi('device:camera:export')")
    @Log(title = "项目视频设备", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkCamera ukCamera)
    {
        List<UkCamera> list = ukCameraService.selectUkCameraList(ukCamera);
        ExcelUtil<UkCamera> util = new ExcelUtil<UkCamera>(UkCamera.class);
        util.exportExcel(response, list, "项目视频设备数据");
    }

    /**
     * 获取项目视频设备详细信息
     */
//    //@PreAuthorize("@ss.hasPermi('device:camera:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukCameraService.selectUkCameraById(id));
    }

    /**
     * 新增项目视频设备
     */
//    //@PreAuthorize("@ss.hasPermi('device:camera:add')")
    @Log(title = "项目视频设备", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody UkCamera ukCamera)
    {
        return toAjax(ukCameraService.insertUkCamera(ukCamera));
    }

    /**
     * 修改项目视频设备
     */
//    //@PreAuthorize("@ss.hasPermi('device:camera:edit')")
    @Log(title = "项目视频设备", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/modify")
    public AjaxResult edit(@RequestBody UkCamera ukCamera)
    {
        return toAjax(ukCameraService.updateUkCamera(ukCamera));
    }

    /**
     * 删除项目视频设备
     */
//    //@PreAuthorize("@ss.hasPermi('device:camera:remove')")
    @Log(title = "项目视频设备", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(ukCameraService.deleteUkCameraByIds(ids));
    }
}
