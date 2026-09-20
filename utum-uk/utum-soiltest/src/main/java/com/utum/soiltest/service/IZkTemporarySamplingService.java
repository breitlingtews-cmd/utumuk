package com.utum.soiltest.service;

import com.utum.soiltest.domain.ZkTemporarySampling;

import java.util.List;
import java.util.Map;

public interface IZkTemporarySamplingService {
    ZkTemporarySampling getById(String id);

    List<ZkTemporarySampling> list(ZkTemporarySampling query);

    Map<String, Object> pendingCount(String projectId);

    ZkTemporarySampling create(ZkTemporarySampling sampling);

    ZkTemporarySampling update(ZkTemporarySampling sampling);

    void voidSampling(String id, Integer version);

    void restore(String id, Integer version);

    void delete(String id, Integer version);

    ZkTemporarySampling convert(String id, ZkTemporarySampling sampling);
}
