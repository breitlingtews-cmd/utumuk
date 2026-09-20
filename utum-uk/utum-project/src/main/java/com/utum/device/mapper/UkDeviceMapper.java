package com.utum.device.mapper;

import java.util.List;

import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.device.domain.UkDevice;

/**
 * 设备Mapper接口
 * 
 * @author huangboran
 * @date 2024-04-26
 */
public interface UkDeviceMapper 
{
    /**
     * 查询设备
     * 
     * @param id 设备主键
     * @return 设备
     */
    public UkDevice selectUkDeviceById(String id);

    /**
     * 查询设备列表
     * 
     * @param ukDevice 设备
     * @return 设备集合
     */
    public List<UkDevice> selectUkDeviceList(UkDevice ukDevice);

    /**
     * 新增设备
     * 
     * @param ukDevice 设备
     * @return 结果
     */
    @UUID
    @IncludeTime
    public int insertUkDevice(UkDevice ukDevice);

    /**
     * 修改设备
     * 
     * @param ukDevice 设备
     * @return 结果
     */
    public int updateUkDevice(UkDevice ukDevice);

    /**
     * 删除设备
     * 
     * @param id 设备主键
     * @return 结果
     */
    public int deleteUkDeviceById(String id);

    /**
     * 批量删除设备
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUkDeviceByIds(String[] ids);
}
