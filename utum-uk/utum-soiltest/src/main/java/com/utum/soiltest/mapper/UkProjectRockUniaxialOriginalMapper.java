package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 岩石单轴抗压试验数据表-原始记录Mapper接口
 * 
 * @author viewer
 * @date 2025-12-16
 */
@Mapper
public interface UkProjectRockUniaxialOriginalMapper 
{
    /**
     * 查询岩石单轴抗压试验数据
     * 
     * @param id 主键
     * @return 岩石单轴抗压试验数据
     */
    public UkProjectRockUniaxialOriginal selectUkProjectRockUniaxialOriginalById(String id);

    /**
     * 查询岩石单轴抗压试验数据列表
     * 
     * @param ukProjectRockUniaxialOriginal 查询条件
     * @return 岩石单轴抗压试验数据集合
     */
    public List<UkProjectRockUniaxialOriginal> selectUkProjectRockUniaxialOriginalList(UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal);

    /**
     * 新增岩石单轴抗压试验数据
     * 
     * @param ukProjectRockUniaxialOriginal 岩石单轴抗压试验数据
     * @return 结果
     */
    public int insertUkProjectRockUniaxialOriginal(UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal);

    /**
     * 修改岩石单轴抗压试验数据
     * 
     * @param ukProjectRockUniaxialOriginal 岩石单轴抗压试验数据
     * @return 结果
     */
    public int updateUkProjectRockUniaxialOriginal(UkProjectRockUniaxialOriginal ukProjectRockUniaxialOriginal);

    /**
     * 删除岩石单轴抗压试验数据
     * 
     * @param id 主键
     * @return 结果
     */
    public int deleteUkProjectRockUniaxialOriginalById(String id);

    /**
     * 批量删除岩石单轴抗压试验数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkProjectRockUniaxialOriginalByIds(String[] ids);

    /**
     * 批量插入岩石单轴抗压试验数据
     * 
     * @param list 数据列表
     * @return 结果
     */
    public int batchInsert(List<UkProjectRockUniaxialOriginal> list);

    /**
     * 根据项目ID删除岩石单轴抗压试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    public int deleteByProjectId(String projectId);

    /**
     * 根据委托ID删除岩石单轴抗压试验数据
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
     * 查询项目下岩石单轴数据用于报告生成（按 field_no 排序）
     */
    public List<UkProjectRockUniaxialOriginal> selectUkProjectRockUniaxialOriginalListForReport(String projectId);
}
