package com.utum.soiltest.mapper;

import java.util.List;
import java.util.Map;
import com.utum.common.annotation.UUID;
import com.utum.soiltest.domain.GeoSoilSolubleSaltProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 土的易溶盐试验过程数据Mapper接口
 * 
 * @author utum
 * @date 2025-12-30
 */
@Mapper
public interface GeoSoilSolubleSaltProcessMapper {
    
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
    GeoSoilSolubleSaltProcess selectBySampleId(@Param("sampleId") String sampleId);

    /**
     * 新增土的易溶盐试验过程数据
     * 
     * @param geoSoilSolubleSaltProcess 土的易溶盐试验过程数据
     * @return 结果
     */
    @UUID
    int insertGeoSoilSolubleSaltProcess(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess);

    /**
     * 修改土的易溶盐试验过程数据
     * 
     * @param geoSoilSolubleSaltProcess 土的易溶盐试验过程数据
     * @return 结果
     */
    int updateGeoSoilSolubleSaltProcess(GeoSoilSolubleSaltProcess geoSoilSolubleSaltProcess);

    /**
     * 删除土的易溶盐试验过程数据
     * 
     * @param id 主键
     * @return 结果
     */
    int deleteGeoSoilSolubleSaltProcessById(String id);

    /**
     * 批量删除土的易溶盐试验过程数据
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteGeoSoilSolubleSaltProcessByIds(String[] ids);

    /**
     * 查询项目下所有有土可溶盐过程数据的取样（含钻孔编号和取样编号）
     *
     * @param projectId 项目ID
     * @return 取样列表，每项含 sampleId、zkCode、sampingCode
     */
    List<Map<String, Object>> selectSampleListByProjectId(@Param("projectId") String projectId);

    /**
     * 统一按 zk_sampling.id 查土可溶盐过程数据
     *
     * @param samplingId zk_sampling 主键
     * @return 过程数据
     */
    GeoSoilSolubleSaltProcess selectBySamplingId(@Param("samplingId") String samplingId);
}
