package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.domain.dto.ZkSamplingQuery;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkSampling;
import com.utum.borehole.service.IZkSamplingService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 取样记录Controller
 *
 * @author cq
 * @date 2024-04-22
 */
@RestController
@RequestMapping("/borehole/sampling")
@RequiredArgsConstructor
public class ZkSamplingController extends BaseController {

    private final IZkSamplingService zkSamplingService;

    /**
     * 查询取样记录列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkSamplingQuery zkSamplingQuery) {
        startPage();
        List<ZkSampling> list = zkSamplingService.selectZkSamplingList(zkSamplingQuery);
        return getDataTable(list);
    }

    /**
     * 导出取样记录列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:export')")
    @Log(title = "取样记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkSamplingQuery zkSamplingQuery) {
        List<ZkSampling> list = zkSamplingService.selectZkSamplingList(zkSamplingQuery);
        ExcelUtil<ZkSampling> util = new ExcelUtil<>(ZkSampling.class);
        util.exportExcel(response, list, "取样记录数据");
    }

    /**
     * 获取取样记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(zkSamplingService.getById(id));
    }

    /**
     * 新增取样记录
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:add')")
    @Log(title = "取样记录", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody @Valid ZkSampling zkSampling) {
        return toAjax(zkSamplingService.saveSampling(zkSampling));
    }

    /**
     * 修改取样记录 校验修改后的是否重复 重复则不允许修改
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:edit')")
    @Log(title = "取样记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult edit(@RequestBody ZkSampling zkSampling) {
        return toAjax(zkSamplingService.updateAndVerify(zkSampling));
    }

    /**
     * 删除取样记录
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:remove')")
    @Log(title = "取样记录", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult remove(@RequestBody List<String> ids) {
        return toAjax(zkSamplingService.removeBatchByIds(ids));
    }

    /**
     * @param zkSampling 取样记录
     * @return 匹配到的地层
     * @Description: 根据取样的顶深和底深匹配地层描述
     * @author cq
     * @date 2024/4/26
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:query')")
    @PostMapping(value = "/matchStratum")
    public AjaxResult matchStratum(@RequestBody ZkSampling zkSampling) {
        ZkStratumDescription zkStratumDescription = zkSamplingService.matchStratum(zkSampling);
        if (zkStratumDescription == null) {
            return error("未匹配到地层");
        }
        return success(zkStratumDescription);
    }

    /**
     * 获取项目内每种取样类型的取样条数
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:query')")
    @GetMapping(value = "/getSamplingWithType")
    public AjaxResult getSamplingWithType(@RequestParam String projectId, @RequestParam(required = false) String groupBy) {
        return success(zkSamplingService.getSamplingWithType(projectId, groupBy));
    }

    /**
     * 根据二维码获取取样信息，关联钻孔设计表
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:query')")
    @GetMapping(value = "/getByCode")
    public AjaxResult getInfoByQrCode(@RequestParam String belongProjectId, @RequestParam String code) {
        // 使用自定义SQL查询，关联ZkDesign表，确保boreholeId对应ZkDesign的id，且belongProjectId对应ZkDesign的belongProjectId
        ZkSampling sampling = zkSamplingService.getOne(new LambdaQueryWrapper<ZkSampling>()
                .eq(ZkSampling::getSampleRqCode, code)
                .inSql(ZkSampling::getBoreholeId, "SELECT id FROM zk_design WHERE belong_project_id = '" + belongProjectId + "'"));
        
        if (sampling == null) {
            return error("未找到项目匹配的取样信息");
        }
        return success(sampling);
    }

    /**
     * 查询自动生成对应类型的采样编号
     */
    @PreAuthorize("@ss.hasPermi('borehole:sampling:query')")
    @GetMapping("/nextSamplingCode")
    public AjaxResult getNextSamplingCode(ZkSamplingQuery zkSamplingQuery) {
        String code =  zkSamplingService.getNextSamplingCode(zkSamplingQuery);
        return AjaxResult.success().put("samplingCode",code);
    }
}
