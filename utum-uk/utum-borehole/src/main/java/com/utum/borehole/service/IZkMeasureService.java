package com.utum.borehole.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkMeasure;
import com.utum.borehole.domain.dto.ZkMeasureQuery;

/**
 * 钻孔测量Service接口
 *
 * @author cq
 * @date 2024-04-22
 */
public interface IZkMeasureService extends IService<ZkMeasure> {

    /**
     * 查询钻孔测量列表
     *
     * @param zkMeasureQuery 钻孔测量
     * @return 钻孔测量集合
     */
    List<ZkMeasure> selectZkMeasureList(ZkMeasureQuery zkMeasureQuery);

    String importZkMeasure(List<ZkMeasure> zkMeasuresList, String projectId, Integer epsg);

    /**
     * @param zkMeasure 钻孔测量
     * @return 是否成功
     * @Description: 新增钻孔测量数据
     * @author cq
     * @date 2024/4/26
     */
    int saveMeasure(ZkMeasure zkMeasure);

    int updateZkMeasure(ZkMeasure zkMeasure);

    /**
     * @param zkMeasureQuery 钻孔测量查询条件
     * @return 钻孔测量集合
     * @Description: 查询钻孔测量列表, 根据钻孔编号模糊查询
     * @author cq
     * @date 2024/5/16
     */
    List<ZkMeasure> searchZkMeasureListByBoreholeCode(ZkMeasureQuery zkMeasureQuery);

    List<ZkMeasure> listWithGeom(ZkMeasureQuery zkMeasureQuery);
}
