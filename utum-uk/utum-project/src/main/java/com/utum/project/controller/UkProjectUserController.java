package com.utum.project.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.validate.QueryGroup;
import com.utum.project.domain.bo.UkProjectMemberAddBo;
import com.utum.project.domain.bo.UkProjectMemberBatchAddBo;
import com.utum.project.domain.bo.UkProjectMemberBo;
import com.utum.project.domain.bo.UserSearchBo;
import com.utum.project.domain.vo.UkProjectMemberVo;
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
import com.utum.project.domain.UkProjectUser;
import com.utum.project.service.IUkProjectUserService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 项目成员Controller
 * 
 * @author huangboran
 * @date 2024-04-24
 */
@RestController
@RequestMapping("/project/member")
public class UkProjectUserController extends BaseController
{
    @Autowired
    private IUkProjectUserService ukProjectUserService;

    /**
     * 查询项目成员列表
     */
    @PreAuthorize("@ss.hasPermi('project:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(@Validated(QueryGroup.class) UkProjectMemberBo ukProjectMemberBo)
    {
        startPage();
        startOrderBy();
        List<UkProjectMemberVo> list = ukProjectUserService.selectUkProjectUserList(ukProjectMemberBo);
        return getDataTable(list);
    }

    /**
     * 查询项目所在部门及以下成员
     */
    @PreAuthorize("@ss.hasPermi('project:user:list')")
    @GetMapping("/user")
    public TableDataInfo userList(UserSearchBo userSearchBo)
    {
        startPage();
        startOrderBy();
        List<UkProjectMemberVo> list = ukProjectUserService.selectUkProjectDeptMemberList(userSearchBo);
        return getDataTable(list);
    }

    /**
     * 查询项目所在部门及以下成员
     */
    @PreAuthorize("@ss.hasPermi('project:user:list')")
    @GetMapping("/alluser")
    public TableDataInfo userAllList(UserSearchBo userSearchBo)
    {
        startPage();
        startOrderBy();
        List<UkProjectMemberVo> list = ukProjectUserService.selectAllUserList(userSearchBo);
        return getDataTable(list);
    }

    /**
     * 导出项目成员列表
     */
    @PreAuthorize("@ss.hasPermi('project:user:export')")
    @Log(title = "项目成员", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @Validated UkProjectMemberBo ukProjectMemberBo)
    {
        List<UkProjectMemberVo> list = ukProjectUserService.selectUkProjectUserList(ukProjectMemberBo);
        ExcelUtil<UkProjectMemberVo> util = new ExcelUtil<UkProjectMemberVo>(UkProjectMemberVo.class);
        util.exportExcel(response, list, "项目成员数据");
    }

    /**
     * 获取项目成员详细信息
     */
    @PreAuthorize("@ss.hasPermi('project:user:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukProjectUserService.selectUkProjectUserById(id));
    }

    /**
     * 新增项目成员
     */
    @PreAuthorize("@ss.hasPermi('project:user:add')")
    @Log(title = "项目成员", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@Validated @RequestBody UkProjectMemberAddBo ukProjectMemberAddBo)
    {
        return toAjax(ukProjectUserService.insertUkProjectUser(ukProjectMemberAddBo));
    }

    /**
     * 新增项目成员
     */
    @PreAuthorize("@ss.hasPermi('project:user:batchAdd')")
    @Log(title = "项目成员", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/batchAdd")
    public AjaxResult batchAdd(@Validated @RequestBody UkProjectMemberBatchAddBo ukProjectMemberAddBo)
    {
        return ukProjectUserService.insertUkProjectUserBatch(ukProjectMemberAddBo);
    }

    /**
     * 修改项目成员
     */
    @PreAuthorize("@ss.hasPermi('project:user:edit')")
    @Log(title = "项目成员", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/modify")
    public AjaxResult edit(@RequestBody UkProjectMemberAddBo ukProjectUser)
    {
        return toAjax(ukProjectUserService.updateUkProjectUser(ukProjectUser));
    }

    /**
     * 删除项目成员
     */
    @PreAuthorize("@ss.hasPermi('project:user:remove')")
    @Log(title = "项目成员", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
	@PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(ukProjectUserService.deleteUkProjectUserByIds(ids));
    }
}
