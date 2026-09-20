package com.utum.borehole.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.utum.borehole.domain.ZkMeasure;
import com.utum.borehole.domain.dto.ZkMeasureQuery;
import com.utum.common.annotation.CustomCoordinate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 钻孔测量Mapper接口
 *
 * @author cq
 * @date 2024-04-22
 */
@Mapper
public interface ZkMeasureMapper extends BaseMapper<ZkMeasure> {

    /**
     * 查询钻孔测量列表
     *
     * @param zkMeasureQuery 钻孔测量
     * @return 钻孔测量集合
     */
    List<ZkMeasure> selectZkMeasureList(ZkMeasureQuery zkMeasureQuery);

    @CustomCoordinate
    int insertZkMeasure(ZkMeasure zkMeasure);

    @CustomCoordinate
    int updateZkMeasure(ZkMeasure zkMeasure);

    List<ZkMeasure> searchZkMeasureListByBoreholeCode(ZkMeasureQuery zkMeasureQuery);

    List<ZkMeasure> selectZkMeasuresWithGeom(ZkMeasureQuery zkMeasureQuery);
}
