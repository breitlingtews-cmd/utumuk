package com.utum.soiltest.service;

import com.utum.soiltest.domain.UkProjectRockPointLoadOriginal;
import com.utum.soiltest.domain.vo.RockPointLoadGroup;
import com.utum.soiltest.domain.vo.RockPointLoadSampleOption;
import java.util.List;

/**
 * 岩石点载荷试验数据表-原始记录Service接口
 * 
 * @author viewer
 * @date 2025-12-16
 */
public interface IUkProjectRockPointLoadOriginalService 
{
    public UkProjectRockPointLoadOriginal selectUkProjectRockPointLoadOriginalById(String id);

    public List<UkProjectRockPointLoadOriginal> selectUkProjectRockPointLoadOriginalList(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal);

    public int insertUkProjectRockPointLoadOriginal(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal);

    public int updateUkProjectRockPointLoadOriginal(UkProjectRockPointLoadOriginal ukProjectRockPointLoadOriginal);

    public int deleteUkProjectRockPointLoadOriginalByIds(String[] ids);

    public int deleteUkProjectRockPointLoadOriginalById(String id);

    public String importData(org.springframework.web.multipart.MultipartFile file, String projectId, String entrustId);

    /**
     * 根据项目ID删除岩石点载荷试验数据
     * 
     * @param projectId 项目ID
     * @return 结果
     */
    int deleteByProjectId(String projectId);

    /**
     * 根据委托ID删除岩石点载荷试验数据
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

    List<RockPointLoadGroup> selectGroupList(String projectId, String keyword);

    RockPointLoadGroup selectGroup(String projectId, String sampleNo);

    RockPointLoadGroup saveGroup(String projectId, RockPointLoadGroup group);

    int deleteGroup(String projectId, String sampleNo);

    List<RockPointLoadSampleOption> selectSampleOptions(String projectId, String keyword);
}
