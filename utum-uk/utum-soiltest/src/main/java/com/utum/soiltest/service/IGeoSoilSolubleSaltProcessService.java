package com.utum.soiltest.service;

import java.util.List;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;

/**
 * 土的易溶盐试验过程数据Service接口
 * 
 * @author utum
 * @date 2025-12-30
 */
public interface IGeoSoilSolubleSaltProcessService {
    
    /**
     * 查询土的易溶盐试验过程数据
     * 
     * @param id 主键
     * @return 土的易溶盐试验过程数据
     */
    GeoSoilSolubleSaltProcess selectGeoSoilSolubleSaltProcessById(String id);

    /**
     * 查询土的易溶盐试验过程数据列表
     * 
     * @param geoSoilSolubleSaltProcess 土的易溶盐试验过程数据
     * @return 土的易溶盐试验过程数据集合
     */
    List<GeoSoilSolubleSaltProcess> selectGeoSoilSolubleSaltProcessList(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess);

    /**
     * 根据样品ID查询
     * 
     * @param sampleId 样品ID
     * @return 土的易溶盐试验过程数据
     */
    GeoSoilSolubleSaltProcess selectBySampleId(String sampleId);

    /**
     * 统一按 zk_sampling.id 查土可溶盐过程数据
     *
     * @param samplingId zk_sampling 主键
     * @return 过程数据
     */
    GeoSoilSolubleSaltProcess selectBySamplingId(String samplingId);

    /**
     * 新增土的易溶盐试验过程数据
     * 
     * @param geoSoilSolubleSaltProcess 土的易溶盐试验过程数据
     * @return 结果
     */
    int insertGeoSoilSolubleSaltProcess(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess);

    /**
     * 修改土的易溶盐试验过程数据
     * 
     * @param geoSoilSolubleSaltProcess 土的易溶盐试验过程数据
     * @return 结果
     */
    int updateGeoSoilSolubleSaltProcess(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess);

    /**
     * 批量删除土的易溶盐试验过程数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteGeoSoilSolubleSaltProcessByIds(String[] ids);

    /**
     * 删除土的易溶盐试验过程数据信息
     * 
     * @param id 主键
     * @return 结果
     */
    int deleteGeoSoilSolubleSaltProcessById(String id);
}
