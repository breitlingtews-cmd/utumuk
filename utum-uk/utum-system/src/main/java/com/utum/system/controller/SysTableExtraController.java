package com.utum.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.validate.AddGroup;
import com.utum.common.validate.EditGroup;
import com.utum.common.validate.QueryGroup;
import com.utum.system.domain.SysTableExtraAttribute;
import com.utum.system.domain.bo.ExtraAttributeDelBo;
import com.utum.system.domain.bo.ExtraTableAttributeBo;
import com.utum.system.service.ISysTableExtraAttributeService;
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
import com.utum.system.domain.SysTableExtra;
import com.utum.system.service.ISysTableExtraService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 项目扩展管理Controller
 * 
 * @author huangboran
 * @date 2024-05-16
 */
@RestController
@RequestMapping("/system/extra")
public class SysTableExtraController extends BaseController
{
    @Autowired
    private ISysTableExtraService sysTableExtraService;

    @Autowired
    private ISysTableExtraAttributeService extraAttributeService;

    /**
     * 查询项目扩展管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:extra:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysTableExtra sysTableExtra)
    {
        startPage();
        List<SysTableExtra> list = sysTableExtraService.selectSysTableExtraList(sysTableExtra);
        return getDataTable(list);
    }

    /**
     * 导出项目扩展管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:extra:export')")
    @Log(title = "项目扩展管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysTableExtra sysTableExtra)
    {
        List<SysTableExtra> list = sysTableExtraService.selectSysTableExtraList(sysTableExtra);
        ExcelUtil<SysTableExtra> util = new ExcelUtil<SysTableExtra>(SysTableExtra.class);
        util.exportExcel(response, list, "项目扩展管理数据");
    }

    /**
     * 获取项目扩展管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:extra:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(sysTableExtraService.selectSysTableExtraById(id));
    }

    /**
     * 新增项目扩展管理
     */
    @PreAuthorize("@ss.hasPermi('system:extra:add')")
    @Log(title = "项目扩展管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysTableExtra sysTableExtra)
    {
        return toAjax(sysTableExtraService.insertSysTableExtra(sysTableExtra));
    }

    /**
     * 修改项目扩展管理
     */
    @PreAuthorize("@ss.hasPermi('system:extra:edit')")
    @Log(title = "项目扩展管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysTableExtra sysTableExtra)
    {
        return toAjax(sysTableExtraService.updateSysTableExtra(sysTableExtra));
    }

    /**
     * 删除项目扩展管理
     */
    @PreAuthorize("@ss.hasPermi('system:extra:remove')")
    @Log(title = "项目扩展管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(sysTableExtraService.deleteSysTableExtraByIds(ids));
    }





    /**
     * 查询项目扩展属性列表
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:list')")
    @GetMapping("/attribute/list")
    public TableDataInfo list(@Validated ExtraTableAttributeBo extraTableAttributeBo)
    {
        startPage();
        List<SysTableExtraAttribute> list = extraAttributeService.selectExtraAttributeList(extraTableAttributeBo);
        return getDataTable(list);
    }

    /**
     * 导出项目扩展属性列表
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:export')")
    @Log(title = "项目扩展属性", businessType = BusinessType.EXPORT)
    @PostMapping("/attribute/export")
    public void export(HttpServletResponse response, @Validated ExtraTableAttributeBo extraTableAttributeBo)
    {
        List<SysTableExtraAttribute> list = extraAttributeService.selectExtraAttributeList(extraTableAttributeBo);
        ExcelUtil<SysTableExtraAttribute> util = new ExcelUtil<SysTableExtraAttribute>(SysTableExtraAttribute.class);
        util.exportExcel(response, list, "项目扩展属性数据");
    }

    /**
     * 获取项目扩展属性详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:query')")
    @GetMapping(value = "/attribute")
    public AjaxResult getAttributeInfo(ExtraTableAttributeBo extraTableAttributeBo)
    {
        return success(extraAttributeService.selectExtraAttributeById(extraTableAttributeBo));
    }

    /**
     * 新增项目扩展属性
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:add')")
    @Log(title = "项目扩展属性", businessType = BusinessType.INSERT)
    @PostMapping("/attribute")
    public AjaxResult add(@RequestBody @Validated(AddGroup.class) ExtraTableAttributeBo extraTableAttributeBo)
    {
        return toAjax(extraAttributeService.insertExtraAttribute(extraTableAttributeBo));
    }

    /**
     * 修改项目扩展属性
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:edit')")
    @Log(title = "项目扩展属性", businessType = BusinessType.UPDATE)
    @PostMapping("/attribute/modiy")
    public AjaxResult edit(@RequestBody @Validated(EditGroup.class) ExtraTableAttributeBo extraTableAttributeBo)
    {
        return toAjax(extraAttributeService.updateExtraAttribute(extraTableAttributeBo));
    }

    /**
     * 删除项目扩展属性
     */
    @PreAuthorize("@ss.hasPermi('system:attribute:remove')")
    @Log(title = "项目扩展属性", businessType = BusinessType.DELETE)
    @PostMapping("/attribute/del")
    public AjaxResult attributeRemove(@RequestBody @Validated(EditGroup.class) ExtraAttributeDelBo extraAttributeDelBo)
    {
        return toAjax(extraAttributeService.deleteExtraAttributeByIds(extraAttributeDelBo));
    }
}
