package com.utum.inside.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.borehole.domain.vo.Ids;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.inside.domain.ZkProfile;
import com.utum.inside.service.IZkProfileService;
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
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 【请填写功能名称】Controller
 * 
 * @author pxp
 * @date 2024-08-22
 */
@RestController
@RequestMapping("/inside/profile")
public class ZkProfileController extends BaseController
{
    @Autowired
    private IZkProfileService zkProfileService;

    /**
     * 查询【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:profile:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkProfile zkProfile)
    {
        startPage();
        List<ZkProfile> list = zkProfileService.selectZkProfileList(zkProfile);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:profile:export')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkProfile zkProfile)
    {
        List<ZkProfile> list = zkProfileService.selectZkProfileList(zkProfile);
        ExcelUtil<ZkProfile> util = new ExcelUtil<ZkProfile>(ZkProfile.class);
        util.exportExcel(response, list, "【请填写功能名称】数据");
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:profile:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(zkProfileService.selectZkProfileById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:profile:add')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ZkProfile zkProfile)
    {
        return toAjax(zkProfileService.insertZkProfile(zkProfile));
    }

    /**
     * 修改【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:profile:edit')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody ZkProfile zkProfile)
    {
        return toAjax(zkProfileService.updateZkProfile(zkProfile));
    }

    /**
     * 删除【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:profile:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
	@PostMapping("/delete")
    public AjaxResult remove(@RequestBody Ids ids)
    {
        return toAjax(zkProfileService.deleteZkProfileByIds(ids.getIds()));
    }
}
