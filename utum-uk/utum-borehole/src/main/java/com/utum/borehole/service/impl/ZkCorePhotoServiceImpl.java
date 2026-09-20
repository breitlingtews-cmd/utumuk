package com.utum.borehole.service.impl;

import java.util.List;

import com.utum.borehole.domain.ZkCorePhoto;
import com.utum.borehole.domain.vo.Ids;
import com.utum.borehole.mapper.ZkCorePhotoMapper;
import com.utum.borehole.service.IZkCorePhotoService;
import com.utum.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 岩芯照片Service业务层处理
 * 
 * @author huangboran
 * @date 2024-06-11
 */
@Service
public class ZkCorePhotoServiceImpl implements IZkCorePhotoService
{
    @Autowired
    private ZkCorePhotoMapper zkCorePhotoMapper;

    /**
     * 查询岩芯照片
     * 
     * @param id 岩芯照片主键
     * @return 岩芯照片
     */
    @Override
    public ZkCorePhoto selectZkCorePhotoById(String id)
    {
        return zkCorePhotoMapper.selectZkCorePhotoById(id);
    }

    /**
     * 查询岩芯照片列表
     * 
     * @param zkCorePhoto 岩芯照片
     * @return 岩芯照片
     */
    @Override
    public List<ZkCorePhoto> selectZkCorePhotoList(ZkCorePhoto zkCorePhoto)
    {
        return zkCorePhotoMapper.selectZkCorePhotoList(zkCorePhoto);
    }

    /**
     * 新增岩芯照片
     * 
     * @param zkCorePhoto 岩芯照片
     * @return 结果
     */
    @Override
    public int insertZkCorePhoto(ZkCorePhoto zkCorePhoto)
    {
        zkCorePhoto.setCreateTime(DateUtils.getnowDate());
        return zkCorePhotoMapper.insertZkCorePhoto(zkCorePhoto);
    }

    /**
     * 修改岩芯照片
     * 
     * @param zkCorePhoto 岩芯照片
     * @return 结果
     */
    @Override
    public int updateZkCorePhoto(ZkCorePhoto zkCorePhoto)
    {
        zkCorePhoto.setUpdateTime(DateUtils.getnowDate());
        return zkCorePhotoMapper.updateZkCorePhoto(zkCorePhoto);
    }

    /**
     * 批量删除岩芯照片
     * 
     * @param ids 需要删除的岩芯照片主键
     * @return 结果
     */
    @Override
    public int deleteZkCorePhotoByIds(Ids ids)
    {
        return zkCorePhotoMapper.deleteZkCorePhotoByIds(ids.getIds());
    }

    /**
     * 删除岩芯照片信息
     * 
     * @param id 岩芯照片主键
     * @return 结果
     */
    @Override
    public int deleteZkCorePhotoById(String id)
    {
        return zkCorePhotoMapper.deleteZkCorePhotoById(id);
    }
}
