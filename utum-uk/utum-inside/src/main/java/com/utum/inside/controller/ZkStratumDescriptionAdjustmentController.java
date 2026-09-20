package com.utum.inside.controller;


import com.utum.common.annotation.Log;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.page.TableDataInfo;
import com.utum.common.enums.BusinessType;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.inside.domain.ZkStratumDescriptionAdjustment;
import com.utum.inside.domain.dto.ZkStratumDescriptionAdjustmentQuery;
import com.utum.inside.service.ZkStratumDescriptionAdjustmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 地层描述Controller
 *
 * @author cq
 * @date 2024-04-22
 */
@RestController
@RequestMapping("/inside/description")
@RequiredArgsConstructor
public class ZkStratumDescriptionAdjustmentController extends BaseController {

    private final ZkStratumDescriptionAdjustmentService zkStratumDescriptionAdjustmentService;

    /**
     * 查询地层描述列表
     */
    @PreAuthorize("@ss.hasPermi('inside:description:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkStratumDescriptionAdjustmentQuery zkStratumDescriptionAdjustmentQuery) {
        startPage();
        List<ZkStratumDescriptionAdjustment> list = zkStratumDescriptionAdjustmentService.selectZkStratumDescriptionAdjustmentList(zkStratumDescriptionAdjustmentQuery);
        return getDataTable(list);
    }

    /**
     * 导出地层描述列表
     */
    @PreAuthorize("@ss.hasPermi('inside:description:export')")
    @Log(title = "地层描述调整", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkStratumDescriptionAdjustmentQuery zkStratumDescriptionAdjustmentQuery) {
        List<ZkStratumDescriptionAdjustment> list = zkStratumDescriptionAdjustmentService.selectZkStratumDescriptionAdjustmentList(zkStratumDescriptionAdjustmentQuery);
        ExcelUtil<ZkStratumDescriptionAdjustment> util = new ExcelUtil<>(ZkStratumDescriptionAdjustment.class);
        util.exportExcel(response, list, "地层描述数据");
    }

    /**
     * 获取地层描述详细信息
     */
    @PreAuthorize("@ss.hasPermi('inside:description:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(zkStratumDescriptionAdjustmentService.getById(id));
    }

    /**
     * 同步地层描述信息到外业地层表中
     */
    @PreAuthorize("@ss.hasPermi('inside:description:pull')")
    @Log(title = "地层描述调整", businessType = BusinessType.SYNCHRONIZE)
    @ProjectDataWriteAuthScope
    @GetMapping(value = "/pullStratum")
    public AjaxResult pullStratum(@RequestParam String id) {

        return success(zkStratumDescriptionAdjustmentService.pullStratum(id) ? "拉取成功" : "未拉取");
    }


    /**
     * 地层合并
     */
    @PreAuthorize("@ss.hasPermi('inside:description:merge')")
    @Log(title = "地层描述调整", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/merge")
    public AjaxResult merge(@RequestBody @Valid ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment) {
        return toAjax(zkStratumDescriptionAdjustmentService.mergeStratumDescription(zkStratumDescriptionAdjustment));
    }

    /**
     * 取消合并
     */
    @PreAuthorize("@ss.hasPermi('inside:description:merge')")
    @Log(title = "地层描述调整", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/cancelMerge")
    public AjaxResult cancelMerge(@RequestBody List<String> ids) {
        return toAjax(zkStratumDescriptionAdjustmentService.cancelMergeStratumDescription(ids));
    }

    /**
     * 拆分地层
     */
    @PreAuthorize("@ss.hasPermi('inside:description:split')")
    @Log(title = "地层描述调整", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/split")
    public AjaxResult split(@RequestBody ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment) {
        return toAjax(zkStratumDescriptionAdjustmentService.splitStratumDescription(zkStratumDescriptionAdjustment));
    }


    /**
     * 取消全部操作，恢复原始数据
     */
    @PreAuthorize("@ss.hasPermi('inside:description:recover')")
    @Log(title = "地层描述调整", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @GetMapping("/cancelAll")
    public AjaxResult cancelAll(@RequestParam String boreholeId ) {
        return zkStratumDescriptionAdjustmentService.cancelAllOperation(boreholeId);
    }

    /**
     * @return 影响行数
     * @Description: 修改地层描述 更新前进行校验 如果地层不是最后一层则不允许更新
     * @author cq
     * @date 2024/4/26
     */
    @PreAuthorize("@ss.hasPermi('inside:description:edit')")
    @Log(title = "地层描述调整", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult edit(@RequestBody ZkStratumDescriptionAdjustment zkStratumDescriptionAdjustment) {
        return toAjax(zkStratumDescriptionAdjustmentService.updateStratum(zkStratumDescriptionAdjustment));
    }


}
