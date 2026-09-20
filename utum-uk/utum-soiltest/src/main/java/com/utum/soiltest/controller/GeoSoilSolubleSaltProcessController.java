package com.utum.soiltest.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import com.utum.soiltest.service.IGeoSoilSolubleSaltProcessService;
import com.utum.soiltest.service.impl.GeoWaterSoilOriginalRecordExportService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 土的易溶盐试验过程数据Controller
 * 
 * @author utum
 * @date 2025-12-30
 */
@RestController
@RequestMapping("/soil-test/soil-soluble-salt-process")
public class GeoSoilSolubleSaltProcessController extends BaseController {
    
    @Autowired
    private IGeoSoilSolubleSaltProcessService geoSoilSolubleSaltProcessService;

    @Autowired
    private GeoWaterSoilOriginalRecordExportService originalRecordExportService;

    /**
     * 查询土的易溶盐试验过程数据列表
     */
    @GetMapping("/list")
    public TableDataInfo list(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess) {
        startPage();
        List<GeoSoilSolubleSaltProcess> list = geoSoilSolubleSaltProcessService.selectGeoSoilSolubleSaltProcessList(geoSoilSolubleSaltProcess);
        return getDataTable(list);
    }

    /**
     * 导出土的易溶盐试验过程数据列表
     */
    @Log(title = "土的易溶盐试验过程数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess) {
        List<GeoSoilSolubleSaltProcess> list = geoSoilSolubleSaltProcessService.selectGeoSoilSolubleSaltProcessList(geoSoilSolubleSaltProcess);
        ExcelUtil<GeoSoilSolubleSaltProcess> util = new ExcelUtil<GeoSoilSolubleSaltProcess>(GeoSoilSolubleSaltProcess.class);
        util.exportExcel(response, list, "土的易溶盐试验过程数据");
    }

    /** 按当前项目导出 Z 土的易溶盐原始记录表。 */
    @Log(title = "土的易溶盐原始记录", businessType = BusinessType.EXPORT)
    @PostMapping("/project-original-export")
    public AjaxResult exportProjectOriginal(@RequestHeader("Projectid") String projectId) {
        return AjaxResult.success("导出成功", originalRecordExportService.exportSoilProject(projectId));
    }

    /** 导出当前取样的 Z 土易溶盐原始记录表。 */
    @Log(title = "土的易溶盐原始记录", businessType = BusinessType.EXPORT)
    @PostMapping("/sampling/{samplingId}/original-export")
    public AjaxResult exportSamplingOriginal(@PathVariable String samplingId,
                                             @RequestHeader("Projectid") String projectId) {
        return AjaxResult.success("导出成功",
                originalRecordExportService.exportSoilSample(projectId, samplingId));
    }

    /**
     * 获取土的易溶盐试验过程数据详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(geoSoilSolubleSaltProcessService.selectGeoSoilSolubleSaltProcessById(id));
    }

    /**
     * 根据样品ID获取土的易溶盐试验过程数据
     */
    @GetMapping(value = "/sample/{sampleId}")
    public AjaxResult getBySampleId(@PathVariable("sampleId") String sampleId) {
        return success(geoSoilSolubleSaltProcessService.selectBySampleId(sampleId));
    }

    /**
     * 统一按 zk_sampling.id 查过程数据（兼容有委托/无委托）
     */
    @GetMapping(value = "/sampling/{samplingId}")
    public AjaxResult getBySamplingId(@PathVariable("samplingId") String samplingId) {
        return success(geoSoilSolubleSaltProcessService.selectBySamplingId(samplingId));
    }

    /**
     * 新增土的易溶盐试验过程数据
     */
    @Log(title = "土的易溶盐试验过程数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess) {
        return toAjax(geoSoilSolubleSaltProcessService.insertGeoSoilSolubleSaltProcess(geoSoilSolubleSaltProcess));
    }

    /**
     * 修改土的易溶盐试验过程数据
     */
    @Log(title = "土的易溶盐试验过程数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess) {
        return toAjax(geoSoilSolubleSaltProcessService.updateGeoSoilSolubleSaltProcess(geoSoilSolubleSaltProcess));
    }

    /**
     * 删除土的易溶盐试验过程数据
     */
    @Log(title = "土的易溶盐试验过程数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(geoSoilSolubleSaltProcessService.deleteGeoSoilSolubleSaltProcessByIds(ids));
    }
}
