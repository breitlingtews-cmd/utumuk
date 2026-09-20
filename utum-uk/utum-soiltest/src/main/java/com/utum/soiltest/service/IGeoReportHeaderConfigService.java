package com.utum.soiltest.service;

import com.utum.soiltest.domain.GeoReportHeaderConfig;

/**
 * 成果表表头配置Service接口
 *
 * @author codex
 * @date 2026-06-12
 */
public interface IGeoReportHeaderConfigService {

    GeoReportHeaderConfig selectByProjectAndBusinessType(String projectId, String businessType);

    GeoReportHeaderConfig selectEffectiveConfig(String projectId, String businessType);

    GeoReportHeaderConfig selectEffectiveSampleConfig(String sampleId, String businessType);

    GeoReportHeaderConfig saveGeoReportHeaderConfig(GeoReportHeaderConfig config);

    GeoReportHeaderConfig saveSampleReportHeaderConfig(GeoReportHeaderConfig config);

    GeoReportHeaderConfig resolveRockPointLoadExportConfig(String projectId, String executionStandard,
                                                           Boolean instrumentChecked);

    GeoReportHeaderConfig saveRockPointLoadExportOptions(String projectId, String executionStandard,
                                                         Boolean instrumentChecked, String username);
}
