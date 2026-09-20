package com.utum.device.service.impl;

import java.util.List;
import com.utum.common.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.device.mapper.UkCameraMapper;
import com.utum.device.domain.UkCamera;
import com.utum.device.service.IUkCameraService;

/**
 * 项目视频设备Service业务层处理
 * 
 * @author huangboran
 * @date 2024-04-26
 */
@Service
@RequiredArgsConstructor
public class UkCameraServiceImpl implements IUkCameraService 
{

    @Autowired
    private UkCameraMapper ukCameraMapper;

    /**
     * 查询项目视频设备
     * 
     * @param id 项目视频设备主键
     * @return 项目视频设备
     */
    @Override
    public UkCamera selectUkCameraById(String id)
    {
        return ukCameraMapper.selectUkCameraById(id);
    }

    /**
     * 查询项目视频设备列表
     * 
     * @param ukCamera 项目视频设备
     * @return 项目视频设备
     */
    @Override
    public List<UkCamera> selectUkCameraList(UkCamera ukCamera)
    {
        return ukCameraMapper.selectUkCameraList(ukCamera);
    }

    /**
     * 新增项目视频设备
     * 
     * @param ukCamera 项目视频设备
     * @return 结果
     */
    @Override
    public int insertUkCamera(UkCamera ukCamera)
    {
        ukCamera.setCreateTime(DateUtils.getnowDate());
        ukCamera.setCreateTime(DateUtils.getnowDate());
        ukCamera.setCreateTime(DateUtils.getnowDate());
        return ukCameraMapper.insertUkCamera(ukCamera);
    }

    /**
     * 修改项目视频设备
     * 
     * @param ukCamera 项目视频设备
     * @return 结果
     */
    @Override
    public int updateUkCamera(UkCamera ukCamera)
    {
        ukCamera.setUpdateTime(DateUtils.getnowDate());
        ukCamera.setUpdateTime(DateUtils.getnowDate());
        ukCamera.setUpdateTime(DateUtils.getnowDate());
        return ukCameraMapper.updateUkCamera(ukCamera);
    }

    /**
     * 批量删除项目视频设备
     * 
     * @param ids 需要删除的项目视频设备主键
     * @return 结果
     */
    @Override
    public int deleteUkCameraByIds(String[] ids)
    {
        return ukCameraMapper.deleteUkCameraByIds(ids);
    }

    /**
     * 删除项目视频设备信息
     * 
     * @param id 项目视频设备主键
     * @return 结果
     */
    @Override
    public int deleteUkCameraById(String id)
    {
        return ukCameraMapper.deleteUkCameraById(id);
    }
}
