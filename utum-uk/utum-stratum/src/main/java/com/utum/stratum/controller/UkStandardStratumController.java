package com.utum.stratum.controller;

import java.util.List;
import java.util.Random;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.core.domain.entity.SysUser;
import com.utum.stratum.domain.bo.CopyStandardStratumBo;
import com.utum.stratum.domain.bo.InsertUkStandardStratumBo;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.stratum.domain.UkStandardStratum;
import com.utum.stratum.service.IUkStandardStratumService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 标准地层Controller
 *
 * @author huangboran
 * @date 2024-04-28
 */
@RestController
@RequestMapping("/stratum/standardstratum")
public class UkStandardStratumController extends BaseController {
    @Autowired
    private IUkStandardStratumService ukStandardStratumService;

    /**
     * 查询标准地层列表
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkStandardStratum ukStandardStratum) {
        startPage();
        startOrderBy();
        List<UkStandardStratum> list = ukStandardStratumService.selectUkStandardStratumList(ukStandardStratum);
        return getDataTable(list);
    }

    /**
     * 导出标准地层列表
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:export')")
    @Log(title = "标准地层", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkStandardStratum ukStandardStratum) {
        List<UkStandardStratum> list = ukStandardStratumService.selectUkStandardStratumList(ukStandardStratum);
        ExcelUtil<UkStandardStratum> util = new ExcelUtil<UkStandardStratum>(UkStandardStratum.class);
        util.exportExcel(response, list, "标准地层数据");
    }

    /**
     * 获取标准地层详细信息
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(ukStandardStratumService.selectUkStandardStratumById(id));
    }

    /**
     * 新增标准地层
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:add')")
    @Log(title = "标准地层", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@RequestBody UkStandardStratum ukStandardStratum) {
        // 检查histogramColor是否为空
        if (ukStandardStratum.getHistogramColor() == null || ukStandardStratum.getHistogramColor().isEmpty()) {
            // 生成随机颜色
            String randomColor = "#" + Integer.toHexString(new Random().nextInt(0xffffff + 1));
            while (randomColor.length() < 7) {
                randomColor = "#" + Integer.toHexString(new Random().nextInt(0xffffff + 1));
            }
            ukStandardStratum.setHistogramColor(randomColor);
        }
        return toAjax(ukStandardStratumService.insertUkStandardStratum(ukStandardStratum));
    }

    /**
     * 修改标准地层
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:edit')")
    @Log(title = "标准地层", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult edit(@RequestBody UkStandardStratum ukStandardStratum) {
        return toAjax(ukStandardStratumService.updateUkStandardStratum(ukStandardStratum));
    }

    /**
     * 删除标准地层
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:remove')")
    @Log(title = "标准地层", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(ukStandardStratumService.deleteUkStandardStratumByIds(ids));
    }

    /**
     * 导出模板
     */
    @PostMapping("/importTemplate")
    @ProjectDataWriteAuthScope
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<UkStandardStratum> util = new ExcelUtil<UkStandardStratum>(UkStandardStratum.class);
        util.importTemplateExcel(response, "标准层模板");
    }

    @Log(title = "标准地层", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('stratum:stratum:import')")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport, String belongProjectId) throws Exception {
        ExcelUtil<UkStandardStratum> util = new ExcelUtil<UkStandardStratum>(UkStandardStratum.class);
        List<UkStandardStratum> ukStandardStrata = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = ukStandardStratumService.importStandardstratum(ukStandardStrata, updateSupport, belongProjectId, operName);
        return success(message);
    }


    /**
     * 迁移标准层
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:add')")
    @Log(title = "标准地层", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/copy")
    public AjaxResult copy(@Validated @RequestBody CopyStandardStratumBo copyDrillingRigBo) {
        return ukStandardStratumService.copyStandardStratum(copyDrillingRigBo);
    }

    /**
     * @Description: 根据地层编号模糊查询
     * @author cq
     * @date 2024/5/14
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:list')")
    @GetMapping("/listAllLikeLayerCode")
    public TableDataInfo listAllLikeLayerCode(UkStandardStratum ukStandardStratum, @RequestParam(required = false) String orderBy) {
        startPage();
        List<UkStandardStratum> list = ukStandardStratumService.listAllLikeLayerCode(ukStandardStratum, orderBy);
        return getDataTable(list);
    }


    /**
     * 插入标准地层
     */
    @PreAuthorize("@ss.hasPermi('stratum:stratum:add')")
    @Log(title = "标准地层", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/insert")
    public AjaxResult insert(@RequestBody InsertUkStandardStratumBo insertUkStandardStratumBo) {
        // 检查histogramColor是否为空
        if (insertUkStandardStratumBo.getHistogramColor() == null || insertUkStandardStratumBo.getHistogramColor().isEmpty()) {
            // 生成随机颜色
            String randomColor = "#" + Integer.toHexString(new Random().nextInt(0xffffff + 1));
            while (randomColor.length() < 7) {
                randomColor = "#" + Integer.toHexString(new Random().nextInt(0xffffff + 1));
            }
            insertUkStandardStratumBo.setHistogramColor(randomColor);
        }
        return toAjax(ukStandardStratumService.insertStandardStratum(insertUkStandardStratumBo));
    }


}
