package com.utum.project.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 第三方平台API服务类
 * 用于与优勘系统交互
 */
@Service
public class KCApiService {

    private RestTemplate restTemplate;
    private String baseUrl = "http://172.16.2.143:48001";
    private String clientId = "KC_YK";
    private String clientSecret = "cXrbPbJSbp58JEsH2kZaejrheCR5TWya";

    public KCApiService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * 获取API访问令牌
     */
    public String getToken() {
        String url = baseUrl + "/api/KCApi/GetToken";

        // 准备请求体
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("clientId", clientId);
        requestBody.put("clientSecret", clientSecret);

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 创建请求实体
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        // 发送请求并接收响应
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Map.class);

        // 从响应中提取token
        Map<String, Object> responseBody = response.getBody();
        Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
        return (String) data.get("token");
    }

    /**
     * 查询项目/合同信息
     * @param currentPage 当前页
     * @param pageSize 每页大小
     * @param contractCode 合同编号
     * @param contractName 合同名称
     * @return 项目/合同信息
     */
    public Map<String, Object> getProjects(int currentPage, int pageSize, String contractCode, String contractName) {
        String url = baseUrl + "/api/KCApi/GetProject";
        String token = getToken();

        // 准备过滤条件
        Map<String, Object> filter = new HashMap<>();
        filter.put("logic", 1); // 0:and, 1:or
        
        // 添加过滤条件
        if (contractCode != null && !contractCode.isEmpty() || contractName != null && !contractName.isEmpty()) {
            filter.put("filters", createFilters(contractCode, contractName));
        }

        // 准备请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("currentPage", currentPage);
        requestBody.put("pageSize", pageSize);
        requestBody.put("sortField", "");
        requestBody.put("sortOrder", "");
        requestBody.put("dynamicFilter", filter);

        // 设置请求头，包含token
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        // 创建请求实体
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        // 发送请求并接收响应
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, Map.class);

        return response.getBody();
    }
    
    /**
     * 创建过滤条件
     */
    private Object[] createFilters(String contractCode, String contractName) {
        java.util.List<Map<String, Object>> filters = new java.util.ArrayList<>();
        
        if (contractCode != null && !contractCode.isEmpty()) {
            Map<String, Object> condition = new HashMap<>();
            condition.put("field", "contractCode");
            condition.put("operator", 0); // 0:Contains
            condition.put("value", contractCode);
            filters.add(condition);
        }
        
        if (contractName != null && !contractName.isEmpty()) {
            Map<String, Object> condition = new HashMap<>();
            condition.put("field", "projectName");
            condition.put("operator", 0); // 0:Contains
            condition.put("value", contractName);
            filters.add(condition);
        }
        
        return filters.toArray();
    }
} 