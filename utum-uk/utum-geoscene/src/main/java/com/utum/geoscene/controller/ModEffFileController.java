package com.utum.geoscene.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.borehole.domain.vo.Ids;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.geoscene.domain.ModEffFile;
import com.utum.geoscene.domain.vo.ModEffFileVo;
import com.utum.geoscene.service.IModEffFileService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;

import com.utum.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 【请填写功能名称】Controller
 * 
 * @author huangboran
 * @date 2024-06-24
 */
@RestController
@RequestMapping("/geoscene/eff")
public class ModEffFileController extends BaseController
{
    @Autowired
    private IModEffFileService modEffFileService;



//    @PreAuthorize("@ss.hasPermi('geoscene:eff:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(modEffFileService.selectModEffFileById(id));
    }

    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return toAjax(false);
        }


        // 这里可以调用服务层进行处理，例如保存文件信息到数据库等
       String  path =   modEffFileService.saveFileInfo(file);

        if (path == null) {
            return toAjax(false);
        }

        return toAjax(true).put("path", path);


    }



    /**
     * 查询【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('geoscene:eff:list')")
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody  ModEffFile modEffFile)
    {
        startPage();
        List<ModEffFile> list = modEffFileService.selectModEffFileList(modEffFile);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
//    @PreAuthorize("@ss.hasPermi('geoscene:eff:export')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ModEffFile modEffFile)
    {
        List<ModEffFile> list = modEffFileService.selectModEffFileList(modEffFile);
        ExcelUtil<ModEffFile> util = new ExcelUtil<ModEffFile>(ModEffFile.class);
        util.exportExcel(response, list, "【请填写功能名称】数据");
    }



    /**
     *
     * @author pxp
     * @date 2024/6/25 15:20
     *
     * * @return AjaxResult
     * TODO   加载 纹理图片
     */
    @PreAuthorize("@ss.hasPermi('geoscene:eff:query')")
    @GetMapping(value = "/texture")
    public AjaxResult initTexture()
    {

        return success(modEffFileService.initTexture());
    }

    /**
     * 新增【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('geoscene:eff:add')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ModEffFileVo modEffFile) throws IOException {
        return toAjax(modEffFileService.insertModEffFile(modEffFile));
    }

    /**
     * 修改【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('geoscene:eff:edit')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody ModEffFile modEffFile)
    {
        return toAjax(modEffFileService.updateModEffFile(modEffFile));
    }

    /**
     * 删除【请填写功能名称】
     */
//    @PreAuthorize("@ss.hasPermi('geoscene:eff:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
	@PostMapping("/delete")
    public AjaxResult remove(@RequestBody Ids ids)
    {
        return toAjax(modEffFileService.deleteModEffFileByIds(ids.getIds()));
    }



    /**
     *
     * @author pxp
     * @date 2024/6/25 15:20
     * * @return AjaxResult
     * TODO   加载模型信息
     */
//    @PreAuthorize("@ss.hasPermi('geoscene:eff:query')")
    @GetMapping(value = "/info")
    public AjaxResult info(@RequestParam("filePath") String filePath) throws IOException {

        return success(modEffFileService.modelInfo(filePath));
    }
}
