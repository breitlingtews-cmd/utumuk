package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.dto.ZkOpenHoleQuery;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.exception.base.BaseException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkOpenHole;
import com.utum.borehole.service.IZkOpenHoleService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 钻孔开孔Controller
 *
 * @author cq
 * @date 2024-04-22
 */
@RestController
@RequestMapping("/borehole/hole")
@RequiredArgsConstructor
public class ZkOpenHoleController extends BaseController {

    private final IZkOpenHoleService zkOpenHoleService;

    /**
     * 查询钻孔开孔列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:hole:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkOpenHoleQuery zkOpenHoleQuery) {
        startPage();
        List<ZkOpenHole> list = zkOpenHoleService.selectZkOpenHoleList(zkOpenHoleQuery);
        return getDataTable(list);
    }

    /**
     * 导出钻孔开孔列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:hole:export')")
    @Log(title = "钻孔开孔", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkOpenHoleQuery zkOpenHoleQuery) {
        List<ZkOpenHole> list = zkOpenHoleService.selectZkOpenHoleList(zkOpenHoleQuery);
        ExcelUtil<ZkOpenHole> util = new ExcelUtil<>(ZkOpenHole.class);
        util.exportExcel(response, list, "钻孔开孔数据");
    }

    /**
     * 获取钻孔开孔详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:hole:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(zkOpenHoleService.getById(id));
    }

    /**
     * 根据钻孔id获取钻孔开孔详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:hole:query')")
    @GetMapping(value = "/getByBoreholeId")
    public AjaxResult getByBoreholeId(@RequestParam String boreholeId) {
        LambdaQueryWrapper<ZkOpenHole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkOpenHole::getBoreholeId, boreholeId);
        return success(zkOpenHoleService.getOne(queryWrapper));
    }

    /**
     * 新增钻孔开孔
     */
    @PreAuthorize("@ss.hasPermi('borehole:hole:add')")
    @Log(title = "钻孔开孔", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody @Valid ZkOpenHole zkOpenHole) {
        LambdaQueryWrapper<ZkOpenHole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkOpenHole::getBoreholeId, zkOpenHole.getBoreholeId());
        long count = zkOpenHoleService.count(queryWrapper);
        if (count > 0) {
            throw new BaseException("该钻孔已经开孔，请勿重复开孔");
        }
        return toAjax(zkOpenHoleService.saveOpenHole(zkOpenHole));
    }

    /**
     * 修改钻孔开孔
     */
    @PreAuthorize("@ss.hasPermi('borehole:hole:edit')")
    @Log(title = "钻孔开孔", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult edit(@RequestBody ZkOpenHole zkOpenHole) {
        return toAjax(zkOpenHoleService.updateById(zkOpenHole));
    }

    /**
     * 删除钻孔开孔
     */
    @PreAuthorize("@ss.hasPermi('borehole:hole:remove')")
    @Log(title = "钻孔开孔", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult remove(@RequestBody List<String> ids) {
        return toAjax(zkOpenHoleService.removeBatchByIds(ids));
    }
}
