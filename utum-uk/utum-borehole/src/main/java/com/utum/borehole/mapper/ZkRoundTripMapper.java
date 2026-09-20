package com.utum.borehole.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.ZkRoundTrip;
import com.utum.borehole.domain.dto.ZkRoundTripQuery;
import org.apache.ibatis.annotations.Mapper;

/**
 * 回次记录Mapper接口
 *
 * @author cq
 * @date 2024-04-22
 */
@Mapper
public interface ZkRoundTripMapper extends BaseMapper<ZkRoundTrip> {

    /**
     * 查询回次记录列表
     *
     * @param zkRoundTripQuery 回次记录
     * @return 回次记录集合
     */
    List<ZkRoundTrip> selectZkRoundTripList(ZkRoundTripQuery zkRoundTripQuery);

}
