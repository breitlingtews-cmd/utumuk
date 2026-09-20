package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.GeoReportHeaderConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 成果表表头配置Mapper接口
 *
 * @author codex
 * @date 2026-06-12
 */
@Mapper
public interface GeoReportHeaderConfigMapper {

    GeoReportHeaderConfig selectByProjectAndBusinessType(@Param("projectId") String projectId,
                                                         @Param("businessType") String businessType);

    GeoReportHeaderConfig selectBySampleAndBusinessType(@Param("sampleId") String sampleId,
                                                        @Param("businessType") String businessType);

    int insertGeoReportHeaderConfig(GeoReportHeaderConfig config);

    int updateGeoReportHeaderConfig(GeoReportHeaderConfig config);
}
