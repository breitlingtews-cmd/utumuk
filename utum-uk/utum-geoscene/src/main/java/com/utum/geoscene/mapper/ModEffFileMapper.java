package com.utum.geoscene.mapper;

import com.utum.geoscene.domain.ModEffFile;

import java.util.ArrayList;
import java.util.List;


/**
 * 【请填写功能名称】Mapper接口
 * 
 * @author huangboran
 * @date 2024-06-24
 */
public interface ModEffFileMapper 
{
    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    public ModEffFile selectModEffFileById(String id);

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param modEffFile 【请填写功能名称】
     * @return 【请填写功能名称】集合
     */
    public List<ModEffFile> selectModEffFileList(ModEffFile modEffFile);

    /**
     * 新增【请填写功能名称】
     * 
     * @param modEffFile 【请填写功能名称】
     * @return 结果
     */
    public int insertModEffFile(ModEffFile modEffFile);

    /**
     * 修改【请填写功能名称】
     * 
     * @param modEffFile 【请填写功能名称】
     * @return 结果
     */
    public int updateModEffFile(ModEffFile modEffFile);

    /**
     * 删除【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteModEffFileById(String id);

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteModEffFileByIds(ArrayList<String> ids);
}
