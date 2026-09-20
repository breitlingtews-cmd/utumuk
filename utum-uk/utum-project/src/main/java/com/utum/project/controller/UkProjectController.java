package com.utum.project.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.project.domain.bo.UkProjectAddBo;
import com.utum.project.domain.bo.UkProjectQueryBo;
import com.utum.project.domain.vo.UkProjectVo;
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
import com.utum.project.domain.UkProject;
import com.utum.project.service.IUkProjectService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 项目Controller
 * 
 * @author huangboran
 * @date 2024-04-24
 */
@RestController
@RequestMapping("/project/project")
public class UkProjectController extends BaseController
{
    @Autowired
    private IUkProjectService ukProjectService;

    /**
     * 获取项目详细信息
     */
    @PreAuthorize("@ss.hasPermi('project:project:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukProjectService.selectUkProjectById(id));
    }



    @PreAuthorize("@ss.hasPermi('project:project:query')")
    @GetMapping(value = "/ext/{id}")
    public AjaxResult getExtInfo(@PathVariable("id") String id)
    {
        return success(ukProjectService.selectUkProjectAndExtById(id));
    }



    /**
     * 查询项目列表
     */
    @PreAuthorize("@ss.hasPermi('project:project:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkProjectQueryBo ukProjectQueryBo)
    {
//        startPage();
        startOrderBy();
        List<UkProjectVo> list = ukProjectService.selectUkProjectList(ukProjectQueryBo);
        return getDataTable(list);
    }

    /**
     * 导出项目列表
     */
    @PreAuthorize("@ss.hasPermi('project:project:export')")
    @Log(title = "项目", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkProjectQueryBo ukProject)
    {
        List<UkProjectVo> list = ukProjectService.selectUkProjectList(ukProject);
        ExcelUtil<UkProjectVo> util = new ExcelUtil<UkProjectVo>(UkProjectVo.class);
        util.exportExcel(response, list, "项目数据");
    }



    /**
     * 新增项目
     */
    @PreAuthorize("@ss.hasPermi('project:project:add')")
    @Log(title = "项目", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody UkProjectAddBo ukProjectAddBo)
    {
        return toAjax(ukProjectService.insertUkProject(ukProjectAddBo));
    }

    /**
     * 修改项目
     */
    @PreAuthorize("@ss.hasPermi('project:project:edit')")
    @Log(title = "项目", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/modify")
    public AjaxResult edit(@Validated @RequestBody UkProjectAddBo ukProjectAddBo)
    {
        return ukProjectService.updateUkProject(ukProjectAddBo);
    }

    /**
     * 删除项目
     */
    @PreAuthorize("@ss.hasPermi('project:project:remove')")
    @Log(title = "项目", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        try {
            return toAjax(ukProjectService.deleteUkProjectByIds(ids));
        } catch (RuntimeException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 查询项目列表
     */
    @PreAuthorize("@ss.hasPermi('project:project:list')")
    @GetMapping("/listMyAndCoProject")
    public TableDataInfo listMyAndCoProject(UkProjectQueryBo ukProjectQueryBo)
    {
//        startPage();
        startOrderBy();
        List<UkProjectVo> list = ukProjectService.listMyAndCoProject(ukProjectQueryBo);
        return getDataTable(list);
    }
}
