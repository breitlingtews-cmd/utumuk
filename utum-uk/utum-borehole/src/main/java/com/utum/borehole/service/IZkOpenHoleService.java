package com.utum.borehole.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.utum.borehole.domain.ZkOpenHole;
import com.utum.borehole.domain.dto.ZkOpenHoleQuery;

/**
 * 钻孔开孔Service接口
 *
 * @author cq
 * @date 2024-04-22
 */
public interface IZkOpenHoleService extends IService<ZkOpenHole> {

    /**
     * 查询钻孔开孔列表
     *
     * @param zkOpenHoleQuery 钻孔开孔
     * @return 钻孔开孔集合
     */
    List<ZkOpenHole> selectZkOpenHoleList(ZkOpenHoleQuery zkOpenHoleQuery);


    int saveOpenHole(ZkOpenHole zkOpenHole);
}
