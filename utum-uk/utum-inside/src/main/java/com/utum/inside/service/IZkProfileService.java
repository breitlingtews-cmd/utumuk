package com.utum.inside.service;

import com.utum.inside.domain.ZkProfile;

import java.util.ArrayList;
import java.util.List;

/**
 * 【请填写功能名称】Service接口
 * 
 * @author pxp
 * @date 2024-08-22
 */
public interface IZkProfileService 
{
    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    public ZkProfile selectZkProfileById(String id);

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param zkProfile 【请填写功能名称】
     * @return 【请填写功能名称】集合
     */
    public List<ZkProfile> selectZkProfileList(ZkProfile zkProfile);

    /**
     * 新增【请填写功能名称】
     * 
     * @param zkProfile 【请填写功能名称】
     * @return 结果
     */
    public int insertZkProfile(ZkProfile zkProfile);

    /**
     * 修改【请填写功能名称】
     * 
     * @param zkProfile 【请填写功能名称】
     * @return 结果
     */
    public int updateZkProfile(ZkProfile zkProfile);

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键集合
     * @return 结果
     */
    public int deleteZkProfileByIds(ArrayList<String> ids);

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deleteZkProfileById(String id);
}
