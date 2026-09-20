package com.utum.soiltest.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.borehole.domain.vo.Ids;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import com.utum.common.utils.SecurityUtils;
import com.utum.soiltest.domain.ZkEntrustSamping;
import com.utum.soiltest.domain.vo.BatchEntrustSampingVo;
import com.utum.soiltest.domain.vo.SamplingOptionVo;
import com.utum.soiltest.domain.vo.ZkEntrustSampingQuery;
import com.utum.soiltest.service.IZkEntrustSampingService;
import org.aspectj.weaver.loadtime.Aj;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;
import com.utum.common.utils.DateUtils;

/**
 * 【请填写功能名称】Controller
 *
 * @author huangboran
 * @date 2024-06-14
 */
@RestController
@RequestMapping("/soil-test/entrust-samping")
public class ZkEntrustSampingController extends BaseController {
    @Autowired
    private IZkEntrustSampingService zkEntrustSampingService;

    /**
     * 查询【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:list')")
    @GetMapping("/list")
    public TableDataInfo list(ZkEntrustSamping zkEntrustSamping) {
        startPage();
        startOrderBy();
        List<ZkEntrustSamping> list = zkEntrustSampingService.selectZkEntrustSampingList(zkEntrustSamping);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:export')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ZkEntrustSamping zkEntrustSamping) {
        List<ZkEntrustSamping> list = zkEntrustSampingService.selectZkEntrustSampingList(zkEntrustSamping);
        ExcelUtil<ZkEntrustSamping> util = new ExcelUtil<ZkEntrustSamping>(ZkEntrustSamping.class);
        util.exportExcel(response, list, "【请填写功能名称】数据");
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(zkEntrustSampingService.selectZkEntrustSampingById(id));
    }


    /**
     * 新增【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:add')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ZkEntrustSamping zkEntrustSamping) {
        return toAjax(zkEntrustSampingService.insertZkEntrustSamping(zkEntrustSamping));
    }


    /**
     * 新增【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:add')")
    @Log(title = "批量插入", businessType = BusinessType.INSERT)
    @ProjectDataWriteAuthScope
    @PostMapping("/save-batch")
    public AjaxResult saveBatch(@RequestBody BatchEntrustSampingVo zkEntrustSampings) {
        return zkEntrustSampingService.saveBatch(zkEntrustSampings);
    }

    /**
     * 修改【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:edit')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody ZkEntrustSamping zkEntrustSamping) {
        return toAjax(zkEntrustSampingService.updateZkEntrustSamping(zkEntrustSamping));
    }

    /**
     * 删除【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult remove(@RequestBody Ids ids) {
        return toAjax(zkEntrustSampingService.deleteZkEntrustSampingByIds(ids.getIds()));
    }


    //    @PreAuthorize("@ss.hasPermi('system:samping:add')")
    @PostMapping("/getEntrustSamplingByOptions")
    public AjaxResult getEntrustSamplingByOptions(@RequestBody SamplingOptionVo samplingOptionVo) {
        return success(zkEntrustSampingService.getEntrustSamplingByOptions(samplingOptionVo.getOptions()));
    }


    /**
     * 查询【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:list')")
    @GetMapping("/listByProjectId")
    public TableDataInfo listByProjectId(ZkEntrustSampingQuery zkEntrustSampingQuery) {
        startPage();
        List<ZkEntrustSamping> list = zkEntrustSampingService.selectZkEntrustSampingListByProjectId(zkEntrustSampingQuery);
        return getDataTable(list);
    }

    /**
     * 查询项目下所有钻孔取样（不依赖委托，直接查 zk_sampling + zk_design）
     */
    @GetMapping("/listAllByProjectId")
    public TableDataInfo listAllByProjectId(
            @org.springframework.web.bind.annotation.RequestParam("projectId") String projectId,
            @org.springframework.web.bind.annotation.RequestParam(value = "includeTemporary", defaultValue = "false") boolean includeTemporary) {
        startPage();
        List<ZkEntrustSamping> list = zkEntrustSampingService.selectAllSamplingByProjectId(projectId, includeTemporary);
        return getDataTable(list);
    }

    /**
     * 根据传入的样品id收样
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:list')")
    @PostMapping("/receive")
    @ProjectDataWriteAuthScope
    public AjaxResult receive(@RequestBody ZkEntrustSamping zkEntrustSamping) {
       return zkEntrustSampingService.receive(zkEntrustSamping);
    }

    /**
     * 委托是否关联批次信息
     */
//    @PreAuthorize("@ss.hasPermi('system:samping:add')")
    @PostMapping("/has-batch")
    public AjaxResult hasBatch(@RequestBody BatchEntrustSampingVo zkEntrustSampings) {
        return zkEntrustSampingService.hasBatch(zkEntrustSampings);
    }

    /**
     * 查询取样占比统计信息
     * @param zkEntrustSampingQuery 条件
     * @return 结果
     */
    @GetMapping("/getEntrustSampingChart")
    public AjaxResult getEntrustSampingChart(ZkEntrustSampingQuery zkEntrustSampingQuery) {
        return zkEntrustSampingService.getEntrustSampingChart(zkEntrustSampingQuery);
    }


}
