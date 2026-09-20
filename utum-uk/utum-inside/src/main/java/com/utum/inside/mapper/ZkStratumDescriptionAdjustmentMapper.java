package com.utum.inside.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.inside.domain.ZkStratumDescriptionAdjustment;
import com.utum.inside.domain.dto.ZkStratumDescriptionAdjustmentQuery;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 地层描述Mapper接口
 *
 * @author cq
 * @date 2024-04-22
 */
@Mapper
public interface ZkStratumDescriptionAdjustmentMapper extends BaseMapper<ZkStratumDescriptionAdjustment> {

    /**
     * 查询地层描述列表
     *
     * @return 地层描述集合
     */
    List<ZkStratumDescriptionAdjustment> selectZkStratumDescriptionAdjustmentList(ZkStratumDescriptionAdjustmentQuery zkStratumDescriptionAdjustmentQuery);

    /**
     * 查询项目地层描述列表根据地层编号查询
     *
     * @return 地层描述集合
     */
    List<ZkStratumDescriptionAdjustment> selectProjectStratumDescriptionListByStratumCode(ZkStratumDescriptionAdjustmentQuery zkStratumDescriptionAdjustmentQuery);

}
