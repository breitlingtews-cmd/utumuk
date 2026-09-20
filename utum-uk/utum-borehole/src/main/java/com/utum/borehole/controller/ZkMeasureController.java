package com.utum.borehole.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.domain.dto.ZkMeasureQuery;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.exception.base.BaseException;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkMeasure;
import com.utum.borehole.service.IZkMeasureService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 钻孔测量Controller
 *
 * @author cq
 * @date 2024-04-22
 */
@RestController
@RequestMapping("/borehole/measure")
@RequiredArgsConstructor
public class ZkMeasureController extends BaseController {

    private final IZkMeasureService zkMeasureService;

    /**
     * 查询钻孔测量列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkMeasureQuery zkMeasureQuery) {
        startPage();
        List<ZkMeasure> list = zkMeasureService.selectZkMeasureList(zkMeasureQuery);
        return getDataTable(list);
    }

    /**
     * 查询钻孔测量列表,根据钻孔编号模糊查询
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:list')")
    @GetMapping("/searchByBoreholeCode")
    public TableDataInfo searchByBoreholeCode(ZkMeasureQuery zkMeasureQuery) {
        startPage();
        List<ZkMeasure> list = zkMeasureService.searchZkMeasureListByBoreholeCode(zkMeasureQuery);
        return getDataTable(list);
    }

    /**
     * 导出钻孔测量列表
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:export')")
    @Log(title = "钻孔测量", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkMeasureQuery zkMeasureQuery) {
        List<ZkMeasure> list = zkMeasureService.selectZkMeasureList(zkMeasureQuery);
        ExcelUtil<ZkMeasure> util = new ExcelUtil<>(ZkMeasure.class);
        util.exportExcel(response, list, "钻孔测量数据");
    }

    /**
     * 获取钻孔测量详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(zkMeasureService.getById(id));
    }

    /**
     * 通过钻孔id获取钻孔测量详细信息
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:query')")
    @GetMapping("/getByBoreholeId")
    public AjaxResult getByBoreholeId(@RequestParam String boreholeId) {
        LambdaQueryWrapper<ZkMeasure> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ZkMeasure::getBoreholeId, boreholeId);
        return success(zkMeasureService.getOne(queryWrapper));
    }

    /**
     * 新增钻孔测量
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:add')")
    @Log(title = "钻孔测量", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody @Valid ZkMeasure zkMeasure) {
        return toAjax(zkMeasureService.saveMeasure(zkMeasure));
    }

    /**
     * 修改钻孔测量
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:edit')")
    @Log(title = "钻孔测量", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult edit(@RequestBody ZkMeasure zkMeasure) {
        return toAjax(zkMeasureService.updateZkMeasure(zkMeasure));
    }

    /**
     * 删除钻孔测量
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:remove')")
    @Log(title = "钻孔测量", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult remove(@RequestBody List<String> ids) {
        return toAjax(zkMeasureService.removeBatchByIds(ids));
    }

    /**
     * 导入钻孔测量
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:import')")
    @Log(title = "钻孔测量", businessType = BusinessType.IMPORT)
    @ProjectDataWriteAuthScope
    @PostMapping("/import")
    public AjaxResult importData(MultipartFile file, @RequestParam String projectId, @RequestParam Integer epsg) throws Exception {
        ExcelUtil<ZkMeasure> util = new ExcelUtil<>(ZkMeasure.class);
        List<ZkMeasure> zkMeasuresList = util.importExcel(file.getInputStream());
        String message = zkMeasureService.importZkMeasure(zkMeasuresList, projectId, epsg);
        return success(message);
    }

    /**
     * 下载钻孔测量模板
     */
    @PostMapping("/template")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<ZkMeasure> util = new ExcelUtil<>(ZkMeasure.class);
        util.importTemplateExcel(response, "钻孔测量数据");
    }

    /**
     * @param zkMeasureQuery zkMeasure
     * @return com.utum.common.core.domain.AjaxResult
     * @Description: 查询钻孔测量列表，需要计算出geom坐标
     * @author cq
     * @date 2024/5/16
     */
    @PreAuthorize("@ss.hasPermi('borehole:measure:list')")
    @GetMapping("/listWithGeom")
    public AjaxResult listWithGeom(ZkMeasureQuery zkMeasureQuery) {
        List<ZkMeasure> list;
        try {
            list = zkMeasureService.listWithGeom(zkMeasureQuery);
        } catch (Exception e) {
            logger.error("坐标转换异常", e);
            throw new BaseException("经纬度超出了有效范围，坐标转换失败");
        }
        list.forEach(item -> {
            if ("POINT(inf inf)".equals(item.getGeom())) {
                throw new BaseException("坐标系统不匹配,坐标转换失败，请检查原始数据的坐标系");
            }
        });
        return success(list);
    }

}
