package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkEndingInfo;
import com.utum.borehole.service.IZkEndingInfoService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 终孔记录Controller
 * 提供终孔记录的增删改查接口
 *
 * @author gjh
 * @date 2024-04-23
 */
@RestController
@RequestMapping("/ending-info")
public class ZkEndingInfoController extends BaseController
{
    @Autowired
    private IZkEndingInfoService zkEndingInfoService;

    /**
     * @Description 通过钻孔ID查询单条终孔记录
     * @param boreholeId 钻孔的唯一标识
     * @return 返回查找结果，若未找到返回错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:ending:list')")
    @GetMapping("/find")
    public AjaxResult getSingleByBoreholeId(@RequestParam String boreholeId) {
        ZkEndingInfo zkEndingInfo = zkEndingInfoService.findByBoreholeIdSingle(boreholeId);
        return zkEndingInfo != null ? AjaxResult.success(zkEndingInfo) : AjaxResult.success("未找到对应钻孔ID的终孔记录");
    }


    /**
     * @Description 添加终孔记录
     * @param zkEndingInfo 终孔记录的详细信息
     * @return 返回添加操作的结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:ending:add')")
    @Log(title = "终孔记录", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/add")
    public AjaxResult add(@Valid @RequestBody ZkEndingInfo zkEndingInfo) {
        boolean saved = zkEndingInfoService.add(zkEndingInfo);
        return saved ? AjaxResult.success() : AjaxResult.error("添加终孔记录失败，钻孔状态需进行中");
    }

    /**
     * @Description 删除终孔记录
     * @param id 终孔记录的唯一标识
     * @return 返回删除操作的结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:ending:remove')")
    @Log(title = "终孔记录", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult delete(@RequestParam String id) {
        boolean deleted = zkEndingInfoService.delete(id);
        return deleted ? AjaxResult.success() : AjaxResult.error("删除失败");
    }

    /**
     * @Description 更新终孔记录
     * @param zkEndingInfo 需要更新的终孔记录
     * @return 返回更新操作的结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:ending:update')")
    @Log(title = "终孔记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult update(@Valid @RequestBody ZkEndingInfo zkEndingInfo) {
        boolean updated = zkEndingInfoService.update(zkEndingInfo);
        return updated ? AjaxResult.success() : AjaxResult.error("更新失败");
    }
}
