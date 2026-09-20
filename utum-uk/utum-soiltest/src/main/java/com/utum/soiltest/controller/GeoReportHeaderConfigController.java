package com.utum.soiltest.controller;

import com.utum.common.annotation.Log;
import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.common.enums.BusinessType;
import com.utum.soiltest.domain.GeoReportHeaderConfig;
import com.utum.soiltest.service.IGeoReportHeaderConfigService;
import com.utum.soiltest.service.impl.GeoReportHeaderConfigServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 成果表表头配置Controller
 *
 * @author codex
 * @date 2026-06-12
 */
@RestController
@RequestMapping("/soil-test/report/header-config")
public class GeoReportHeaderConfigController extends BaseController {

    @Autowired
    private IGeoReportHeaderConfigService headerConfigService;

    /**
     * 获取土工试验成果表表头配置；未保存时返回当前生成逻辑的默认值。
     */
    @GetMapping("/geo/{projectId}")
    public AjaxResult getGeoHeaderConfig(@PathVariable("projectId") String projectId) {
        return success(headerConfigService.selectEffectiveConfig(projectId, GeoReportHeaderConfigServiceImpl.GEO_BUSINESS_TYPE));
    }

    /**
     * 保存土工试验成果表表头配置。
     */
    @Log(title = "土工成果表表头配置", businessType = BusinessType.UPDATE)
    @PostMapping("/geo")
    public AjaxResult saveGeoHeaderConfig(@RequestBody GeoReportHeaderConfig config) {
        config.setBusinessType(GeoReportHeaderConfigServiceImpl.GEO_BUSINESS_TYPE);
        config.setCreateBy(getUsername());
        config.setUpdateBy(getUsername());
        return success(headerConfigService.saveGeoReportHeaderConfig(config));
    }

    /**
     * 获取岩石单轴抗压成果表表头配置；未保存时返回当前生成逻辑的默认值。
     */
    @GetMapping("/rock-uniaxial/{projectId}")
    public AjaxResult getRockUniaxialHeaderConfig(@PathVariable("projectId") String projectId) {
        return success(headerConfigService.selectEffectiveConfig(projectId, GeoReportHeaderConfigServiceImpl.ROCK_UNIAXIAL_BUSINESS_TYPE));
    }

    /**
     * 保存岩石单轴抗压成果表表头配置。
     */
    @Log(title = "岩石单轴抗压成果表表头配置", businessType = BusinessType.UPDATE)
    @PostMapping("/rock-uniaxial")
    public AjaxResult saveRockUniaxialHeaderConfig(@RequestBody GeoReportHeaderConfig config) {
        config.setBusinessType(GeoReportHeaderConfigServiceImpl.ROCK_UNIAXIAL_BUSINESS_TYPE);
        config.setCreateBy(getUsername());
        config.setUpdateBy(getUsername());
        return success(headerConfigService.saveGeoReportHeaderConfig(config));
    }

    /**
     * 获取岩石点荷载成果表表头配置；未保存时返回当前生成逻辑的默认值。
     */
    @GetMapping("/rock-point-load/{projectId}")
    public AjaxResult getRockPointLoadHeaderConfig(@PathVariable("projectId") String projectId) {
        return success(headerConfigService.selectEffectiveConfig(projectId, GeoReportHeaderConfigServiceImpl.ROCK_POINT_LOAD_BUSINESS_TYPE));
    }

    /**
     * 保存岩石点荷载成果表表头配置。
     */
    @Log(title = "岩石点荷载成果表表头配置", businessType = BusinessType.UPDATE)
    @PostMapping("/rock-point-load")
    public AjaxResult saveRockPointLoadHeaderConfig(@RequestBody GeoReportHeaderConfig config) {
        config.setBusinessType(GeoReportHeaderConfigServiceImpl.ROCK_POINT_LOAD_BUSINESS_TYPE);
        config.setCreateBy(getUsername());
        config.setUpdateBy(getUsername());
        return success(headerConfigService.saveGeoReportHeaderConfig(config));
    }

    /**
     * 获取水腐蚀性分析成果表表头配置；未保存时返回当前样品生成逻辑的默认值。
     */
    @GetMapping("/water-corrosion/{sampleId}")
    public AjaxResult getWaterCorrosionHeaderConfig(@PathVariable("sampleId") String sampleId) {
        return success(headerConfigService.selectEffectiveSampleConfig(sampleId, GeoReportHeaderConfigServiceImpl.WATER_CORROSION_BUSINESS_TYPE));
    }

    /**
     * 保存水腐蚀性分析成果表表头配置。
     */
    @Log(title = "水腐蚀性分析成果表表头配置", businessType = BusinessType.UPDATE)
    @PostMapping("/water-corrosion")
    public AjaxResult saveWaterCorrosionHeaderConfig(@RequestBody GeoReportHeaderConfig config) {
        config.setBusinessType(GeoReportHeaderConfigServiceImpl.WATER_CORROSION_BUSINESS_TYPE);
        config.setCreateBy(getUsername());
        config.setUpdateBy(getUsername());
        return success(headerConfigService.saveSampleReportHeaderConfig(config));
    }

    /**
     * 获取土中易溶盐分析成果表表头配置；未保存时返回当前样品生成逻辑的默认值。
     */
    @GetMapping("/soil-soluble-salt/{sampleId}")
    public AjaxResult getSoilSolubleSaltHeaderConfig(@PathVariable("sampleId") String sampleId) {
        return success(headerConfigService.selectEffectiveSampleConfig(sampleId, GeoReportHeaderConfigServiceImpl.SOIL_SOLUBLE_SALT_BUSINESS_TYPE));
    }

    /**
     * 保存土中易溶盐分析成果表表头配置。
     */
    @Log(title = "土中易溶盐分析成果表表头配置", businessType = BusinessType.UPDATE)
    @PostMapping("/soil-soluble-salt")
    public AjaxResult saveSoilSolubleSaltHeaderConfig(@RequestBody GeoReportHeaderConfig config) {
        config.setBusinessType(GeoReportHeaderConfigServiceImpl.SOIL_SOLUBLE_SALT_BUSINESS_TYPE);
        config.setCreateBy(getUsername());
        config.setUpdateBy(getUsername());
        return success(headerConfigService.saveSampleReportHeaderConfig(config));
    }
}
