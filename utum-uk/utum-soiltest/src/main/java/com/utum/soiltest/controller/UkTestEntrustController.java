package com.utum.soiltest.controller;

import java.io.IOException;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.soiltest.domain.UkTestEntrust;
import com.utum.borehole.domain.vo.Ids;
import com.utum.soiltest.service.IUkTestEntrustService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;

import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 【请填写功能名称】Controller
 * 
 * @author pxp
 * @date 2024-06-13
 */
@RestController
@RequestMapping("/soil-test/entrust")
public class UkTestEntrustController extends BaseController
{
    @Autowired
    private IUkTestEntrustService ukTestEntrustService;

    /**
     * 查询【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:entrust:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkTestEntrust ukTestEntrust)
    {
        startPage();
        List<UkTestEntrust> list = ukTestEntrustService.selectUkTestEntrustList(ukTestEntrust);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:entrust:export')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkTestEntrust ukTestEntrust)
    {
        List<UkTestEntrust> list = ukTestEntrustService.selectUkTestEntrustList(ukTestEntrust);
        ExcelUtil<UkTestEntrust> util = new ExcelUtil<UkTestEntrust>(UkTestEntrust.class);
        util.exportExcel(response, list, "【请填写功能名称】数据");
    }


    /**
     * 导出【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:entrust:export')")
    @Log(title = "下载委托单", businessType = BusinessType.EXPORT)
    @PostMapping("/downEntrustExcel")
    public void downEntrustExcel(UkTestEntrust ukTestEntrust,HttpServletResponse response)
    {
        try {
            ukTestEntrustService.downEntrustExcel(ukTestEntrust,response);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @Log(title = "导出岩样原始记录表", businessType = BusinessType.EXPORT)
    @PostMapping("/downRockRecordExcel")
    public void downRockRecordExcel(UkTestEntrust ukTestEntrust,HttpServletResponse response)
    {
        try {
            ukTestEntrustService.downRockRecordExcel(ukTestEntrust,response);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


    @Log(title = "下载土工试验项目表", businessType = BusinessType.EXPORT)
    @PostMapping("/downEntrustTestExcel")
    public void downEntrustTestExcel(UkTestEntrust ukTestEntrust,HttpServletResponse response)
    {
        ukTestEntrustService.downEntrustTestExcel(ukTestEntrust,response);

    }


    /**
     * 获取【请填写功能名称】详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:entrust:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukTestEntrustService.selectUkTestEntrustById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:entrust:add')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/add")
    public AjaxResult add(@RequestBody UkTestEntrust ukTestEntrust)
    {
        return toAjax(ukTestEntrustService.insertUkTestEntrust(ukTestEntrust));
    }

    /**
     * 修改【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:entrust:edit')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody UkTestEntrust ukTestEntrust)
    {
        return toAjax(ukTestEntrustService.updateUkTestEntrust(ukTestEntrust));
    }

    /**
     * 删除【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:entrust:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
	@PostMapping("/delete")
    public AjaxResult remove(@RequestBody Ids ids)
    {
        return toAjax(ukTestEntrustService.deleteUkTestEntrustByIds(ids.getIds()));
    }


    /**
     *
     * @author pxp
     * @date 2024/6/14 18:06
     * * @param id
     * * @return AjaxResult
     * TODO   根据委托id 获取样品
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:query')")
    @GetMapping(value = "/samping/option")
    public AjaxResult getSampingByEntrustId(@RequestParam("entrustId") String entrustId , @RequestParam("type") String type , @RequestParam("projectId") String projectId )
    {

        return success(ukTestEntrustService.getSampingByEntrustId(entrustId,projectId,type));
    }

    @GetMapping(value = "/getSampingEntrustDateInfo")
    public AjaxResult getSampingEntrustDateInfo(@RequestParam("entrustId") String entrustId)
    {
        return success(ukTestEntrustService.getSampingEntrustDateInfo(entrustId));
    }
}
