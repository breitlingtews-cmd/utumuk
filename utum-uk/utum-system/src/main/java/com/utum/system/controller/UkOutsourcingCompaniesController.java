package com.utum.system.controller;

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
import com.utum.system.domain.UkOutsourcingCompanies;
import com.utum.system.service.IUkOutsourcingCompaniesService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 外包公司信息Controller
 * 
 * @author huangboran
 * @date 2024-05-09
 */
@RestController
@RequestMapping("/system/outcompanies")
public class UkOutsourcingCompaniesController extends BaseController
{
    @Autowired
    private IUkOutsourcingCompaniesService ukOutsourcingCompaniesService;

    /**
     * 查询外包公司信息列表
     */
    @PreAuthorize("@ss.hasPermi('system:outcompanies:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkOutsourcingCompanies ukOutsourcingCompanies)
    {
        startPage();
        startOrderBy();
        List<UkOutsourcingCompanies> list = ukOutsourcingCompaniesService.selectUkOutsourcingCompaniesList(ukOutsourcingCompanies);
        return getDataTable(list);
    }

    /**
     * 导出外包公司信息列表
     */
    @PreAuthorize("@ss.hasPermi('system:outcompanies:export')")
    @Log(title = "外包公司信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkOutsourcingCompanies ukOutsourcingCompanies)
    {
        List<UkOutsourcingCompanies> list = ukOutsourcingCompaniesService.selectUkOutsourcingCompaniesList(ukOutsourcingCompanies);
        ExcelUtil<UkOutsourcingCompanies> util = new ExcelUtil<UkOutsourcingCompanies>(UkOutsourcingCompanies.class);
        util.exportExcel(response, list, "外包公司信息数据");
    }

    /**
     * 获取外包公司信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:outcompanies:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukOutsourcingCompaniesService.selectUkOutsourcingCompaniesById(id));
    }

    /**
     * 新增外包公司信息
     */
    @PreAuthorize("@ss.hasPermi('system:outcompanies:add')")
    @Log(title = "外包公司信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UkOutsourcingCompanies ukOutsourcingCompanies)
    {
        return toAjax(ukOutsourcingCompaniesService.insertUkOutsourcingCompanies(ukOutsourcingCompanies));
    }

    /**
     * 修改外包公司信息
     */
    @PreAuthorize("@ss.hasPermi('system:outcompanies:edit')")
    @Log(title = "外包公司信息", businessType = BusinessType.UPDATE)
    @PostMapping("/modify")
    public AjaxResult edit(@RequestBody UkOutsourcingCompanies ukOutsourcingCompanies)
    {
        return toAjax(ukOutsourcingCompaniesService.updateUkOutsourcingCompanies(ukOutsourcingCompanies));
    }

    /**
     * 删除外包公司信息
     */
    @PreAuthorize("@ss.hasPermi('system:outcompanies:remove')")
    @Log(title = "外包公司信息", businessType = BusinessType.DELETE)
	@PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(ukOutsourcingCompaniesService.deleteUkOutsourcingCompaniesByIds(ids));
    }
}
