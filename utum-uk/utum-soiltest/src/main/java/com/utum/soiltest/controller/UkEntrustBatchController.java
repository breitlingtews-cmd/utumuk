package com.utum.soiltest.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.soiltest.domain.vo.UkEntrustBatchVo;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.soiltest.domain.UkEntrustBatch;
import com.utum.soiltest.service.IUkEntrustBatchService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 委托批次管理Controller
 * 
 * @author huangboran
 * @date 2024-08-22
 */
@RestController
@RequestMapping("/soil-test/batch")
public class UkEntrustBatchController extends BaseController
{
    @Autowired
    private IUkEntrustBatchService ukEntrustBatchService;

    /**
     * 查询委托批次管理列表
     */
//    @PreAuthorize("@ss.hasPermi('soiltest:batch:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkEntrustBatch ukEntrustBatch)
    {
        startPage();
        List<UkEntrustBatchVo> list = ukEntrustBatchService.selectUkEntrustBatchList(ukEntrustBatch);
        return getDataTable(list);
    }

    /**
     * 导出委托批次管理列表
     */
//    @PreAuthorize("@ss.hasPermi('soiltest:batch:export')")
    @Log(title = "委托批次管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkEntrustBatch ukEntrustBatch)
    {
        List<UkEntrustBatchVo> list = ukEntrustBatchService.selectUkEntrustBatchList(ukEntrustBatch);
        ExcelUtil<UkEntrustBatchVo> util = new ExcelUtil<UkEntrustBatchVo>(UkEntrustBatchVo.class);
        util.exportExcel(response, list, "委托批次管理数据");
    }

    /**
     * 获取委托批次管理详细信息
     */
//    @PreAuthorize("@ss.hasPermi('soiltest:batch:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukEntrustBatchService.selectUkEntrustBatchById(id));
    }


    /**
     * 新增委托批次管理
     */
//    @PreAuthorize("@ss.hasPermi('soiltest:batch:add')")
    @Log(title = "委托批次管理", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping
    public AjaxResult add(@Validated @RequestBody UkEntrustBatch ukEntrustBatch)
    {
        return ukEntrustBatchService.insertUkEntrustBatch(ukEntrustBatch);
    }

    /**
     * 修改委托批次管理
     */
//    @PreAuthorize("@ss.hasPermi('soiltest:batch:edit')")
    @Log(title = "委托批次管理", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody UkEntrustBatch ukEntrustBatch)
    {
        return ukEntrustBatchService.updateUkEntrustBatch(ukEntrustBatch);
    }

    /**
     * 删除委托批次管理
     */
//    @PreAuthorize("@ss.hasPermi('soiltest:batch:remove')")
    @Log(title = "委托批次管理", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return ukEntrustBatchService.deleteUkEntrustBatchByIds(ids);
    }

    /**
     * 自动生成下一次试验批批号信息
     */
    @GetMapping(value = "/getNextTestBatchInfo")
    public AjaxResult getNextTestBatchInfo(UkEntrustBatch ukEntrustBatch)
    {
        return success(ukEntrustBatchService.getNextTestBatchInfo(ukEntrustBatch));
    }

    /**
     * 根据 zk_sampling.id 查询关联的委托批次列表（无委托场景）
     */
    @GetMapping("/listBySamplingId")
    public TableDataInfo listBySamplingId(@org.springframework.web.bind.annotation.RequestParam("samplingId") String samplingId) {
        startPage();
        List<UkEntrustBatchVo> list = ukEntrustBatchService.selectListBySamplingId(samplingId);
        return getDataTable(list);
    }
}
