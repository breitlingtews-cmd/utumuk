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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.utum.common.config.CropWeixinConfig;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.soiltest.domain.GeoResultApproval;
import com.utum.soiltest.service.IGeoResultApprovalService;
import com.utum.soiltest.service.impl.CurvePdfSignService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 成果审批流程Controller
 * 
 * @author utum
 * @date 2026-01-13
 */
@RestController
@RequestMapping("/soil-test/result-approval")
public class GeoResultApprovalController extends BaseController {
    
    @Autowired
    private IGeoResultApprovalService geoResultApprovalService;

    @Autowired
    private CurvePdfSignService curvePdfSignService;

    @Autowired
    private CropWeixinConfig cropWeixinConfig;

    /**
     * 查询成果审批流程列表
     */
    @GetMapping("/list")
    public TableDataInfo list(GeoResultApproval geoResultApproval) {
        startPage();
        List<GeoResultApproval> list = geoResultApprovalService.selectGeoResultApprovalList(geoResultApproval);
        return getDataTable(list);
    }

    /**
     * 导出成果审批流程列表
     */
    @Log(title = "成果审批流程", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GeoResultApproval geoResultApproval) {
        List<GeoResultApproval> list = geoResultApprovalService.selectGeoResultApprovalList(geoResultApproval);
        ExcelUtil<GeoResultApproval> util = new ExcelUtil<GeoResultApproval>(GeoResultApproval.class);
        util.exportExcel(response, list, "成果审批流程数据");
    }

    /**
     * 获取成果审批流程详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(geoResultApprovalService.selectGeoResultApprovalById(id));
    }

    /**
     * 根据项目ID获取成果审批流程
     */
    @GetMapping(value = "/project/{projectId}")
    public AjaxResult getByProjectId(@PathVariable("projectId") String projectId) {
        return success(geoResultApprovalService.selectByProjectId(projectId));
    }

    /**
     * 根据业务ID获取成果审批流程
     */
    @GetMapping(value = "/business/{businessId}")
    public AjaxResult getByBusinessId(@PathVariable("businessId") String businessId) {
        return success(geoResultApprovalService.selectByBusinessId(businessId));
    }

    /**
     * 将成果文件按打印配置导出签章PDF
     */
    @GetMapping("/export-pdf")
    public AjaxResult exportPdf(@RequestParam("approvalId") String approvalId,
                                @RequestParam("businessType") String businessType,
                                @RequestParam(value = "zkCode", required = false) String zkCode,
                                @RequestParam(value = "sampCode", required = false) String sampCode) {
        try {
            String pdfPath = geoResultApprovalService.exportResultPdf(approvalId, businessType, zkCode, sampCode);
            AjaxResult result = AjaxResult.success("PDF导出成功", pdfPath);
            if (businessType != null && ("6".equals(businessType.trim()) || "7".equals(businessType.trim()))) {
                String warning = curvePdfSignService.consumeLastWarning();
                if (warning != null && !warning.trim().isEmpty()) {
                    result.put("warning", warning);
                }
            }
            return result;
        } catch (Exception e) {
            return AjaxResult.error("PDF导出失败: " + e.getMessage());
        }
    }

    /**
     * 批量下载全部原始Excel成果文件
     */
    @GetMapping("/download-all-excel")
    public void downloadAllExcel(@RequestParam("approvalId") String approvalId,
                                 HttpServletResponse response) {
        geoResultApprovalService.downloadAllResultExcel(approvalId, response);
    }

    /**
     * 批量下载全部签章PDF成果文件
     */
    @GetMapping("/download-all-pdf")
    public void downloadAllPdf(@RequestParam("approvalId") String approvalId,
                               HttpServletResponse response) {
        geoResultApprovalService.downloadAllResultPdf(approvalId, response);
    }

    /**
     * 新增成果审批流程
     */
    @Log(title = "成果审批流程", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody GeoResultApproval geoResultApproval) {
        geoResultApproval.setSubmitTime(new java.util.Date());
        return toAjax(geoResultApprovalService.insertGeoResultApproval(geoResultApproval));
    }

    /**
     * 修改成果审批流程
     */
    @Log(title = "成果审批流程", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody GeoResultApproval geoResultApproval) {
        return toAjax(geoResultApprovalService.updateGeoResultApproval(geoResultApproval));
    }

    /**
     * 删除成果审批流程
     */
    @Log(title = "成果审批流程", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(geoResultApprovalService.deleteGeoResultApprovalByIds(ids));
    }
}
