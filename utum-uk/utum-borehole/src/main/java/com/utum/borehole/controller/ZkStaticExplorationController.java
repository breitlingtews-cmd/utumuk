package com.utum.borehole.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.utum.borehole.domain.ZkEvaluations;
import com.utum.borehole.service.IZkStaticExplorationImportService;
import com.utum.borehole.service.impl.ZkDoubleBridgeServiceImpl;
import com.utum.borehole.service.impl.ZkSingleBridgeServiceImpl;
import com.utum.common.annotation.ProjectDataWriteAuthScope;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.utum.common.core.controller.BaseController;
import com.utum.common.annotation.Log;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.borehole.domain.ZkStaticExploration;
import com.utum.borehole.service.IZkStaticExplorationService;
import com.utum.common.utils.poi.ExcelUtil;
import com.utum.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 静探数据Controller
 * 
 * @author gjh
 * @date 2024-04-23
 */
@RestController
@RequestMapping("/borehole-data/static")
public class ZkStaticExplorationController extends BaseController
{
    @Autowired
    private IZkStaticExplorationService zkStaticExplorationService;

    @Autowired
    @Qualifier("singleBridgeService")
    private IZkStaticExplorationImportService singleBridgeService;

    @Autowired
    @Qualifier("doubleBridgeService")
    private IZkStaticExplorationImportService doubleBridgeService;


    /**
     * @Description  根据钻孔ID获取静探钻孔数据
     * @param boreholeId 钻孔ID
     * @return 返回相应的静探钻孔数据信息或错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:static:list')")
    @GetMapping("/find")
    public AjaxResult getStaticExplorationByBoreholeId(@RequestParam String boreholeId) {
        List<ZkStaticExploration> zkStaticExploration = zkStaticExplorationService.selectZkStaticExplorationByBoreholeId(boreholeId);
        return zkStaticExploration != null ? AjaxResult.success(zkStaticExploration) : AjaxResult.error("未找到指定静探钻孔信息。");
    }


    /**
     * @Description 删除静探钻孔数据
     * @param id 静探钻孔数据ID
     * @return 返回删除结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:static:remove')")
    @Log(title = "静探钻孔", businessType = BusinessType.DELETE)
    @ProjectDataWriteAuthScope
    @PostMapping("/delete")
    public AjaxResult delete(@RequestParam String id) {
        boolean deleted = zkStaticExplorationService.deleteZkStaticExplorationById(id);
        return deleted ? AjaxResult.success() : AjaxResult.error("删除静探钻孔信息失败。");
    }

    /**
     * @Description 接收文件上传并根据静探钻孔测试类型调用相应服务处理数据
     * @param zkStaticExploration 包含静探钻孔测试类型等信息的实体
     * @param file 上传的文件
     * @return 响应实体，表示上传状态
     * @throws IOException 如果文件读取失败
     * @Author gjh
     * @Date 2024/4/24
     */
    @PreAuthorize("@ss.hasPermi('borehole:static:upload')")
    @Log(title = "静探钻孔", businessType = BusinessType.UPDATE)
    @ProjectDataWriteAuthScope
    @PostMapping("/upload")
    public AjaxResult uploadData(ZkStaticExploration zkStaticExploration,@RequestParam("file") MultipartFile file) throws IOException {
        if (zkStaticExploration == null || zkStaticExploration.getTestType() == null) {
            return AjaxResult.error("请选择测试类型");
        }
        if (file.isEmpty()) {
            return AjaxResult.error("文件不能为空");
        }
        // 检查文件类型，这里假设您想处理常见的文本类型文件
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("text/")) {
            return AjaxResult.error("只支持文本文件上传");
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            if ("单桥".equals(zkStaticExploration.getTestType())) {
                singleBridgeService.handleData(zkStaticExploration, reader);
            } else if ("双桥".equals(zkStaticExploration.getTestType())) {
                doubleBridgeService.handleData(zkStaticExploration, reader);
            }
            return AjaxResult.success("数据上传成功");
        } catch (IOException e) {
            return AjaxResult.error("文件读取失败");
        }
    }
}
