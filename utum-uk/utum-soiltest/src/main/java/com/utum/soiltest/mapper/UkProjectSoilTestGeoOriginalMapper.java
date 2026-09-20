package com.utum.soiltest.mapper;

import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 土工试验数据表-原始记录Mapper接口
 * 
 * @author viewer
 * @date 2025-12-15
 */
@Mapper
public interface UkProjectSoilTestGeoOriginalMapper 
{
    /**
     * 查询土工试验数据表-原始记录
     * 
     * @param id 土工试验数据表-原始记录主键
     * @return 土工试验数据表-原始记录
     */
    public UkProjectSoilTestGeoOriginal selectUkProjectSoilTestGeoOriginalById(String id);

    /**
     * 查询土工试验数据表-原始记录列表
     * 
     * @param ukProjectSoilTestGeoOriginal 土工试验数据表-原始记录
     * @return 土工试验数据表-原始记录集合
     */
    public List<UkProjectSoilTestGeoOriginal> selectUkProjectSoilTestGeoOriginalList(UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal);

    /**
     * 新增土工试验数据表-原始记录
     * 
     * @param ukProjectSoilTestGeoOriginal 土工试验数据表-原始记录
     * @return 结果
     */
    public int insertUkProjectSoilTestGeoOriginal(UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal);

    /**
     * 修改土工试验数据表-原始记录
     * 
     * @param ukProjectSoilTestGeoOriginal 土工试验数据表-原始记录
     * @return 结果
     */
    public int updateUkProjectSoilTestGeoOriginal(UkProjectSoilTestGeoOriginal ukProjectSoilTestGeoOriginal);

    /**
     * 删除土工试验数据表-原始记录
     * 
     * @param id 土工试验数据表-原始记录主键
     * @return 结果
     */
    public int deleteUkProjectSoilTestGeoOriginalById(String id);

    /**
     * 批量删除土工试验数据表-原始记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkProjectSoilTestGeoOriginalByIds(String[] ids);

    /**
     * 批量插入土工试验数据表-原始记录
     * 
     * @param list 土工试验数据列表
     * @return 结果
     */
    public int batchInsert(List<UkProjectSoilTestGeoOriginal> list);

    /**
     * 根据项目ID删除土工试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    public int deleteByProjectId(String projectId);

    /**
     * 根据委托ID删除土工试验数据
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
}
