package com.utum.soiltest.controller;

import com.utum.common.annotation.Log;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.core.page.TableDataInfo;
import com.utum.common.enums.BusinessType;
import com.utum.soiltest.domain.ZkTemporarySampling;
import com.utum.soiltest.service.IZkTemporarySamplingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/soil-test/temporary-sampling")
@RequiredArgsConstructor
public class ZkTemporarySamplingController extends BaseController {
    private final IZkTemporarySamplingService temporarySamplingService;

    @GetMapping("/list")
    public TableDataInfo list(ZkTemporarySampling query) {
        startPage();
        List<ZkTemporarySampling> list = temporarySamplingService.list(query);
        return getDataTable(list);
    }

    @GetMapping("/pending-count")
    public AjaxResult pendingCount(@RequestParam String projectId) {
        return success(temporarySamplingService.pendingCount(projectId));
    }

    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable String id) {
        return success(temporarySamplingService.getById(id));
    }

    @Log(title = "临时取样", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult create(@RequestBody ZkTemporarySampling sampling) {
        return AjaxResult.success("临时取样创建成功", temporarySamplingService.create(sampling));
    }

    @Log(title = "临时取样", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PutMapping
    public AjaxResult update(@RequestBody ZkTemporarySampling sampling) {
        return AjaxResult.success("保存成功", temporarySamplingService.update(sampling));
    }

    @Log(title = "临时取样作废", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/{id}/void")
    public AjaxResult voidSampling(@PathVariable String id, @RequestParam Integer version) {
        temporarySamplingService.voidSampling(id, version);
        return success("作废成功");
    }

    @Log(title = "临时取样恢复", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/{id}/restore")
    public AjaxResult restore(@PathVariable String id, @RequestParam Integer version) {
        temporarySamplingService.restore(id, version);
        return success("恢复成功");
    }

    @Log(title = "临时取样", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable String id, @RequestParam Integer version) {
        temporarySamplingService.delete(id, version);
        return success("删除成功");
    }

    @Log(title = "临时取样转正式", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/{id}/convert")
    public AjaxResult convert(@PathVariable String id, @RequestBody ZkTemporarySampling sampling) {
        return AjaxResult.success("已转为正式取样", temporarySamplingService.convert(id, sampling));
    }
}
