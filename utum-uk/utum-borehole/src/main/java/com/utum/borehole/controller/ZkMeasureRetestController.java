package com.utum.borehole.controller;

import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.ZkMeasure;
import com.utum.borehole.domain.dto.ZkMeasureQuery;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkMeasureRetest;
import com.utum.borehole.service.IZkMeasureRetestService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 钻孔复测Controller
 * 
 * @author huangboran
 * @date 2024-12-16
 */
@RestController
@RequestMapping("/measure/retest")
public class ZkMeasureRetestController extends BaseController
{
    @Autowired
    private IZkMeasureRetestService zkMeasureRetestService;

    /**
     * 查询钻孔复测列表
     */
    @PreAuthorize("@ss.hasPermi('measure:retest:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkMeasureQuery zkMeasureQuery)
    {
        startPage();
        List<ZkMeasureRetest> list = zkMeasureRetestService.selectZkMeasureRetestList(zkMeasureQuery);
        return getDataTable(list);
    }

    /**
     * 导出钻孔复测列表
     */
    @PreAuthorize("@ss.hasPermi('measure:retest:export')")
    @Log(title = "钻孔复测", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkMeasureQuery zkMeasureQuery)
    {
        List<ZkMeasureRetest> list = zkMeasureRetestService.selectZkMeasureRetestList(zkMeasureQuery);
        ExcelUtil<ZkMeasureRetest> util = new ExcelUtil<ZkMeasureRetest>(ZkMeasureRetest.class);
        util.exportExcel(response, list, "钻孔复测数据");
    }

    @PreAuthorize("@ss.hasPermi('measure:retest:export')")
    @Log(title = "复测模版", businessType = BusinessType.EXPORT)
    @PostMapping("/template")
    public void template(HttpServletResponse response, ZkMeasureQuery zkMeasureQuery)
    {
        List<ZkMeasureRetest> list = new ArrayList<>();
        ExcelUtil<ZkMeasureRetest> util = new ExcelUtil<ZkMeasureRetest>(ZkMeasureRetest.class);
        util.exportExcel(response, list, "钻孔复测模版");
    }

    /**
     * 导入钻孔测量
     */
    @PreAuthorize("@ss.hasPermi('measure:retest:import')")
    @Log(title = "钻孔测量", businessType = BusinessType.IMPORT)
    @ProjectDataWriteAuthScope
    @PostMapping("/import")
    public AjaxResult importData(MultipartFile file, @RequestParam String projectId, @RequestParam Integer epsg) throws Exception {
        ExcelUtil<ZkMeasureRetest> util = new ExcelUtil<>(ZkMeasureRetest.class);
        List<ZkMeasureRetest> zkMeasuresList = util.importExcel(file.getInputStream());
        String message = zkMeasureRetestService.importZkMeasureRetest(zkMeasuresList, projectId, epsg);
        return AjaxResult.success(message);
    }


    /**
     * 获取钻孔复测详细信息
     */
    @PreAuthorize("@ss.hasPermi('measure:retest:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(zkMeasureRetestService.selectZkMeasureRetestById(id));
    }

    /**
     * 新增钻孔复测
     */
    @PreAuthorize("@ss.hasPermi('measure:retest:add')")
    @Log(title = "钻孔复测", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody ZkMeasureRetest zkMeasureRetest)
    {
        return toAjax(zkMeasureRetestService.insertZkMeasureRetest(zkMeasureRetest));
    }

    /**
     * 修改钻孔复测
     */
    @PreAuthorize("@ss.hasPermi('measure:retest:edit')")
    @Log(title = "钻孔复测", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PutMapping
    public AjaxResult edit(@RequestBody ZkMeasureRetest zkMeasureRetest)
    {
        return toAjax(zkMeasureRetestService.updateZkMeasureRetest(zkMeasureRetest));
    }

    /**
     * 删除钻孔复测
     */
    @PreAuthorize("@ss.hasPermi('measure:retest:remove')")
    @Log(title = "钻孔复测", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(zkMeasureRetestService.deleteZkMeasureRetestByIds(ids));
    }

    /**
     * 通过钻孔id获取钻孔复测详细信息
     */
    @PreAuthorize("@ss.hasPermi('measure:retest:query')")
    @GetMapping("/getByBoreholeId")
    public AjaxResult getByBoreholeId(@RequestParam String boreholeId) {
       return success(zkMeasureRetestService.selectZkMeasureRetestByBoreholeId(boreholeId));
    }
}
