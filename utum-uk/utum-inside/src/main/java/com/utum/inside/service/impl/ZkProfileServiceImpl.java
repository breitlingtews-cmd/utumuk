package com.utum.inside.service.impl;

import java.util.ArrayList;
import java.util.List;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.SecurityUtils;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.inside.domain.ZkProfile;
import com.utum.inside.mapper.ZkProfileMapper;
import com.utum.inside.service.IZkProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 【请填写功能名称】Service业务层处理
 * 
 * @author pxp
 * @date 2024-08-22
 */
@Service
public class ZkProfileServiceImpl implements IZkProfileService
{
    @Autowired
    private ZkProfileMapper zkProfileMapper;

    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    @Override
    public ZkProfile selectZkProfileById(String id)
    {
        return zkProfileMapper.selectZkProfileById(id);
    }

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param zkProfile 【请填写功能名称】
     * @return 【请填写功能名称】
     */
    @Override
    public List<ZkProfile> selectZkProfileList(ZkProfile zkProfile)
    {
        return zkProfileMapper.selectZkProfileList(zkProfile);
    }

    /**
     * 新增【请填写功能名称】
     * 
     * @param zkProfile 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int insertZkProfile(ZkProfile zkProfile)
    {
        zkProfile.setCreateTime(DateUtils.getnowDate());

        zkProfile.setId(IdUtils.fastSimpleUUID());
        zkProfile.setCreateBy(SecurityUtils.getUsername());

        return zkProfileMapper.insertZkProfile(zkProfile);
    }

    /**
     * 修改【请填写功能名称】
     * 
     * @param zkProfile 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int updateZkProfile(ZkProfile zkProfile)
    {
        zkProfile.setUpdateTime(DateUtils.getnowDate());
        zkProfile.setUpdateBy(SecurityUtils.getUsername());
        return zkProfileMapper.updateZkProfile(zkProfile);
    }

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteZkProfileByIds(ArrayList<String> ids)
    {
        return zkProfileMapper.deleteZkProfileByIds(ids);
    }

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deleteZkProfileById(String id)
    {
        return zkProfileMapper.deleteZkProfileById(id);
    }
}
