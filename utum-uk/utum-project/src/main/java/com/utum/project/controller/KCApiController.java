package com.utum.project.controller;

import com.utum.common.core.domain.AjaxResult;
import com.utum.project.service.KCApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 第三方平台API控制器
 */
@RestController
@RequestMapping("/project/kcapi")
public class KCApiController {

    @Autowired
    private KCApiService kcApiService;

    /**
     * 查询合同信息
     */
    @PreAuthorize("@ss.hasPermi('project:project:list')")
    @GetMapping("/contracts")
    public AjaxResult getContracts(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "contractCode", required = false) String contractCode,
            @RequestParam(value = "contractName", required = false) String contractName) {
        
        try {
            Map<String, Object> result = kcApiService.getProjects(pageNum, pageSize, contractCode, contractName);
            
            // 提取数据
            Map<String, Object> data = (Map<String, Object>) result.get("data");
            
            // 转换返回结果
            return AjaxResult.success(data);
        } catch (Exception e) {
            return AjaxResult.error("获取合同信息失败: " + e.getMessage());
        }
    }
} 