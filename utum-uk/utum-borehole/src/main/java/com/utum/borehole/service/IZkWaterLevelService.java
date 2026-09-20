package com.utum.borehole.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkWaterLevel;

/**
 * 地下水记录Service接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
public interface IZkWaterLevelService extends IService<ZkWaterLevel> {
    public List<ZkWaterLevel> selectZkWaterLevelByBoreholeId(String boreholeId);

    public boolean insertZkWaterLevel(ZkWaterLevel zkWaterLevel);

    public boolean updateZkWaterLevel(ZkWaterLevel zkWaterLevel);

    public boolean deleteZkWaterLevelById(String id);
}
