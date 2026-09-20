package com.utum.borehole.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.ZkOpenHole;
import com.utum.borehole.domain.dto.ZkOpenHoleQuery;
import org.apache.ibatis.annotations.Mapper;

/**
 * 钻孔开孔Mapper接口
 *
 * @author cq
 * @date 2024-04-22
 */
@Mapper
public interface ZkOpenHoleMapper extends BaseMapper<ZkOpenHole> {

    /**
     * 查询钻孔开孔列表
     *
     * @param zkOpenHoleQuery 钻孔开孔
     * @return 钻孔开孔集合
     */
    List<ZkOpenHole> selectZkOpenHoleList(ZkOpenHoleQuery zkOpenHoleQuery);

}
