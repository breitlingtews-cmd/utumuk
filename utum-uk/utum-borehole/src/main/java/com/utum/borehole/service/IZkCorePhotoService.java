package com.utum.borehole.service;

import com.utum.borehole.domain.ZkCorePhoto;
import com.utum.borehole.domain.vo.Ids;

import java.util.List;

/**
 * 岩芯照片Service接口
 * 
 * @author huangboran
 * @date 2024-06-11
 */
public interface IZkCorePhotoService 
{
    /**
     * 查询岩芯照片
     * 
     * @param id 岩芯照片主键
     * @return 岩芯照片
     */
    public ZkCorePhoto selectZkCorePhotoById(String id);

    /**
     * 查询岩芯照片列表
     * 
     * @param zkCorePhoto 岩芯照片
     * @return 岩芯照片集合
     */
    public List<ZkCorePhoto> selectZkCorePhotoList(ZkCorePhoto zkCorePhoto);

    /**
     * 新增岩芯照片
     * 
     * @param zkCorePhoto 岩芯照片
     * @return 结果
     */
    public int insertZkCorePhoto(ZkCorePhoto zkCorePhoto);

    /**
     * 修改岩芯照片
     * 
     * @param zkCorePhoto 岩芯照片
     * @return 结果
     */
    public int updateZkCorePhoto(ZkCorePhoto zkCorePhoto);

    /**
     * 批量删除岩芯照片
     * 
     * @param ids 需要删除的岩芯照片主键集合
     * @return 结果
     */
    public int deleteZkCorePhotoByIds(Ids ids);

    /**
     * 删除岩芯照片信息
     * 
     * @param id 岩芯照片主键
     * @return 结果
     */
    public int deleteZkCorePhotoById(String id);
}
