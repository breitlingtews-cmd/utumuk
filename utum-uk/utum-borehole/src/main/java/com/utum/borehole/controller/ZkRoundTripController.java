package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.utum.borehole.domain.ZkRoundTripImage;
import com.utum.borehole.domain.dto.ZkRoundTripQuery;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkRoundTrip;
import com.utum.borehole.service.IZkRoundTripService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 回次记录Controller
 *
 * @author cq
 * @date 2024-04-22
 */
@RestController
@RequestMapping("/borehole/trip")
@RequiredArgsConstructor
public class ZkRoundTripController extends BaseController {

    private final IZkRoundTripService zkRoundTripService;

    /**
     * 查询回次记录列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkRoundTripQuery zkRoundTripQuery) {
        startPage();
        List<ZkRoundTrip> list = zkRoundTripService.selectZkRoundTripList(zkRoundTripQuery);
        return getDataTable(list);
    }

    /**
     * 导出回次记录列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:export')")
    @Log(title = "回次记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkRoundTripQuery zkRoundTripQuery) {
        List<ZkRoundTrip> list = zkRoundTripService.selectZkRoundTripList(zkRoundTripQuery);
        ExcelUtil<ZkRoundTrip> util = new ExcelUtil<>(ZkRoundTrip.class);
        util.exportExcel(response, list, "回次记录数据");
    }

    /**
     * 获取回次记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(zkRoundTripService.getById(id));
    }

    /**
     * 新增回次记录
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:add')")
    @Log(title = "回次记录", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody @Valid ZkRoundTrip zkRoundTrip) {
        return toAjax(zkRoundTripService.saveRoundTrip(zkRoundTrip));
    }

    /**
     * @param zkRoundTrip 回次记录
     * @return 修改结果
     * @Description: 修改回次记录 修改前需要进行校验
     * @author cq
     * @date 2024/4/28
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:edit')")
    @Log(title = "回次记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult edit(@RequestBody ZkRoundTrip zkRoundTrip) {
        return toAjax(zkRoundTripService.updateAndVerify(zkRoundTrip));
    }

    /**
     * 删除回次记录
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:remove')")
    @Log(title = "回次记录", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult remove(@RequestBody List<String> ids) {
        return toAjax(zkRoundTripService.removeBatchByIds(ids));
    }

    /**
     * 获取钻孔最后一次回次记录的深度
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:query')")
    @GetMapping("/getLatestEndDepth")
    public AjaxResult getLatestEndDepth(ZkRoundTripQuery zkRoundTripQuery) {
        return success(zkRoundTripService.getEndDepth(zkRoundTripQuery));
    }

    /**
     * @param boreholeId 钻孔id
     * @return 回次记录
     * @Description: 获取钻孔最后一条回次记录数据
     * @author cq
     * @date 2024/4/25
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:query')")
    @GetMapping("/getLatestRoundTrip")
    public AjaxResult getLatestRoundTrip(@RequestParam String boreholeId) {
        ZkRoundTrip zkRoundTrip = zkRoundTripService.getLatestRoundTrip(boreholeId);
        return success(zkRoundTrip);
    }

    /**
     * @param boreholeId 钻孔id
     * @return 机台高度
     * @Description: 获取钻孔开孔所使用的钻机的机台高度
     * @author cq
     * @date 2024/4/25
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:query')")
    @GetMapping("/getDrillingRigHeight")
    public AjaxResult getDrillingRigHeight(@RequestParam String boreholeId) {
        Double drillingRigHeight = zkRoundTripService.getDrillingRigHeight(boreholeId);
        return success(drillingRigHeight);
    }

    /**
     * 查询回次记录列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:list')")
    @GetMapping("/image/list")
    public TableDataInfo ImageList(ZkRoundTripQuery zkRoundTripQuery) {
        startPage();
        List<ZkRoundTripImage> list = zkRoundTripService.selectZkRoundTripImageList(zkRoundTripQuery);
        return getDataTable(list);
    }

    /**
     * 新增回次记录
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:add')")
    @Log(title = "回次记录", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/image")
    public AjaxResult ImageAdd(@RequestBody @Valid ZkRoundTripImage zkRoundTripImage) {
        return toAjax(zkRoundTripService.saveRoundTripImage(zkRoundTripImage));
    }

    /**
     * @param zkRoundTripImage 回次记录图片
     * @return 修改结果
     * @Description: 修改回次记录 修改前需要进行校验
     * @author cq
     * @date 2024/4/28
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:edit')")
    @Log(title = "回次记录", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/image/update")
    public AjaxResult ImageEdit(@RequestBody ZkRoundTripImage zkRoundTripImage) {
        return toAjax(zkRoundTripService.updateZkRoundTripImage(zkRoundTripImage));
    }

    /**
     * 删除回次记录
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:remove')")
    @Log(title = "回次记录", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/image/delete")
    public AjaxResult ImageRemove(@RequestBody List<String> ids) {
        return toAjax(zkRoundTripService.removeZkRoundTripImageByIds(ids));
    }

    /**
     * 获取回次记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:trip:query')")
    @GetMapping(value = "/image/{id}")
    public AjaxResult getInfoImage(@PathVariable("id") String id) {
        return success(zkRoundTripService.getZkRoundTripImageById(id));
    }

}
