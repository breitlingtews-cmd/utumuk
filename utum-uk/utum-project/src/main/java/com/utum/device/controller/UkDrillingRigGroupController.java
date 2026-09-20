package com.utum.device.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.device.domain.bo.UkDrillingRigGroupBo;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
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
import com.utum.device.domain.UkDrillingRigGroup;
import com.utum.device.service.IUkDrillingRigGroupService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 钻机班组Controller
 * 
 * @author huangboran
 * @date 2024-04-26
 */
@RestController
@RequestMapping("/device/drillingRigGroup")
public class UkDrillingRigGroupController extends BaseController
{
    @Autowired
    private IUkDrillingRigGroupService ukDrillingRigGroupService;

    /**
     * 查询钻机班组列表
     */
    @PreAuthorize("@ss.hasPermi('device:riggroup:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkDrillingRigGroup ukDrillingRigGroup)
    {
        startPage();
        startOrderBy();
        List<UkDrillingRigGroup> list = ukDrillingRigGroupService.selectUkDrillingRigGroupList(ukDrillingRigGroup);
        return getDataTable(list);
    }

    /**
     * 导出钻机班组列表
     */
    @PreAuthorize("@ss.hasPermi('device:riggroup:export')")
    @Log(title = "钻机班组", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkDrillingRigGroup ukDrillingRigGroup)
    {
        List<UkDrillingRigGroup> list = ukDrillingRigGroupService.selectUkDrillingRigGroupList(ukDrillingRigGroup);
        ExcelUtil<UkDrillingRigGroup> util = new ExcelUtil<UkDrillingRigGroup>(UkDrillingRigGroup.class);
        util.exportExcel(response, list, "钻机班组数据");
    }

    /**
     * 获取钻机班组详细信息
     */
    @PreAuthorize("@ss.hasPermi('device:riggroup:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukDrillingRigGroupService.selectUkDrillingRigGroupById(id));
    }

    /**
     * 新增钻机班组
     */
    @PreAuthorize("@ss.hasPermi('device:riggroup:add')")
    @Log(title = "钻机班组", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@Validated @RequestBody UkDrillingRigGroupBo ukDrillingRigGroup)
    {
        return toAjax(ukDrillingRigGroupService.insertUkDrillingRigGroup(ukDrillingRigGroup));
    }

    /**
     * 修改钻机班组
     */
    @PreAuthorize("@ss.hasPermi('device:riggroup:edit')")
    @Log(title = "钻机班组", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/modify")
    public AjaxResult edit(@Validated @RequestBody UkDrillingRigGroupBo ukDrillingRigGroup)
    {
        return toAjax(ukDrillingRigGroupService.updateUkDrillingRigGroup(ukDrillingRigGroup));
    }

    /**
     * 删除钻机班组
     */
    @PreAuthorize("@ss.hasPermi('device:riggroup:remove')")
    @Log(title = "钻机班组", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(ukDrillingRigGroupService.deleteUkDrillingRigGroupByIds(ids));
    }
}
