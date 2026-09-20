package com.utum.soiltest.service;

import java.util.List;
import com.utum.soiltest.domain.UkProjectSoilTestGeoOriginal;

/**
 * 土工试验数据表-原始记录Service接口
 * 
 * @author viewer
 * @date 2025-12-15
 */
public interface IUkProjectSoilTestGeoOriginalService 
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
     * 批量删除土工试验数据表-原始记录
     * 
     * @param ids 需要删除的土工试验数据表-原始记录主键集合
     * @return 结果
     */
    public int deleteUkProjectSoilTestGeoOriginalByIds(String[] ids);

    /**
     * 删除土工试验数据表-原始记录信息
     * 
     * @param id 土工试验数据表-原始记录主键
     * @return 结果
     */
    public int deleteUkProjectSoilTestGeoOriginalById(String id);

    /**
     * 导入土工试验数据
     * 
     * @param file Excel文件
     * @param projectId 项目ID
     * @param entrustId 委托ID
     * @return 导入结果信息
     */
    String importData(org.springframework.web.multipart.MultipartFile file, String projectId, String entrustId);

    /**
     * 导入土工试验数据（支持多模版）
     * 
     * @param file Excel文件
     * @param projectId 项目ID
     * @param entrustId 委托ID
     * @param templateType 模版类型：1=模版1(37列)，2=模版2(51列)
     * @return 导入结果信息
     */
    String importData(org.springframework.web.multipart.MultipartFile file, String projectId, String entrustId, Integer templateType);

    /**
     * 根据项目ID删除土工试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    int deleteByProjectId(String projectId);

    /**
     * 根据委托ID删除土工试验数据
     * 
     * @param entrustId 委托ID
     * @return 结果
     */
    int deleteByEntrustId(String entrustId);

    /**
     * 查询项目下有数据的不重复委托列表(关联委托表)
     * 
     * @param projectId 项目ID
     * @return 委托信息列表
     */
    java.util.List<java.util.Map<String, Object>> selectDistinctEntrustByProjectId(String projectId);
}
