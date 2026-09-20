package com.utum.borehole.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.ZkInsituTest;
import com.utum.borehole.domain.dto.ZkInsituTestQuery;
import org.apache.ibatis.annotations.Mapper;

/**
 * 原位实验Mapper接口
 *
 * @author cq
 * @date 2024-04-22
 */
@Mapper
public interface ZkInsituTestMapper extends BaseMapper<ZkInsituTest> {

    /**
     * 查询原位实验列表
     *
     * @param zkInsituTestQuery 原位实验
     * @return 原位实验集合
     */
    List<ZkInsituTest> selectZkInsituTestList(ZkInsituTestQuery zkInsituTestQuery);

}
