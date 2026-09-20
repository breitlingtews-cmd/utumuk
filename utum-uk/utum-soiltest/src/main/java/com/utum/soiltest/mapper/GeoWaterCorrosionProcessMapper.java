package com.utum.soiltest.mapper;

import java.util.List;
import java.util.Map;
import com.utum.common.annotation.UUID;
import com.utum.soiltest.domain.GeoWaterCorrosionProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 水腐蚀性试验过程数据Mapper接口
 * 
 * @author utum
 * @date 2025-12-29
 */
@Mapper
public interface GeoWaterCorrosionProcessMapper {
    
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
    GeoWaterCorrosionProcess selectBySampleId(@Param("sampleId") String sampleId);

    /**
     * 新增水腐蚀性试验过程数据
     * 
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 结果
     */
    @UUID
    int insertGeoWaterCorrosionProcess(GeoWaterCorrosionProcess geoWaterCorrosionProcess);

    /**
     * 修改水腐蚀性试验过程数据
     * 
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 结果
     */
    int updateGeoWaterCorrosionProcess(GeoWaterCorrosionProcess geoWaterCorrosionProcess);

    /**
     * 更新水腐蚀性碱度联动计算字段，允许写入null以清理旧计算值。
     *
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 结果
     */
    int updateAlkalinityCalculatedFields(GeoWaterCorrosionProcess geoWaterCorrosionProcess);

    /**
     * 更新水腐蚀性碱度联动相关输入和计算字段，允许写入null以支持清空单元格。
     *
     * @param geoWaterCorrosionProcess 水腐蚀性试验过程数据
     * @return 结果
     */
    int updateAlkalinityFields(GeoWaterCorrosionProcess geoWaterCorrosionProcess);

    /**
     * 删除水腐蚀性试验过程数据
     * 
     * @param id 主键
     * @return 结果
     */
    int deleteGeoWaterCorrosionProcessById(String id);

    /**
     * 批量删除水腐蚀性试验过程数据
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteGeoWaterCorrosionProcessByIds(String[] ids);

    /**
     * 查询项目下所有有水腐蚀性过程数据的取样（含钻孔编号和取样编号）
     *
     * @param projectId 项目ID
     * @return 取样列表，每项含 sampleId、zkCode、sampingCode
     */
    List<Map<String, Object>> selectSampleListByProjectId(@Param("projectId") String projectId);

    /**
     * 统一按 zk_sampling.id 查水腐蚀性过程数据
     *
     * @param samplingId zk_sampling 主键
     * @return 过程数据
     */
    GeoWaterCorrosionProcess selectBySamplingId(@Param("samplingId") String samplingId);
}
