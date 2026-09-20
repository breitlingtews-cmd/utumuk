package com.utum.soiltest.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.utum.common.annotation.Log;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import com.utum.soiltest.service.IUkProjectSoilTestGeoOriginalService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;

/**
 * 土工试验数据表-原始记录Controller
 * 
 * @author viewer
 * @date 2025-12-15
 */
@RestController
@RequestMapping("/soil-test/original/geo")
public class UkProjectSoilTestGeoOriginalController extends BaseController
{
    @Autowired
    private IUkProjectSoilTestGeoOriginalService ukProjectSoilTestGeoOriginalService;

    /**
     * 查询土工试验数据表-原始记录列表
     */
    // @PreAuthorize("@ss.hasPermi('soiltest:original:list')")
    @GetMapping("/list")
    public TableDataInfo list(UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal)
    {
        startOrderBy();
        startPage();
        List<UkProjectSoilTestGeoOriginal> list = ukProjectSoilTestGeoOriginalService.selectUkProjectSoilTestGeoOriginalList(ukProjectSoilTestGeoOriginal);
        return getDataTable(list);
    }

    /**
     * 导出土工试验数据表-原始记录列表
     */
    // @PreAuthorize("@ss.hasPermi('soiltest:original:export')")
    @Log(title = "土工试验数据表-原始记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal)
    {
        List<UkProjectSoilTestGeoOriginal> list = ukProjectSoilTestGeoOriginalService.selectUkProjectSoilTestGeoOriginalList(ukProjectSoilTestGeoOriginal);
        ExcelUtil<UkProjectSoilTestGeoOriginal> util = new ExcelUtil<UkProjectSoilTestGeoOriginal>(UkProjectSoilTestGeoOriginal.class);
        util.exportExcel(response, list, "土工试验数据表-原始记录数据");
    }

    /**
     * 获取土工试验数据表-原始记录详细信息
     */
    // @PreAuthorize("@ss.hasPermi('soiltest:original:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(ukProjectSoilTestGeoOriginalService.selectUkProjectSoilTestGeoOriginalById(id));
    }

    /**
     * 新增土工试验数据表-原始记录
     */
    // @PreAuthorize("@ss.hasPermi('soiltest:original:add')")
    @Log(title = "土工试验数据表-原始记录", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal)
    {
        return toAjax(ukProjectSoilTestGeoOriginalService.insertUkProjectSoilTestGeoOriginal(ukProjectSoilTestGeoOriginal));
    }

    /**
     * 修改土工试验数据表-原始记录
     */
    // @PreAuthorize("@ss.hasPermi('soiltest:original:edit')")
    @Log(title = "土工试验数据表-原始记录", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal)
    {
        return toAjax(ukProjectSoilTestGeoOriginalService.updateUkProjectSoilTestGeoOriginal(ukProjectSoilTestGeoOriginal));
    }

    /**
     * 删除土工试验数据表-原始记录
     */
    // @PreAuthorize("@ss.hasPermi('soiltest:original:remove')")
    @Log(title = "土工试验数据表-原始记录", businessType = BusinessType.DELETE)
	@PostMapping("/delete")
    public AjaxResult remove(String[] ids)
    {
        return toAjax(ukProjectSoilTestGeoOriginalService.deleteUkProjectSoilTestGeoOriginalByIds(ids));
    }

    /**
     * 导入土工试验数据
     * @param templateType 模版类型：1=模版1(37列)，2=模版2(51列)，不传则自动检测
     */
    @Log(title = "土工试验数据导入", businessType = BusinessType.IMPORT)
    @PostMapping("/import")
    public AjaxResult importData(@RequestParam("file") MultipartFile file,
                                 @RequestParam("projectId") String projectId,
                                 @RequestParam(value = "entrustId", required = false) String entrustId,
                                 @RequestParam(value = "templateType", required = false) Integer templateType)
    {
        String message = ukProjectSoilTestGeoOriginalService.importData(file, projectId, entrustId, templateType);
        return success(message);
    }

    /**
     * 根据项目ID删除土工试验数据
     * 支持动态参数：projectId（按项目删除所有）或 ids（按ID数组删除）
     */
    @Log(title = "土工试验数据表-原始记录", businessType = BusinessType.DELETE)
    @PostMapping("/deleteByProject")
    public AjaxResult deleteByProject(@RequestParam(value = "projectId", required = false) String projectId,
                                       @RequestParam(value = "ids", required = false) String[] ids)
    {
        if (projectId != null && !projectId.isEmpty()) {
            // 按项目ID删除
            return toAjax(ukProjectSoilTestGeoOriginalService.deleteByProjectId(projectId));
        } else if (ids != null && ids.length > 0) {
            // 按ID数组删除
            return toAjax(ukProjectSoilTestGeoOriginalService.deleteUkProjectSoilTestGeoOriginalByIds(ids));
        } else {
            return error("请提供projectId或ids参数");
        }
    }

    /**
     * 根据委托ID删除土工试验数据
     */
    @Log(title = "土工试验数据表-原始记录", businessType = BusinessType.DELETE)
    @PostMapping("/deleteByEntrust")
    public AjaxResult deleteByEntrust(@RequestParam("entrustId") String entrustId)
    {
        return toAjax(ukProjectSoilTestGeoOriginalService.deleteByEntrustId(entrustId));
    }

    /**
     * 获取项目下有数据的不重复委托列表
     */
    @GetMapping("/entrustList")
    public AjaxResult getEntrustList(@RequestParam("projectId") String projectId)
    {
        return success(ukProjectSoilTestGeoOriginalService.selectDistinctEntrustByProjectId(projectId));
    }
}
