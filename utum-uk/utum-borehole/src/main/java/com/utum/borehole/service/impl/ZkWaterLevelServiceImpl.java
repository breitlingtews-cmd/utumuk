package com.utum.borehole.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.utum.borehole.domain.ZkDesign;
import com.utum.borehole.mapper.ZkDesignMapper;
import com.utum.common.utils.DateUtils;
import com.utum.common.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkWaterLevelMapper;
import com.utum.borehole.domain.ZkWaterLevel;
import com.utum.borehole.service.IZkWaterLevelService;

/**
 * 地下水记录Service业务层处理
 *
 * @author gjh
 * @date 2024-04-23
 */
@Service
public class ZkWaterLevelServiceImpl extends ServiceImpl<ZkWaterLevelMapper, ZkWaterLevel> implements IZkWaterLevelService {
    @Autowired
    private ZkWaterLevelMapper zkWaterLevelMapper;


    @Autowired
    private ZkDesignMapper zkDesignMapper;

    /**
     * @param boreholeId 钻孔ID
     * @return 返回相应的水位记录信息或错误信息
     * @Description 根据钻孔ID获取水位记录
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public List<ZkWaterLevel> selectZkWaterLevelByBoreholeId(String boreholeId) {
        return zkWaterLevelMapper.selectZkWaterLevelByBoreholeId(boreholeId);
    }

    /**
     * @param zkWaterLevel 水位记录数据
     * @return 返回添加结果
     * @Description 添加水位记录
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public boolean insertZkWaterLevel(ZkWaterLevel zkWaterLevel) {
        ZkDesign zkDesign = zkDesignMapper.findById(zkWaterLevel.getBoreholeId());
//        ZkWaterLevel zkWaterLevelTest = zkWaterLevelMapper.selectZkWaterLevelByBoreholeId(zkWaterLevel.getBoreholeId());
//        if (zkDesign.getBoreStatus() == 1) {
            zkWaterLevel.setId(IdUtils.fastSimpleUUID());
            return zkWaterLevelMapper.insertZkWaterLevel(zkWaterLevel) > 0;
//        } else {
//            return false;
//        }

    }


    /**
     * @param zkWaterLevel 水位记录数据
     * @return 返回更新结果
     * @Description 更新水位记录
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public boolean updateZkWaterLevel(ZkWaterLevel zkWaterLevel) {
        return zkWaterLevelMapper.updateZkWaterLevel(zkWaterLevel) > 0;
    }

    /**
     * @param id 数据ID
     * @return 返回删除结果
     * @Description 根据ID删除水位记录
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public boolean deleteZkWaterLevelById(String id) {
        return zkWaterLevelMapper.deleteZkWaterLevelById(id) > 0;
    }
}
