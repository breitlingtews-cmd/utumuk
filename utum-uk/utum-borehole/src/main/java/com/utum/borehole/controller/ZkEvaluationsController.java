package com.utum.borehole.controller;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkEvaluations;
import com.utum.borehole.service.IZkEvaluationsService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 钻孔评定Controller
 * 
 * @author gjh
 * @date 2024-04-23
 */
@RestController
@RequestMapping("/borehole-evaluate")
public class ZkEvaluationsController extends BaseController
{
    @Autowired
    private IZkEvaluationsService zkEvaluationsService;

    /**
    * @Description  根据钻孔ID获取评定信息
    * @param boreholeId 钻孔ID
    * @return 返回相应的评定信息或错误信息
    * @Author gjh
    * @Date 2024/4/24
    */
    @PreAuthorize("@ss.hasPermi('borehole:evaluate:list')")
    @GetMapping("/{boreholeId}")
    public AjaxResult getEvaluationByBoreholeId(@PathVariable String boreholeId) {
        ZkEvaluations zkEvaluations = zkEvaluationsService.selectZkEvaluationsByBoreholeId(boreholeId);
        return zkEvaluations != null ? AjaxResult.success(zkEvaluations) : AjaxResult.error("未找到指定钻孔的评定信息。");
    }

    /**
     * @Description 添加钻孔评定记录
     * @param zkEvaluations 钻孔评定信息
     * @return 返回添加结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:evaluate:add')")
    @Log(title = "钻孔设计", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ZkEvaluations zkEvaluations) {
        boolean saved = zkEvaluationsService.insertZkEvaluations(zkEvaluations);
        return saved ? AjaxResult.success() : AjaxResult.error("添加钻孔评定记录失败。");
    }

    /**
     * @Description 更新钻孔评定记录
     * @param zkEvaluations 钻孔评定信息
     * @return 返回更新结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:evaluate:update')")
    @Log(title = "钻孔设计", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/update")
    public AjaxResult update(@RequestBody ZkEvaluations zkEvaluations) {
        boolean updated = zkEvaluationsService.updateZkEvaluations(zkEvaluations);
        return updated ? AjaxResult.success() : AjaxResult.error("更新钻孔评定记录失败。");
    }

    /**
     * @Description 删除钻孔评定记录
     * @param id 钻孔评定记录ID
     * @return 返回删除结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:evaluate:remove')")
    @Log(title = "钻孔评定", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult delete(@RequestParam String id) {
        boolean deleted = zkEvaluationsService.deleteZkEvaluationsById(id);
        return deleted ? AjaxResult.success() : AjaxResult.error("删除钻孔评定记录失败。");
    }

    /**
    * @Description  通过项目ID获取pdf文件
    * @param id 项目ID
    * @return pdf的文件
    * @Author gjh
    * @Date 2024/4/29
    */
    @PreAuthorize("@ss.hasPermi('borehole:evaluate:list')")
    @Log(title = "钻孔评定", businessType = BusinessType.EXPORT)
    @GetMapping("/download/{id}")
    public ResponseEntity<InputStreamResource> downloadPdf(@PathVariable String id) {
        try {
            ByteArrayOutputStream baos = zkEvaluationsService.generatePdf(id);
            ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(new InputStreamResource(bais));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}


