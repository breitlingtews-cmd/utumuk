package com.utum.soiltest.controller;

import com.utum.common.annotation.Log;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.page.TableDataInfo;
import com.utum.common.enums.BusinessType;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import com.utum.soiltest.service.IUkProjectRockUniaxialOriginalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 岩石单轴抗压试验数据Controller
 * 
 * @author viewer
 * @date 2025-12-16
 */
@RestController
@RequestMapping("/soil-test/original/rock-uniaxial")
public class UkProjectRockUniaxialOriginalController extends BaseController
{
    @Autowired
    private IUkProjectRockUniaxialOriginalService ukProjectRockUniaxialOriginalService;

    /**
     * 查询岩石单轴抗压试验数据列表
     */
    @GetMapping("/list")
    public TableDataInfo list(UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal)
    {
        startOrderBy();
        startPage();
        List<UkProjectRockUniaxialOriginal> list = ukProjectRockUniaxialOriginalService.selectUkProjectRockUniaxialOriginalList(ukProjectRockUniaxialOriginal);
        return getDataTable(list);
    }

    /**
     * 导出岩石单轴抗压试验数据列表
     */
    @Log(title = "岩石单轴抗压试验数据导出", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal)
    {
        List<UkProjectRockUniaxialOriginal> list = ukProjectRockUniaxialOriginalService.selectUkProjectRockUniaxialOriginalList(ukProjectRockUniaxialOriginal);
        ExcelUtil<UkProjectRockUniaxialOriginal> util = new ExcelUtil<UkProjectRockUniaxialOriginal>(UkProjectRockUniaxialOriginal.class);
        util.exportExcel(response, list, "岩石单轴抗压试验数据");
    }

    /**
     * 获取岩石单轴抗压试验数据详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukProjectRockUniaxialOriginalService.selectUkProjectRockUniaxialOriginalById(id));
    }

    /**
     * 新增岩石单轴抗压试验数据
     */
    @Log(title = "岩石单轴抗压试验数据新增", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal)
    {
        return toAjax(ukProjectRockUniaxialOriginalService.insertUkProjectRockUniaxialOriginal(ukProjectRockUniaxialOriginal));
    }

    /**
     * 修改岩石单轴抗压试验数据
     */
    @Log(title = "岩石单轴抗压试验数据修改", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal)
    {
        return toAjax(ukProjectRockUniaxialOriginalService.updateUkProjectRockUniaxialOriginal(ukProjectRockUniaxialOriginal));
    }

    /**
     * 删除岩石单轴抗压试验数据
     */
    @Log(title = "岩石单轴抗压试验数据删除", businessType = BusinessType.DELETE)
    @PostMapping("/delete")
    public AjaxResult remove(@RequestParam("ids") String[] ids)
    {
        return toAjax(ukProjectRockUniaxialOriginalService.deleteUkProjectRockUniaxialOriginalByIds(ids));
    }

    /**
     * 导入岩石单轴抗压试验数据
     */
    @Log(title = "岩石单轴抗压试验数据导入", businessType = BusinessType.IMPORT)
    @PostMapping("/import")
    public AjaxResult importData(@RequestParam("file") MultipartFile file,
                                 @RequestParam("projectId") String projectId,
                                 @RequestParam(value = "entrustId", required = false) String entrustId)
    {
        String message = ukProjectRockUniaxialOriginalService.importData(file, projectId, entrustId);
        return success(message);
    }

    /**
     * 根据项目ID删除岩石单轴抗压试验数据
     * 支持动态参数：projectId（按项目删除所有）或 ids（按ID数组删除）
     */
    @Log(title = "岩石单轴抗压试验数据删除", businessType = BusinessType.DELETE)
    @PostMapping("/deleteByProject")
    public AjaxResult deleteByProject(@RequestParam(value = "projectId", required = false) String projectId,
                                       @RequestParam(value = "ids", required = false) String[] ids)
    {
        if (projectId != null && !projectId.isEmpty()) {
            return toAjax(ukProjectRockUniaxialOriginalService.deleteByProjectId(projectId));
        } else if (ids != null && ids.length > 0) {
            return toAjax(ukProjectRockUniaxialOriginalService.deleteUkProjectRockUniaxialOriginalByIds(ids));
        } else {
            return error("请提供projectId或ids参数");
        }
    }

    /**
     * 根据委托ID删除岩石单轴抗压试验数据
     */
    @Log(title = "岩石单轴抗压试验数据删除", businessType = BusinessType.DELETE)
    @PostMapping("/deleteByEntrust")
    public AjaxResult deleteByEntrust(@RequestParam("entrustId") String entrustId)
    {
        return toAjax(ukProjectRockUniaxialOriginalService.deleteByEntrustId(entrustId));
    }

    /**
     * 获取项目下有数据的不重复委托列表
     */
    @GetMapping("/entrustList")
    public AjaxResult getEntrustList(@RequestParam("projectId") String projectId)
    {
        return success(ukProjectRockUniaxialOriginalService.selectDistinctEntrustByProjectId(projectId));
    }
}
