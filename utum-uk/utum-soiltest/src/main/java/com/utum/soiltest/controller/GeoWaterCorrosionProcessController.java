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
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import com.utum.soiltest.service.IGeoWaterCorrosionProcessService;
import com.utum.soiltest.service.impl.GeoWaterSoilOriginalRecordExportService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 水腐蚀性试验过程数据Controller
 * 
 * @author utum
 * @date 2025-12-29
 */
@RestController
@RequestMapping("/soil-test/water-corrosion-process")
public class GeoWaterCorrosionProcessController extends BaseController {
    
    @Autowired
    private IGeoWaterCorrosionProcessService geoWaterCorrosionProcessService;

    @Autowired
    private GeoWaterSoilOriginalRecordExportService originalRecordExportService;

    /**
     * 查询水腐蚀性试验过程数据列表
     */
    @GetMapping("/list")
    public TableDataInfo list(GeoWaterCorrosionProcess geoWaterCorrosionProcess) {
        startPage();
        List<GeoWaterCorrosionProcess> list = geoWaterCorrosionProcessService.selectGeoWaterCorrosionProcessList(geoWaterCorrosionProcess);
        return getDataTable(list);
    }

    /**
     * 导出水腐蚀性试验过程数据列表
     */
    @Log(title = "水腐蚀性试验过程数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GeoWaterCorrosionProcess geoWaterCorrosionProcess) {
        List<GeoWaterCorrosionProcess> list = geoWaterCorrosionProcessService.selectGeoWaterCorrosionProcessList(geoWaterCorrosionProcess);
        ExcelUtil<GeoWaterCorrosionProcess> util = new ExcelUtil<GeoWaterCorrosionProcess>(GeoWaterCorrosionProcess.class);
        util.exportExcel(response, list, "水腐蚀性试验过程数据");
    }

    /** 按当前项目导出 S 水腐蚀性原始记录表。 */
    @Log(title = "水腐蚀性原始记录", businessType = BusinessType.EXPORT)
    @PostMapping("/project-original-export")
    public AjaxResult exportProjectOriginal(@RequestHeader("Projectid") String projectId) {
        return AjaxResult.success("导出成功", originalRecordExportService.exportWaterProject(projectId));
    }

    /** 导出当前取样的 S 水腐蚀性原始记录表。 */
    @Log(title = "水腐蚀性原始记录", businessType = BusinessType.EXPORT)
    @PostMapping("/sampling/{samplingId}/original-export")
    public AjaxResult exportSamplingOriginal(@PathVariable String samplingId,
                                             @RequestHeader("Projectid") String projectId) {
        return AjaxResult.success("导出成功",
                originalRecordExportService.exportWaterSample(projectId, samplingId));
    }

    /**
     * 获取水腐蚀性试验过程数据详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(geoWaterCorrosionProcessService.selectGeoWaterCorrosionProcessById(id));
    }

    /**
     * 根据样品ID获取水腐蚀性试验过程数据
     */
    @GetMapping(value = "/sample/{sampleId}")
    public AjaxResult getBySampleId(@PathVariable("sampleId") String sampleId) {
        return success(geoWaterCorrosionProcessService.selectBySampleId(sampleId));
    }

    /**
     * 统一按 zk_sampling.id 查过程数据（兼容有委托/无委托）
     */
    @GetMapping(value = "/sampling/{samplingId}")
    public AjaxResult getBySamplingId(@PathVariable("samplingId") String samplingId) {
        return success(geoWaterCorrosionProcessService.selectBySamplingId(samplingId));
    }

    /**
     * 新增水腐蚀性试验过程数据
     */
    @Log(title = "水腐蚀性试验过程数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody GeoWaterCorrosionProcess geoWaterCorrosionProcess) {
        return toAjax(geoWaterCorrosionProcessService.insertGeoWaterCorrosionProcess(geoWaterCorrosionProcess));
    }

    /**
     * 修改水腐蚀性试验过程数据
     */
    @Log(title = "水腐蚀性试验过程数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody GeoWaterCorrosionProcess geoWaterCorrosionProcess) {
        return toAjax(geoWaterCorrosionProcessService.updateGeoWaterCorrosionProcess(geoWaterCorrosionProcess));
    }

    /**
     * 删除水腐蚀性试验过程数据
     */
    @Log(title = "水腐蚀性试验过程数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(geoWaterCorrosionProcessService.deleteGeoWaterCorrosionProcessByIds(ids));
    }
}
