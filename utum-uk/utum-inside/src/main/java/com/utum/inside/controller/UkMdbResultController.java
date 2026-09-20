package com.utum.inside.controller;

import com.utum.common.annotation.Log;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.page.TableDataInfo;
import com.utum.common.enums.BusinessType;
import com.utum.inside.domain.UkMdbResultFile;
import com.utum.inside.domain.dto.MdbResultSyncRequest;
import com.utum.inside.service.IUkMdbResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * MDB成果数据控制器
 */
@RestController
@RequestMapping("/inside/mdbresult")
@RequiredArgsConstructor
public class UkMdbResultController extends BaseController {

    private final IUkMdbResultService ukMdbResultService;

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkMdbResultFile ukMdbResultFile,
                              @RequestParam(value = "pageNum", required = false) Integer pageNum,
                              @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        return ukMdbResultService.selectUkMdbResultFileList(ukMdbResultFile, pageNum, pageSize);
    }

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:sync:upload')")
    @Log(title = "成果数据", businessType = BusinessType.IMPORT)
    @ProjectDataWriteAuthScope
    @PostMapping("/sync/upload")
    public AjaxResult syncUpload(@RequestBody MdbResultSyncRequest request) throws Exception {
        return success(ukMdbResultService.syncUpload(request));
    }

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:remove')")
    @Log(title = "成果数据", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable("id") String id,
                             @RequestHeader(value = "Projectid", required = false) String projectId) throws Exception {
        return toAjax(ukMdbResultService.deleteSyncBatch(id, projectId));
    }

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:sync:download')")
    @GetMapping("/{id}/sync/export")
    public AjaxResult syncExport(@PathVariable("id") String id) throws Exception {
        return success(ukMdbResultService.exportSyncData(id));
    }

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:query')")
    @GetMapping("/{id}/viewer")
    public AjaxResult viewer(@PathVariable("id") String id) throws Exception {
        return success(ukMdbResultService.getViewer(id));
    }

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:query')")
    @GetMapping("/{id}/boreholes")
    public TableDataInfo boreholes(@PathVariable("id") String id,
                                   @RequestParam(value = "keyword", required = false) String keyword,
                                   @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                   @RequestParam(value = "pageSize", required = false) Integer pageSize) throws Exception {
        return ukMdbResultService.getBoreholePage(id, keyword, pageNum, pageSize);
    }

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:query')")
    @GetMapping("/{id}/boreholes/{boreholeCode}")
    public AjaxResult boreholeDetail(@PathVariable("id") String id,
                                     @PathVariable("boreholeCode") String boreholeCode) throws Exception {
        return success(ukMdbResultService.getBoreholeDetail(id, boreholeCode));
    }

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:query')")
    @GetMapping("/{id}/standard-layers")
    public AjaxResult standardLayers(@PathVariable("id") String id,
                                     @RequestParam(value = "keyword", required = false) String keyword,
                                     @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                     @RequestParam(value = "pageSize", required = false) Integer pageSize) throws Exception {
        return success(ukMdbResultService.getStandardLayers(id, keyword, pageNum, pageSize));
    }

    @PreAuthorize("@ss.hasPermi('inside:mdbresult:query')")
    @GetMapping("/{id}/boreholes/{boreholeCode}/table")
    public AjaxResult boreholeTable(@PathVariable("id") String id,
                                    @PathVariable("boreholeCode") String boreholeCode,
                                    @RequestParam("tableType") String tableType,
                                    @RequestParam(value = "testType", required = false) String testType,
                                    @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                    @RequestParam(value = "pageSize", required = false) Integer pageSize) throws Exception {
        return success(ukMdbResultService.getBoreholeTable(id, boreholeCode, tableType, testType, pageNum, pageSize));
    }
}
