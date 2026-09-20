package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.dto.ZkStratumDescriptionQuery;
import com.utum.borehole.domain.vo.ZkStratumDescriptionSpilt;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.exception.base.BaseException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkStratumDescription;
import com.utum.borehole.service.IZkStratumDescriptionService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 地层描述Controller
 *
 * @author cq
 * @date 2024-04-22
 */
@RestController
@RequestMapping("/borehole/description")
@RequiredArgsConstructor
public class ZkStratumDescriptionController extends BaseController {

    private final IZkStratumDescriptionService zkStratumDescriptionService;

    /**
     * 查询地层描述列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkStratumDescriptionQuery zkStratumDescriptionQuery) {
        startPage();
        List<ZkStratumDescription> list = zkStratumDescriptionService.selectZkStratumDescriptionList(zkStratumDescriptionQuery);
        return getDataTable(list);
    }

    /**
     * 导出地层描述列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:export')")
    @Log(title = "地层描述", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkStratumDescriptionQuery zkStratumDescriptionQuery) {
        List<ZkStratumDescription> list = zkStratumDescriptionService.selectZkStratumDescriptionList(zkStratumDescriptionQuery);
        ExcelUtil<ZkStratumDescription> util = new ExcelUtil<>(ZkStratumDescription.class);
        util.exportExcel(response, list, "地层描述数据");
    }

    /**
     * 获取地层描述详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(zkStratumDescriptionService.getById(id));
    }

    /**
     * 新增地层描述
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:add')")
    @Log(title = "地层描述", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody @Valid ZkStratumDescription zkStratumDescription) {
        return toAjax(zkStratumDescriptionService.saveStratumDescription(zkStratumDescription));
    }

    /**
     * @param zkStratumDescription 地层描述
     * @return 影响行数
     * @Description: 修改地层描述 更新前进行校验 如果地层不是最后一层则不允许更新
     * @author cq
     * @date 2024/4/26
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:edit')")
    @Log(title = "地层描述", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult edit(@RequestBody ZkStratumDescription zkStratumDescription) {
        return toAjax(zkStratumDescriptionService.updateStratum(zkStratumDescription));
    }

    /**
     * 删除地层描述 删除前检查是否包含中间地层
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:remove')")
    @Log(title = "地层描述", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult remove(@RequestBody List<String> ids) {
        if(ids.size() == 1 ){
            return zkStratumDescriptionService.removeWithMerge(ids.get(0));
        } else {
            ids.forEach(id -> {
                // 查询删除的地层中是否包含中间地层 如果包含则抛出异常
                ZkStratumDescription zkStratumDescription = zkStratumDescriptionService.getById(id);
                LambdaQueryWrapper<ZkStratumDescription> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(ZkStratumDescription::getBoreholeId, zkStratumDescription.getBoreholeId());
                queryWrapper.gt(ZkStratumDescription::getStratumBottomDepth, zkStratumDescription.getStratumBottomDepth());
                List<ZkStratumDescription> list = zkStratumDescriptionService.list(queryWrapper);
                if (!list.isEmpty()) {
                    throw new BaseException("无法删除中间地层");
                }
            });
            return toAjax(zkStratumDescriptionService.removeBatchByIds(ids));
        }

    }

    /**
     * 获取最后一层地层描述的底层深度
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:query')")
    @GetMapping(value = "/getLatestBottomDepth")
    public AjaxResult getLatestBottomDepth(@RequestParam String boreholeId) {
        Double bottomDepth = zkStratumDescriptionService.getLatestBottomDepth(boreholeId);
        return success(bottomDepth);
    }

    /**
     * 插入地层描述
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:add')")
//    @Log(title = "地层描述", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping(value = "/insert")
    public AjaxResult insert(@RequestBody @Valid ZkStratumDescription zkStratumDescription) {
        boolean flag = zkStratumDescriptionService.insert(zkStratumDescription);
        return toAjax(flag);
    }

    /**
     * 拆分地层描述
     */
    @PreAuthorize("@ss.hasPermi('borehole:description:add')")
//    @Log(title = "地层描述", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping(value = "/spilt")
    public AjaxResult spilt(@RequestBody @Valid ZkStratumDescriptionSpilt zkStratumDescription) {
        return zkStratumDescriptionService.spilt(zkStratumDescription);
    }

}
