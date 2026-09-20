package com.utum.device.service.impl;

import java.util.List;
import com.utum.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.device.mapper.UkDeviceMapper;
import com.utum.device.domain.UkDevice;
import com.utum.device.service.IUkDeviceService;

/**
 * 设备Service业务层处理
 * 
 * @author huangboran
 * @date 2024-04-26
 */
@Service
public class UkDeviceServiceImpl implements IUkDeviceService 
{
    @Autowired
    private UkDeviceMapper ukDeviceMapper;

    /**
     * 查询设备
     * 
     * @param id 设备主键
     * @return 设备
     */
    @Override
    public UkDevice selectUkDeviceById(String id)
    {
        return ukDeviceMapper.selectUkDeviceById(id);
    }

    /**
     * 查询设备列表
     * 
     * @param ukDevice 设备
     * @return 设备
     */
    @Override
    public List<UkDevice> selectUkDeviceList(UkDevice ukDevice)
    {
        return ukDeviceMapper.selectUkDeviceList(ukDevice);
    }

    /**
     * 新增设备
     * 
     * @param ukDevice 设备
     * @return 结果
     */
    @Override
    public int insertUkDevice(UkDevice ukDevice)
    {
        ukDevice.setCreateTime(DateUtils.getnowDate());
        return ukDeviceMapper.insertUkDevice(ukDevice);
    }

    /**
     * 修改设备
     * 
     * @param ukDevice 设备
     * @return 结果
     */
    @Override
    public int updateUkDevice(UkDevice ukDevice)
    {
        ukDevice.setUpdateTime(DateUtils.getnowDate());
        return ukDeviceMapper.updateUkDevice(ukDevice);
    }

    /**
     * 批量删除设备
     * 
     * @param ids 需要删除的设备主键
     * @return 结果
     */
    @Override
    public int deleteUkDeviceByIds(String[] ids)
    {
        return ukDeviceMapper.deleteUkDeviceByIds(ids);
    }

    /**
     * 删除设备信息
     * 
     * @param id 设备主键
     * @return 结果
     */
    @Override
    public int deleteUkDeviceById(String id)
    {
        return ukDeviceMapper.deleteUkDeviceById(id);
    }
}
