package com.utum.device.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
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
import com.utum.device.domain.UkDevice;
import com.utum.device.service.IUkDeviceService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 设备Controller
 * 
 * @author huangboran
 * @date 2024-04-26
 */
@RestController
@RequestMapping("/device/device")
public class UkDeviceController extends BaseController
{
    @Autowired
    private IUkDeviceService ukDeviceService;

    /**
     * 查询设备列表
     */
    @PreAuthorize("@ss.hasPermi('device:device:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkDevice ukDevice)
    {
        startPage();
        List<UkDevice> list = ukDeviceService.selectUkDeviceList(ukDevice);
        return getDataTable(list);
    }

    /**
     * 导出设备列表
     */
    @PreAuthorize("@ss.hasPermi('device:device:export')")
    @Log(title = "设备", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkDevice ukDevice)
    {
        List<UkDevice> list = ukDeviceService.selectUkDeviceList(ukDevice);
        ExcelUtil<UkDevice> util = new ExcelUtil<UkDevice>(UkDevice.class);
        util.exportExcel(response, list, "设备数据");
    }

    /**
     * 获取设备详细信息
     */
    @PreAuthorize("@ss.hasPermi('device:device:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukDeviceService.selectUkDeviceById(id));
    }

    /**
     * 新增设备
     */
    @PreAuthorize("@ss.hasPermi('device:device:add')")
    @Log(title = "设备", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UkDevice ukDevice)
    {
        return toAjax(ukDeviceService.insertUkDevice(ukDevice));
    }

    /**
     * 修改设备
     */
    @PreAuthorize("@ss.hasPermi('device:device:edit')")
    @Log(title = "设备", businessType = BusinessType.UPDATE)
    @PostMapping("/modify")
    public AjaxResult edit(@RequestBody UkDevice ukDevice)
    {
        return toAjax(ukDeviceService.updateUkDevice(ukDevice));
    }

    /**
     * 删除设备
     */
    @PreAuthorize("@ss.hasPermi('device:device:remove')")
    @Log(title = "设备", businessType = BusinessType.DELETE)
    @PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(ukDeviceService.deleteUkDeviceByIds(ids));
    }
}
