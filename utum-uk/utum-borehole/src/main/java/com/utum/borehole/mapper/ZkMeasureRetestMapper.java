package com.utum.borehole.mapper;

import java.util.List;
import com.utum.borehole.domain.ZkMeasureRetest;
import com.utum.borehole.domain.dto.ZkMeasureQuery;
import com.utum.common.annotation.IncludeTime;
import com.utum.common.annotation.UUID;
import com.utum.common.enums.TimeType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 钻孔复测Mapper接口
 * 
 * @author huangboran
 * @date 2024-12-16
 */
@Mapper
public interface ZkMeasureRetestMapper 
{
    /**
     * 查询钻孔复测
     * 
     * @param id 钻孔复测主键
     * @return 钻孔复测
     */
    public ZkMeasureRetest selectZkMeasureRetestById(String id);

    /**
     * 查询钻孔复测列表
     * 
     * @param zkMeasureQuery 钻孔复测
     * @return 钻孔复测集合
     */
    public List<ZkMeasureRetest> selectZkMeasureRetestList(ZkMeasureQuery zkMeasureQuery);

    /**
     * 新增钻孔复测
     * 
     * @param zkMeasureRetest 钻孔复测
     * @return 结果
     */
    @UUID
    @IncludeTime
    public int insertZkMeasureRetest(ZkMeasureRetest zkMeasureRetest);

    /**
     * 修改钻孔复测
     * 
     * @param zkMeasureRetest 钻孔复测
     * @return 结果
     */
    @IncludeTime(type = TimeType.UPDATETIME)
    public int updateZkMeasureRetest(ZkMeasureRetest zkMeasureRetest);

    /**
     * 删除钻孔复测
     * 
     * @param id 钻孔复测主键
     * @return 结果
     */
    public int deleteZkMeasureRetestById(String id);

    /**
     * 批量删除钻孔复测
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteZkMeasureRetestByIds(String[] ids);

    /**
     * 查询是否存在
     * @param zkMeasureQuery 钻孔id
     * @return
     */
    @Select("select count(*) from zk_measure_retest where borehole_id = #{boreholeId} ")
    public long selectCount(ZkMeasureQuery zkMeasureQuery);
}
