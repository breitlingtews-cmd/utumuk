package com.utum.borehole.service;

import java.util.List;
import java.util.Map;

import com.utum.borehole.domain.ZkEvaluations;
import com.utum.borehole.domain.ZkStaticExploration;

/**
 * 静探数据Service接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
public interface IZkStaticExplorationService {
    public List<ZkStaticExploration> selectZkStaticExplorationByBoreholeId(String boreholeId);

    public boolean deleteZkStaticExplorationById(String id);

    public void saveExplorationData(ZkStaticExploration zkStaticExploration);
}
