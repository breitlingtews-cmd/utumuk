package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkWaterLevel;
import com.utum.borehole.service.IZkWaterLevelService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 地下水记录Controller
 * 
 * @author gjh
 * @date 2024-04-23
 */
@RestController
@RequestMapping("/ground-water")
public class ZkWaterLevelController extends BaseController
{
    @Autowired
    private IZkWaterLevelService zkWaterLevelService;

    /**
     * @Description 根据钻孔ID获取水位记录
     * @param boreholeId 钻孔ID
     * @return 返回相应的水位记录信息或错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:water:list')")
    @GetMapping("/find")
    public AjaxResult getByBoreholeId(@RequestParam String boreholeId) {
        List<ZkWaterLevel> zkWaterLevel = zkWaterLevelService.selectZkWaterLevelByBoreholeId(boreholeId);
        return zkWaterLevel != null ? AjaxResult.success(zkWaterLevel) : AjaxResult.error("未找到指定钻孔的水位记录。");
    }

    /**
     * @Description 添加水位记录
     * @param zkWaterLevel 水位记录数据
     * @return 返回添加结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:water:add')")
    @Log(title = "水位记录", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ZkWaterLevel zkWaterLevel) {
        boolean saved = zkWaterLevelService.insertZkWaterLevel(zkWaterLevel);
        return saved ? AjaxResult.success() : AjaxResult.error("添加水位记录失败，钻孔状态需进行中");
    }

    /**
     * @Description 更新水位记录
     * @param zkWaterLevel 水位记录数据
     * @return 返回更新结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:water:update')")
    @Log(title = "水位记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult update(@RequestBody ZkWaterLevel zkWaterLevel) {
        boolean updated = zkWaterLevelService.updateZkWaterLevel(zkWaterLevel);
        return updated ? AjaxResult.success() : AjaxResult.error("更新水位记录失败。");
    }

    /**
     * @Description 根据ID删除水位记录
     * @param id 数据ID
     * @return 返回删除结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:water:remove')")
    @Log(title = "水位记录", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult delete(@RequestParam String id) {
        boolean deleted = zkWaterLevelService.deleteZkWaterLevelById(id);
        return deleted ? AjaxResult.success() : AjaxResult.error("删除水位记录失败。");
    }
}
