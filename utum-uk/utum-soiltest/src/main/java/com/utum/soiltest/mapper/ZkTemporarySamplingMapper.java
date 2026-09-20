package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.ZkTemporarySampling;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZkTemporarySamplingMapper {
    ZkTemporarySampling selectById(@Param("id") String id);

    ZkTemporarySampling selectByIdForUpdate(@Param("id") String id);

    List<ZkTemporarySampling> selectList(ZkTemporarySampling query);

    int insert(ZkTemporarySampling sampling);

    int update(ZkTemporarySampling sampling);

    int updateStatus(@Param("id") String id, @Param("fromStatus") String fromStatus,
                     @Param("toStatus") String toStatus, @Param("version") Integer version,
                     @Param("updateBy") String updateBy);

    int logicalDelete(@Param("id") String id, @Param("version") Integer version,
                      @Param("updateBy") String updateBy);

    int markConverted(@Param("sampling") ZkTemporarySampling sampling,
                      @Param("convertedBy") String convertedBy);

    int countByProjectAndCode(@Param("projectId") String projectId,
                              @Param("temporaryCode") String temporaryCode,
                              @Param("excludeId") String excludeId);

    int countProcessData(@Param("id") String id);

    int syncWaterProcessSampleNo(@Param("sampleId") String sampleId, @Param("sampleNo") String sampleNo);

    int syncSoilProcessSampleNo(@Param("sampleId") String sampleId, @Param("sampleNo") String sampleNo);

    Long selectProjectLeader(@Param("projectId") String projectId);

    String selectProjectName(@Param("projectId") String projectId);

    int countPendingWaterProcess(@Param("projectId") String projectId);

    int countPendingSoilProcess(@Param("projectId") String projectId);

    int countPending(@Param("projectId") String projectId);

    int countPendingBySource(@Param("projectId") String projectId,
                             @Param("sourceBusinessType") String sourceBusinessType);

    List<Long> selectProcessTesterIds(@Param("id") String id);
}
