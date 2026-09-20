package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.utum.borehole.domain.dto.ZkInsituTestQuery;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.service.IZkInsituTestService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 原位实验Controller
 *
 * @author cq
 * @date 2024-04-22
 */
@RestController
@RequestMapping("/borehole/test")
@RequiredArgsConstructor
public class ZkInsituTestController extends BaseController {

    private final IZkInsituTestService zkInsituTestService;

    /**
     * 查询原位实验列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:test:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkInsituTestQuery zkInsituTestQuery) {
        startPage();
        List<ZkInsituTest> list = zkInsituTestService.selectZkInsituTestList(zkInsituTestQuery);
        return getDataTable(list);
    }

    /**
     * 导出原位实验列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:test:export')")
    @Log(title = "原位实验", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkInsituTestQuery zkInsituTestQuery) {
        List<ZkInsituTest> list = zkInsituTestService.selectZkInsituTestList(zkInsituTestQuery);
        ExcelUtil<ZkInsituTest> util = new ExcelUtil<>(ZkInsituTest.class);
        util.exportExcel(response, list, "原位实验数据");
    }

    /**
     * 获取原位实验详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:test:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(zkInsituTestService.getById(id));
    }

    /**
     * 新增原位实验 需要进行校验
     */
    @PreAuthorize("@ss.hasPermi('borehole:test:add')")
    @Log(title = "原位实验", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody @Valid ZkInsituTest zkInsituTest) {
        return toAjax(zkInsituTestService.saveInsituTest(zkInsituTest));
    }

    /**
     * 修改原位实验 修改前先校验 试验范围不可相互包含
     */
    @PreAuthorize("@ss.hasPermi('borehole:test:edit')")
    @Log(title = "原位实验", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult edit(@RequestBody ZkInsituTest zkInsituTest) {
        return toAjax(zkInsituTestService.updateAndVerify(zkInsituTest));
    }

    /**
     * 删除原位实验
     */
    @PreAuthorize("@ss.hasPermi('borehole:test:remove')")
    @Log(title = "原位实验", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult remove(@RequestBody List<String> ids) {
        return toAjax(zkInsituTestService.removeBatchByIds(ids));
    }

    /**
     * 获取项目内每种原位试验的数量
     */
    @PreAuthorize("@ss.hasPermi('borehole:test:query')")
    @GetMapping(value = "/getTestWithType")
    public AjaxResult getTestWithType(@RequestParam String projectId, @RequestParam(required = false) String groupBy) {
        return success(zkInsituTestService.getTestWithType(projectId, groupBy));
    }
}
