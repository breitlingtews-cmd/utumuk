package com.utum.soiltest.controller;

import com.utum.common.core.controller.BaseController;
import com.utum.common.core.domain.AjaxResult;
import com.utum.soiltest.service.impl.GeoResultReportGenerator;
import com.utum.soiltest.service.impl.ExcelPdfConvertService;
import com.utum.soiltest.service.impl.GeoReportHeaderConfigServiceImpl;
import com.utum.soiltest.service.impl.GeoSoilSolubleSaltResultReportGenerator;
import com.utum.soiltest.service.impl.GeoWaterCorrosionResultReportGenerator;
import com.utum.soiltest.service.impl.RockPointLoadResultReportGenerator;
import com.utum.soiltest.service.impl.RockUniaxialResultReportGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 成果报告预览Controller
 * 调用各报告生成器生成不含签章签名的预览版本
 *
 * @author gemini
 * @date 2026-03-11
 */
@RestController
@RequestMapping("/soil-test/report/preview")
public class GeoReportPreviewController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(GeoReportPreviewController.class);

    @Autowired
    private GeoResultReportGenerator geoResultReportGenerator;

    @Autowired
    private RockUniaxialResultReportGenerator rockUniaxialResultReportGenerator;

    @Autowired
    private RockPointLoadResultReportGenerator rockPointLoadResultReportGenerator;

    @Autowired
    private GeoWaterCorrosionResultReportGenerator geoWaterCorrosionResultReportGenerator;

    @Autowired
    private GeoSoilSolubleSaltResultReportGenerator geoSoilSolubleSaltResultReportGenerator;

    @Autowired
    private ExcelPdfConvertService excelPdfConvertService;

    /**
     * 预览土工试验成果表
     * @param projectId 项目ID
     */
    @PostMapping("/geo/{projectId}")
    public AjaxResult previewGeoReport(@PathVariable("projectId") String projectId) {
        try {
            String filePath = geoResultReportGenerator.generateReport(projectId);
            return AjaxResult.success("生成成功", filePath);
        } catch (Exception e) {
            log.error("预览土工试验成果表失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /**
     * 预览岩石单轴抗压成果表
     * @param projectId 项目ID
     */
    @PostMapping("/rock-uniaxial/{projectId}")
    public AjaxResult previewRockUniaxialReport(@PathVariable("projectId") String projectId) {
        try {
            String filePath = rockUniaxialResultReportGenerator.generateReport(projectId);
            return AjaxResult.success("生成成功", filePath);
        } catch (Exception e) {
            log.error("预览岩石单轴抗压成果表失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /**
     * 预览岩石点荷载成果表
     * @param projectId 项目ID
     */
    @PostMapping("/rock-point-load/{projectId}")
    public AjaxResult previewRockPointLoadReport(@PathVariable("projectId") String projectId) {
        try {
            String filePath = rockPointLoadResultReportGenerator.generateReport(projectId);
            return AjaxResult.success("生成成功", filePath);
        } catch (Exception e) {
            log.error("预览岩石点荷载成果表失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /**
     * 预览水腐蚀性分析成果表
     * @param sampleId 取样ID
     */
    @PostMapping("/water-corrosion/{sampleId}")
    public AjaxResult previewWaterCorrosionReport(@PathVariable("sampleId") String sampleId) {
        try {
            String filePath = geoWaterCorrosionResultReportGenerator.generateReport(sampleId);
            return AjaxResult.success("生成成功", filePath);
        } catch (Exception e) {
            log.error("预览水腐蚀性分析成果表失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /** 获取水腐蚀性成果表最终计算和格式化后的结构化数据。 */
    @PostMapping("/water-corrosion/{sampleId}/data")
    public AjaxResult previewWaterCorrosionData(@PathVariable("sampleId") String sampleId) {
        try {
            return AjaxResult.success(geoWaterCorrosionResultReportGenerator.generatePreviewData(sampleId));
        } catch (Exception e) {
            log.error("预览水腐蚀性分析成果数据失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /** 生成水腐蚀性成果Excel及用于App内置展示的无签章PDF。 */
    @PostMapping("/water-corrosion/{sampleId}/document")
    public AjaxResult previewWaterCorrosionDocument(@PathVariable("sampleId") String sampleId) {
        try {
            String excelPath = geoWaterCorrosionResultReportGenerator.generateReport(sampleId);
            String pdfPath = excelPdfConvertService.convertProfileExcelToPreviewPdf(excelPath,
                    GeoReportHeaderConfigServiceImpl.WATER_CORROSION_BUSINESS_TYPE);
            return AjaxResult.success("生成成功", documentPaths(excelPath, pdfPath));
        } catch (Exception e) {
            log.error("生成水腐蚀性分析成果文档预览失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /**
     * 预览土的易溶盐分析成果表
     * @param sampleId 取样ID
     */
    @PostMapping("/soil-soluble-salt/{sampleId}")
    public AjaxResult previewSoilSolubleSaltReport(@PathVariable("sampleId") String sampleId) {
        try {
            String filePath = geoSoilSolubleSaltResultReportGenerator.generateReport(sampleId);
            return AjaxResult.success("生成成功", filePath);
        } catch (Exception e) {
            log.error("预览土的易溶盐分析成果表失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /** 获取土中易溶盐成果表最终格式化后的结构化数据。 */
    @PostMapping("/soil-soluble-salt/{sampleId}/data")
    public AjaxResult previewSoilSolubleSaltData(@PathVariable("sampleId") String sampleId) {
        try {
            return AjaxResult.success(geoSoilSolubleSaltResultReportGenerator.generatePreviewData(sampleId));
        } catch (Exception e) {
            log.error("预览土中易溶盐分析成果数据失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    /** 生成土中易溶盐成果Excel及用于App内置展示的无签章PDF。 */
    @PostMapping("/soil-soluble-salt/{sampleId}/document")
    public AjaxResult previewSoilSolubleSaltDocument(@PathVariable("sampleId") String sampleId) {
        try {
            String excelPath = geoSoilSolubleSaltResultReportGenerator.generateReport(sampleId);
            String pdfPath = excelPdfConvertService.convertProfileExcelToPreviewPdf(excelPath,
                    GeoReportHeaderConfigServiceImpl.SOIL_SOLUBLE_SALT_BUSINESS_TYPE);
            return AjaxResult.success("生成成功", documentPaths(excelPath, pdfPath));
        } catch (Exception e) {
            log.error("生成土中易溶盐分析成果文档预览失败", e);
            return AjaxResult.error("预览失败: " + e.getMessage());
        }
    }

    private Map<String, String> documentPaths(String excelPath, String pdfPath) {
        Map<String, String> paths = new LinkedHashMap<>();
        paths.put("excelPath", excelPath);
        paths.put("pdfPath", pdfPath);
        return paths;
    }
}
