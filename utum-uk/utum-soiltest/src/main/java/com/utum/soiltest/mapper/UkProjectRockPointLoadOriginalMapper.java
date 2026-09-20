package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.vo.RockPointLoadGroup;
import com.utum.soiltest.domain.vo.RockPointLoadSampleOption;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 岩石点载荷试验数据表-原始记录Mapper接口
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Mapper
public interface UkProjectRockPointLoadOriginalMapper 
{
    /**
     * 查询岩石点载荷试验数据
     */
    public UkProjectRockPointLoadOriginal selectUkProjectRockPointLoadOriginalById(String id);

    /**
     * 查询岩石点载荷试验数据列表
     */
    public List<UkProjectRockPointLoadOriginal> selectUkProjectRockPointLoadOriginalList(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal);

    /**
     * 新增岩石点载荷试验数据
     */
    public int insertUkProjectRockPointLoadOriginal(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal);

    /**
     * 修改岩石点载荷试验数据
     */
    public int updateUkProjectRockPointLoadOriginal(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal);

    /**
     * 删除岩石点载荷试验数据
     */
    public int deleteUkProjectRockPointLoadOriginalById(String id);

    /**
     * 批量删除岩石点载荷试验数据
     */
    public int deleteUkProjectRockPointLoadOriginalByIds(String[] ids);

    /**
     * 批量插入岩石点载荷试验数据
     */
    public int batchInsert(List<UkProjectRockPointLoadOriginal> list);

    /**
     * 根据项目ID删除岩石点载荷试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    public int deleteByProjectId(String projectId);

    /**
     * 根据委托ID删除岩石点载荷试验数据
     * 
     * @param entrustId 委托ID
     * @return 结果
     */
    public int deleteByEntrustId(String entrustId);

    /**
     * 查询项目下有数据的不重复委托列表(关联委托表)
     * 
     * @param projectId 项目ID
     * @return 委托信息列表
     */
    public List<java.util.Map<String, Object>> selectDistinctEntrustByProjectId(String projectId);

    /**
     * 查询项目下岩石点载荷数据用于报告生成（按 drill_hole_no 排序）
     */
    public List<UkProjectRockPointLoadOriginal> selectUkProjectRockPointLoadOriginalListForReport(String projectId);

    List<RockPointLoadGroup> selectGroupList(@Param("projectId") String projectId,
                                             @Param("keyword") String keyword);

    List<UkProjectRockPointLoadOriginal> selectByProjectAndSampleNo(@Param("projectId") String projectId,
                                                                   @Param("sampleNo") String sampleNo);

    List<String> selectSampleNosByProjectId(@Param("projectId") String projectId);

    Integer selectMinSortOrderBySampleNo(@Param("projectId") String projectId,
                                         @Param("sampleNo") String sampleNo);

    Integer selectMaxSortOrder(@Param("projectId") String projectId);

    int deleteByProjectAndSampleNo(@Param("projectId") String projectId,
                                   @Param("sampleNo") String sampleNo);

    List<RockPointLoadSampleOption> selectSampleOptions(@Param("projectId") String projectId,
                                                        @Param("keyword") String keyword);
}
