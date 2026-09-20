package com.utum.soiltest.controller;

import com.utum.common.annotation.Log;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.page.TableDataInfo;
import com.utum.common.enums.BusinessType;
import com.utum.common.utils.StringUtils;
import com.utum.soiltest.domain.GeoSolutionCalibrationSheet;
import com.utum.soiltest.domain.GeoSolutionPreparation;
import com.utum.soiltest.service.IGeoSolutionRecordService;
import com.utum.soiltest.service.impl.GeoSolutionRecordExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/soil-test")
public class GeoSolutionRecordController extends BaseController {
    @Autowired
    private IGeoSolutionRecordService recordService;

    @Autowired
    private GeoSolutionRecordExportService exportService;

    @GetMapping("/solution-calibration/list")
    public TableDataInfo calibrationList(GeoSolutionCalibrationSheet query,
                                         @RequestHeader("Projectid") String projectId) {
        startPage();
        List<GeoSolutionCalibrationSheet> list = recordService.selectSheetList(query, projectId);
        return getDataTable(list);
    }

    @GetMapping("/solution-calibration/definitions")
    public AjaxResult definitions(@RequestHeader("Projectid") String projectId) {
        return success(recordService.selectDefinitions(projectId));
    }

    @Log(title = "自定义标定溶液", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @DeleteMapping("/solution-calibration/definitions/{id}")
    public AjaxResult deleteCustomDefinition(@PathVariable String id,
                                             @RequestHeader("Projectid") String projectId) {
        return toAjax(recordService.deleteCustomDefinition(id, getUsername()));
    }

    @GetMapping("/solution-calibration/latest")
    public AjaxResult latestCalibration(
            @RequestParam(value = "effectiveDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date effectiveDate,
            @RequestHeader("Projectid") String projectId) {
        return success(recordService.selectLatestCompletedSheet(projectId, effectiveDate));
    }

    @GetMapping("/solution-calibration/latest-results")
    public AjaxResult latestCalibrationResults(
            @RequestParam(value = "effectiveDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date effectiveDate) {
        return success(recordService.selectLatestCalibrationResults(effectiveDate));
    }

    @GetMapping("/solution-calibration/results")
    public AjaxResult calibrationResults(
            @RequestParam(value = "solutionCode", required = false) String solutionCode,
            @RequestParam(value = "effectiveDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") Date effectiveDate) {
        return success(recordService.selectCalibrationResults(solutionCode, effectiveDate));
    }

    @GetMapping("/solution-calibration/{id}")
    public AjaxResult calibrationDetail(@PathVariable String id,
                                        @RequestHeader("Projectid") String projectId) {
        return success(recordService.selectSheetById(id, projectId));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/solution-calibration")
    public AjaxResult createCalibration(@RequestBody GeoSolutionCalibrationSheet sheet,
                                        @RequestHeader("Projectid") String projectId) {
        return success(recordService.createSheet(sheet, projectId, getUserId(), operatorName(), getUsername()));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PutMapping("/solution-calibration")
    public AjaxResult updateCalibration(@RequestBody GeoSolutionCalibrationSheet sheet,
                                        @RequestHeader("Projectid") String projectId) {
        return success(recordService.updateSheet(sheet, projectId, getUsername()));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/solution-calibration/{id}/complete")
    public AjaxResult completeCalibration(@PathVariable String id,
                                          @RequestHeader("Projectid") String projectId) {
        return success(recordService.completeSheet(id, projectId, getUsername()));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/solution-calibration/{id}/reopen")
    public AjaxResult reopenCalibration(@PathVariable String id,
                                        @RequestHeader("Projectid") String projectId) {
        return success(recordService.reopenSheet(id, projectId, getUsername()));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/solution-calibration/{id}/restore")
    public AjaxResult restoreCalibration(@PathVariable String id,
                                         @RequestHeader("Projectid") String projectId) {
        return success(recordService.restoreSheet(id, projectId, getUsername()));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/solution-calibration/{id}/void")
    public AjaxResult voidCalibration(@PathVariable String id,
                                      @RequestHeader("Projectid") String projectId) {
        return toAjax(recordService.voidSheet(id, projectId, getUsername()));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @DeleteMapping("/solution-calibration/{id}")
    public AjaxResult deleteCalibration(@PathVariable String id,
                                        @RequestHeader("Projectid") String projectId) {
        return toAjax(recordService.deleteSheet(id, projectId, getUsername()));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @DeleteMapping("/solution-calibration/{sheetId}/item/{itemId}")
    public AjaxResult deleteCustomItem(@PathVariable String sheetId, @PathVariable String itemId,
                                       @RequestHeader("Projectid") String projectId) {
        return toAjax(recordService.deleteCustomItem(sheetId, itemId, projectId));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.EXPORT)
    @PostMapping("/solution-calibration/export")
    public AjaxResult exportCalibrations(@RequestBody(required = false) GeoSolutionCalibrationSheet query) {
        return AjaxResult.success("导出成功", exportService.exportCalibrations(query));
    }

    @Log(title = "标准溶液标定记录", businessType = BusinessType.EXPORT)
    @PostMapping("/solution-calibration/{id}/export")
    public AjaxResult exportCalibration(@PathVariable String id,
                                        @RequestHeader("Projectid") String projectId) {
        return AjaxResult.success("导出成功", exportService.exportCalibration(id, projectId));
    }

    @GetMapping("/solution-preparation/list")
    public TableDataInfo preparationList(GeoSolutionPreparation query,
                                         @RequestHeader("Projectid") String projectId) {
        startPage();
        List<GeoSolutionPreparation> list = recordService.selectPreparationList(query, projectId);
        return getDataTable(list);
    }

    @GetMapping("/solution-preparation/{id}")
    public AjaxResult preparationDetail(@PathVariable String id,
                                        @RequestHeader("Projectid") String projectId) {
        return success(recordService.selectPreparationById(id, projectId));
    }

    @Log(title = "溶液配制记录", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/solution-preparation")
    public AjaxResult createPreparation(@RequestBody GeoSolutionPreparation preparation,
                                        @RequestHeader("Projectid") String projectId) {
        return success(recordService.createPreparation(preparation, projectId, getUserId(), operatorName(), getUsername()));
    }

    @Log(title = "溶液配制记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PutMapping("/solution-preparation")
    public AjaxResult updatePreparation(@RequestBody GeoSolutionPreparation preparation,
                                        @RequestHeader("Projectid") String projectId) {
        return success(recordService.updatePreparation(preparation, projectId, getUsername()));
    }

    @Log(title = "溶液配制记录", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @DeleteMapping("/solution-preparation/{id}")
    public AjaxResult deletePreparation(@PathVariable String id,
                                        @RequestHeader("Projectid") String projectId) {
        return toAjax(recordService.deletePreparation(id, projectId, getUsername()));
    }

    @Log(title = "溶液配制记录", businessType = BusinessType.EXPORT)
    @PostMapping("/solution-preparation/export")
    public AjaxResult exportPreparation(@RequestBody(required = false) GeoSolutionPreparation query,
                                        @RequestHeader("Projectid") String projectId) {
        return AjaxResult.success("导出成功", exportService.exportPreparation(query, projectId));
    }

    private String operatorName() {
        String nickName = getLoginUser().getUser() == null ? null : getLoginUser().getUser().getNickName();
        return StringUtils.isNotBlank(nickName) ? nickName : getUsername();
    }
}
