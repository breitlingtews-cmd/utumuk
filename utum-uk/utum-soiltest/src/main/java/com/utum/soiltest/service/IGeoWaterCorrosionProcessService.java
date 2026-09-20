package com.utum.soiltest.service;

import java.util.List;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;

/**
 * 水腐蚀性试验过程数据Service接口
 * 
 * @author utum
 * @date 2025-12-29
 */
public interface IGeoWaterCorrosionProcessService {
    
    /**
     * 查询水腐蚀性试验过程数据
     * 
     * @param id 主键
     * @return 水腐蚀性试验过程数据
     */
    GeoWaterCorrosionProcess selectGeoWaterCorrosionProcessById(String id);

    /**
     * 查询水腐蚀性试验过程数据列表
     * 
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 水腐蚀性试验过程数据集合
     */
    List<GeoWaterCorrosionProcess> selectGeoWaterCorrosionProcessList(GeoWaterCorrosionProcess geoWaterCorrosionProcess);

    /**
     * 根据样品ID查询
     * 
     * @param sampleId 样品ID
     * @return 水腐蚀性试验过程数据
     */
    GeoWaterCorrosionProcess selectBySampleId(String sampleId);

    /**
     * 统一按 zk_sampling.id 查水腐蚀性过程数据
     *
     * @param samplingId zk_sampling 主键
     * @return 过程数据
     */
    GeoWaterCorrosionProcess selectBySamplingId(String samplingId);

    /**
     * 新增水腐蚀性试验过程数据
     * 
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 结果
     */
    int insertGeoWaterCorrosionProcess(GeoWaterCorrosionProcess geoWaterCorrosionProcess);

    /**
     * 修改水腐蚀性试验过程数据
     * 
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 结果
     */
    int updateGeoWaterCorrosionProcess(GeoWaterCorrosionProcess geoWaterCorrosionProcess);

    /**
     * 批量删除水腐蚀性试验过程数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteGeoWaterCorrosionProcessByIds(String[] ids);

    /**
     * 删除水腐蚀性试验过程数据信息
     * 
     * @param id 主键
     * @return 结果
     */
    int deleteGeoWaterCorrosionProcessById(String id);
}
