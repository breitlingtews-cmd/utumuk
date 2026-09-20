package com.utum.device.service;

import java.util.List;
import com.utum.device.domain.UkCamera;

/**
 * 项目视频设备Service接口
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public interface IUkCameraService 
{
    /**
     * 查询项目视频设备
     * 
     * @param id 项目视频设备主键
     * @return 项目视频设备
     */
    public UkCamera selectUkCameraById(String id);

    /**
     * 查询项目视频设备列表
     * 
     * @param ukCamera 项目视频设备
     * @return 项目视频设备集合
     */
    public List<UkCamera> selectUkCameraList(UkCamera ukCamera);

    /**
     * 新增项目视频设备
     * 
     * @param ukCamera 项目视频设备
     * @return 结果
     */
    public int insertUkCamera(UkCamera ukCamera);

    /**
     * 修改项目视频设备
     * 
     * @param ukCamera 项目视频设备
     * @return 结果
     */
    public int updateUkCamera(UkCamera ukCamera);

    /**
     * 批量删除项目视频设备
     * 
     * @param ids 需要删除的项目视频设备主键集合
     * @return 结果
     */
    public int deleteUkCameraByIds(String[] ids);

    /**
     * 删除项目视频设备信息
     * 
     * @param id 项目视频设备主键
     * @return 结果
     */
    public int deleteUkCameraById(String id);
}
