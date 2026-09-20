package com.utum.soiltest.controller;

import com.utum.common.annotation.Log;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.page.TableDataInfo;
import com.utum.common.enums.BusinessType;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.vo.RockPointLoadGroup;
import com.utum.soiltest.service.IUkProjectRockPointLoadOriginalService;
import com.utum.soiltest.service.impl.RockPointLoadOriginalRecordExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 岩石点载荷试验数据Controller
 * 
 * @author viewer
 * @date 2025-12-16
 */
@RestController
@RequestMapping("/soil-test/original/rock-point-load")
public class UkProjectRockPointLoadOriginalController extends BaseController
{
    @Autowired
    private IUkProjectRockPointLoadOriginalService ukProjectRockPointLoadOriginalService;

    @Autowired
    private RockPointLoadOriginalRecordExportService originalRecordExportService;

    @GetMapping("/list")
    public TableDataInfo list(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal)
    {
        startOrderBy();
        startPage();
        List<UkProjectRockPointLoadOriginal> list = ukProjectRockPointLoadOriginalService.selectUkProjectRockPointLoadOriginalList(ukProjectRockPointLoadOriginal);
        return getDataTable(list);
    }

    @Log(title = "岩石点载荷试验数据导出", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal)
    {
        List<UkProjectRockPointLoadOriginal> list = ukProjectRockPointLoadOriginalService.selectUkProjectRockPointLoadOriginalList(ukProjectRockPointLoadOriginal);
        ExcelUtil<UkProjectRockPointLoadOriginal> util = new ExcelUtil<UkProjectRockPointLoadOriginal>(UkProjectRockPointLoadOriginal.class);
        util.exportExcel(response, list, "岩石点载荷试验数据");
    }

    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukProjectRockPointLoadOriginalService.selectUkProjectRockPointLoadOriginalById(id));
    }

    @Log(title = "岩石点载荷试验数据新增", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal)
    {
        return toAjax(ukProjectRockPointLoadOriginalService.insertUkProjectRockPointLoadOriginal(ukProjectRockPointLoadOriginal));
    }

    @Log(title = "岩石点载荷试验数据修改", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal)
    {
        return toAjax(ukProjectRockPointLoadOriginalService.updateUkProjectRockPointLoadOriginal(ukProjectRockPointLoadOriginal));
    }

    @Log(title = "岩石点载荷试验数据删除", businessType = BusinessType.DELETE)
    @PostMapping("/delete")
    public AjaxResult remove(@RequestParam("ids") String[] ids)
    {
        return toAjax(ukProjectRockPointLoadOriginalService.deleteUkProjectRockPointLoadOriginalByIds(ids));
    }

    @Log(title = "岩石点载荷试验数据导入", businessType = BusinessType.IMPORT)
    @PostMapping("/import")
    public AjaxResult importData(@RequestParam("file") MultipartFile file,
                                 @RequestParam("projectId") String projectId,
                                 @RequestParam(value = "entrustId", required = false) String entrustId)
    {
        String message = ukProjectRockPointLoadOriginalService.importData(file, projectId, entrustId);
        return success(message);
    }

    /**
     * 根据项目ID删除岩石点载荷试验数据
     * 支持动态参数：projectId（按项目删除所有）或 ids（按ID数组删除）
     */
    @Log(title = "岩石点载荷试验数据删除", businessType = BusinessType.DELETE)
    @PostMapping("/deleteByProject")
    public AjaxResult deleteByProject(@RequestParam(value = "projectId", required = false) String projectId,
                                       @RequestParam(value = "ids", required = false) String[] ids)
    {
        if (projectId != null && !projectId.isEmpty()) {
            return toAjax(ukProjectRockPointLoadOriginalService.deleteByProjectId(projectId));
        } else if (ids != null && ids.length > 0) {
            return toAjax(ukProjectRockPointLoadOriginalService.deleteUkProjectRockPointLoadOriginalByIds(ids));
        } else {
            return error("请提供projectId或ids参数");
        }
    }

    /**
     * 根据委托ID删除岩石点载荷试验数据
     */
    @Log(title = "岩石点载荷试验数据删除", businessType = BusinessType.DELETE)
    @PostMapping("/deleteByEntrust")
    public AjaxResult deleteByEntrust(@RequestParam("entrustId") String entrustId)
    {
        return toAjax(ukProjectRockPointLoadOriginalService.deleteByEntrustId(entrustId));
    }

    /**
     * 获取项目下有数据的不重复委托列表
     */
    @GetMapping("/entrustList")
    public AjaxResult getEntrustList(@RequestParam("projectId") String projectId)
    {
        return success(ukProjectRockPointLoadOriginalService.selectDistinctEntrustByProjectId(projectId));
    }

    @GetMapping("/group-list")
    public TableDataInfo groupList(@RequestHeader("Projectid") String projectId,
                                   @RequestParam(value = "keyword", required = false) String keyword) {
        startPage();
        return getDataTable(ukProjectRockPointLoadOriginalService.selectGroupList(projectId, keyword));
    }

    @GetMapping("/group")
    public AjaxResult getGroup(@RequestHeader("Projectid") String projectId,
                               @RequestParam("sampleNo") String sampleNo) {
        return success(ukProjectRockPointLoadOriginalService.selectGroup(projectId, sampleNo));
    }

    @Log(title = "岩石点荷载记录保存", businessType = BusinessType.UPDATE)
    @PostMapping("/group/save")
    public AjaxResult saveGroup(@RequestHeader("Projectid") String projectId,
                                @RequestBody RockPointLoadGroup group) {
        return success(ukProjectRockPointLoadOriginalService.saveGroup(projectId, group));
    }

    @Log(title = "岩石点荷载记录删除", businessType = BusinessType.DELETE)
    @PostMapping("/group/delete")
    public AjaxResult deleteGroup(@RequestHeader("Projectid") String projectId,
                                  @RequestParam("sampleNo") String sampleNo) {
        return toAjax(ukProjectRockPointLoadOriginalService.deleteGroup(projectId, sampleNo));
    }

    @GetMapping("/sample-options")
    public TableDataInfo sampleOptions(@RequestHeader("Projectid") String projectId,
                                       @RequestParam(value = "keyword", required = false) String keyword) {
        startPage();
        return getDataTable(ukProjectRockPointLoadOriginalService.selectSampleOptions(projectId, keyword));
    }

    @Log(title = "岩石点荷载原始记录", businessType = BusinessType.EXPORT)
    @PostMapping("/group/original-export")
    public AjaxResult exportGroupOriginal(@RequestHeader("Projectid") String projectId,
                                          @RequestParam("sampleNo") String sampleNo,
                                          @RequestParam(value = "includeWeatheringDegree", defaultValue = "false")
                                          boolean includeWeatheringDegree,
                                          @RequestParam(value = "executionStandard", required = false)
                                          String executionStandard,
                                          @RequestParam(value = "instrumentChecked", required = false)
                                          Boolean instrumentChecked,
                                          @RequestParam(value = "format", defaultValue = "excel") String format) {
        return AjaxResult.success("导出成功", originalRecordExportService.exportGroup(
                projectId, sampleNo, includeWeatheringDegree,
                executionStandard, instrumentChecked, getUsername(), format));
    }

    @Log(title = "岩石点荷载原始记录", businessType = BusinessType.EXPORT)
    @PostMapping("/project-original-export")
    public AjaxResult exportProjectOriginal(@RequestHeader("Projectid") String projectId,
                                            @RequestParam(value = "includeWeatheringDegree", defaultValue = "false")
                                            boolean includeWeatheringDegree,
                                            @RequestParam(value = "executionStandard", required = false)
                                            String executionStandard,
                                            @RequestParam(value = "instrumentChecked", required = false)
                                            Boolean instrumentChecked,
                                            @RequestParam(value = "format", defaultValue = "excel") String format) {
        return AjaxResult.success("导出成功", originalRecordExportService.exportProject(
                projectId, includeWeatheringDegree,
                executionStandard, instrumentChecked, getUsername(), format));
    }
}
