package com.utum.soiltest.service;

import com.utum.soiltest.domain.UkProjectRockUniaxialOriginal;
import java.util.List;

/**
 * 岩石单轴抗压试验数据表-原始记录Service接口
 * 
 * @author viewer
 * @date 2025-12-16
 */
public interface IUkProjectRockUniaxialOriginalService 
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
     * 批量删除岩石单轴抗压试验数据
     * 
     * @param ids 需要删除的主键集合
     * @return 结果
     */
    public int deleteUkProjectRockUniaxialOriginalByIds(String[] ids);

    /**
     * 删除岩石单轴抗压试验数据
     * 
     * @param id 主键
     * @return 结果
     */
    public int deleteUkProjectRockUniaxialOriginalById(String id);

    /**
     * 导入岩石单轴抗压试验数据
     * 
     * @param file Excel文件
     * @param projectId 项目ID
     * @param entrustId 委托ID
     * @return 导入结果信息
     */
    public String importData(org.springframework.web.multipart.MultipartFile file, String projectId, String entrustId);

    /**
     * 根据项目ID删除岩石单轴抗压试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    int deleteByProjectId(String projectId);

    /**
     * 根据委托ID删除岩石单轴抗压试验数据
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
