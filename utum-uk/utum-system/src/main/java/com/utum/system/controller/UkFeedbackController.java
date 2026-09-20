package com.utum.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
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
import com.utum.system.domain.UkFeedback;
import com.utum.system.service.IUkFeedbackService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 反馈Controller
 * 
 * @author huangboran
 * @date 2024-04-28
 */
@RestController
@RequestMapping("/system/feedback")
public class UkFeedbackController extends BaseController
{
    @Autowired
    private IUkFeedbackService ukFeedbackService;

    /**
     * 查询反馈列表
     */
    @PreAuthorize("@ss.hasPermi('system:feedback:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkFeedback ukFeedback)
    {
        startPage();
        List<UkFeedback> list = ukFeedbackService.selectUkFeedbackList(ukFeedback);
        return getDataTable(list);
    }

    /**
     * 导出反馈列表
     */
    @PreAuthorize("@ss.hasPermi('system:feedback:export')")
    @Log(title = "反馈", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkFeedback ukFeedback)
    {
        List<UkFeedback> list = ukFeedbackService.selectUkFeedbackList(ukFeedback);
        ExcelUtil<UkFeedback> util = new ExcelUtil<UkFeedback>(UkFeedback.class);
        util.exportExcel(response, list, "反馈数据");
    }

    /**
     * 获取反馈详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:feedback:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukFeedbackService.selectUkFeedbackById(id));
    }

    /**
     * 新增反馈
     */
    @PreAuthorize("@ss.hasPermi('system:feedback:add')")
    @Log(title = "反馈", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody UkFeedback ukFeedback)
    {
        return toAjax(ukFeedbackService.insertUkFeedback(ukFeedback));
    }

    /**
     * 修改反馈
     */
    @PreAuthorize("@ss.hasPermi('system:feedback:edit')")
    @Log(title = "反馈", businessType = BusinessType.UPDATE)
    @PostMapping("/modify")
    public AjaxResult edit(@RequestBody UkFeedback ukFeedback)
    {
        return toAjax(ukFeedbackService.updateUkFeedback(ukFeedback));
    }

    /**
     * 删除反馈
     */
    @PreAuthorize("@ss.hasPermi('system:feedback:remove')")
    @Log(title = "反馈", businessType = BusinessType.DELETE)
    @PostMapping("/del/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(ukFeedbackService.deleteUkFeedbackByIds(ids));
    }
}
