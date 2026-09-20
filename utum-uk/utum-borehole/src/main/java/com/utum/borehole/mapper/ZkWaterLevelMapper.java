package com.utum.borehole.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.ZkEvaluations;
import com.utum.borehole.domain.ZkWaterLevel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 地下水记录Mapper接口
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Mapper
public interface ZkWaterLevelMapper extends BaseMapper<ZkWaterLevel> {

    /**
     * @Description 根据钻孔ID获取水位记录
     * @param boreholeId 钻孔ID
     * @return 返回相应的水位记录信息或错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    public List<ZkWaterLevel> selectZkWaterLevelByBoreholeId(String boreholeId);


    /**
     * @Description 添加水位记录
     * @param zkWaterLevel 水位记录数据
     * @return 返回添加结果
     * @Author gjh
     * @Date 2024/4/24
     */
    public int insertZkWaterLevel(ZkWaterLevel zkWaterLevel);


    /**
     * @Description 更新水位记录
     * @param zkWaterLevel 水位记录数据
     * @return 返回更新结果
     * @Author gjh
     * @Date 2024/4/24
     */
    public int updateZkWaterLevel(ZkWaterLevel zkWaterLevel);


    /**
     * @Description 根据ID删除水位记录
     * @param id 数据ID
     * @return 返回删除结果
     * @Author gjh
     * @Date 2024/4/24
     */
    public int deleteZkWaterLevelById(String id);
}
