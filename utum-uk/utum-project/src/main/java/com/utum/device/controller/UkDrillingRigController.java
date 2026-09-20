package com.utum.device.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.device.domain.bo.CopyDrillingRigBo;
import com.utum.device.domain.bo.UkDrillingRigBo;
import com.utum.device.domain.bo.UkDrillingRigQueryBo;
import com.utum.device.domain.bo.UkDrillingRigTreeQueryBo;
import com.utum.device.domain.vo.UkDrillingRigVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.device.domain.UkDrillingRig;
import com.utum.device.service.IUkDrillingRigService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 钻机Controller
 * 
 * @author huangboran
 * @date 2024-04-26
 */
@RestController
@RequestMapping("/device/drillingRig")
public class UkDrillingRigController extends BaseController
{
    @Autowired
    private IUkDrillingRigService ukDrillingRigService;

    /**
     * 查询钻机列表
     */
    @PreAuthorize("@ss.hasPermi('device:rig:list')")
    @GetMapping("/list")
    public TableDataInfo list(@Validated UkDrillingRigQueryBo ukDrillingRig)
    {
        startPage();
        startOrderBy();
        List<UkDrillingRig> list = ukDrillingRigService.selectUkDrillingRigList(ukDrillingRig);
        return getDataTable(list);
    }

    /**
     * 查询项目钻机树表
     */
   @PreAuthorize("@ss.hasPermi('device:rig:treelist')")
    @GetMapping("/tree")
    public TableDataInfo tree(@Validated UkDrillingRigTreeQueryBo ukDrillingRigTreeQueryBo)
    {
        startPage();
        List<UkDrillingRigVO> list = ukDrillingRigService.selectUkDrillingRigTreeList(ukDrillingRigTreeQueryBo);
        return getDataTable(list);
    }

    /**
     * 导出钻机列表
     */
    @PreAuthorize("@ss.hasPermi('device:rig:export')")
    @Log(title = "钻机", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @Validated UkDrillingRigQueryBo ukDrillingRig)
    {
        List<UkDrillingRig> list = ukDrillingRigService.selectUkDrillingRigList(ukDrillingRig);
        ExcelUtil<UkDrillingRig> util = new ExcelUtil<UkDrillingRig>(UkDrillingRig.class);
        util.exportExcel(response, list, "钻机数据");
    }

    /**
     * 获取钻机详细信息
     */
    @PreAuthorize("@ss.hasPermi('device:rig:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukDrillingRigService.selectUkDrillingRigById(id));
    }

    /**
     * 新增钻机 app端新增钻机时直接填写班组 ，如果班组不存在，需要先新增班组
     */
    @PreAuthorize("@ss.hasPermi('device:rig:add')")
    @Log(title = "钻机", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/addRigAndRigGroup")
    public AjaxResult addRigAndRigGroup(@Validated @RequestBody UkDrillingRigBo ukDrillingRig)
    {
        return toAjax(ukDrillingRigService.insertUkDrillingRigAndRigGroup(ukDrillingRig));
    }

    /**
     * 新增钻机
     */
    @PreAuthorize("@ss.hasPermi('device:rig:add')")
    @Log(title = "钻机", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@Validated @RequestBody UkDrillingRigBo ukDrillingRig)
    {
        return toAjax(ukDrillingRigService.insertUkDrillingRig(ukDrillingRig));
    }


    /**
     * 修改钻机
     */
    @PreAuthorize("@ss.hasPermi('device:rig:edit')")
    @Log(title = "钻机", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/modify")
    public AjaxResult edit(@RequestBody UkDrillingRigBo ukDrillingRig)
    {
        return toAjax(ukDrillingRigService.updateUkDrillingRig(ukDrillingRig));
    }

    /**
     * 删除钻机
     */
    @PreAuthorize("@ss.hasPermi('device:rig:remove')")
    @Log(title = "钻机", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(ukDrillingRigService.deleteUkDrillingRigByIds(ids));
    }

    /**
     * 迁移钻机
     */
    @PreAuthorize("@ss.hasPermi('device:rig:copy')")
    @Log(title = "钻机", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/copy")
    public AjaxResult copy(@Validated @RequestBody CopyDrillingRigBo copyDrillingRigBo)
    {
        return toAjax(ukDrillingRigService.copyDrillingRig(copyDrillingRigBo));
    }

    /**
     * @Description: 根据地层编号模糊查询
     * @author cq
     * @date 2024/5/14
     */
    @GetMapping("/listAllLikeDrillingRigCode")
    public TableDataInfo listAllLikeDrillingRigCode(UkDrillingRig ukDrillingRig, @RequestParam(required = false) String orderBy) {
        startPage();
        List<UkDrillingRig> list = ukDrillingRigService.listAllLikeDrillingRigCode(ukDrillingRig, orderBy);
        return getDataTable(list);
    }


}
