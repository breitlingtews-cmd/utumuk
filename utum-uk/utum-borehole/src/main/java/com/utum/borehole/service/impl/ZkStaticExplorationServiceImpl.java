package com.utum.borehole.service.impl;

import java.beans.Transient;
import java.util.List;
import java.util.Map;

import com.utum.common.utils.DateUtils;
import com.utum.common.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.utum.borehole.mapper.ZkStaticExplorationMapper;
import com.utum.borehole.domain.ZkStaticExploration;
import com.utum.borehole.service.IZkStaticExplorationService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 静探数据Service业务层处理
 * 
 * @author gjh
 * @date 2024-04-23
 */
@Service
public class ZkStaticExplorationServiceImpl implements IZkStaticExplorationService 
{
    @Autowired
    private ZkStaticExplorationMapper zkStaticExplorationMapper;

    /**
     * @Description  根据钻孔ID获取静探钻孔数据
     * @param boreholeId 钻孔ID
     * @return 返回相应的评定信息或错误信息
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    public List<ZkStaticExploration> selectZkStaticExplorationByBoreholeId(String boreholeId) {
        return zkStaticExplorationMapper.selectZkStaticExplorationByBoreholeId(boreholeId);
    }


    /**
     * @Description 删除静探钻孔数据
     * @param id 静探钻孔数据ID
     * @return 返回删除结果
     * @Author gjh
     * @Date 2024/4/24
     */
    @Override
    @Transactional
    public boolean deleteZkStaticExplorationById(String id) {
        return zkStaticExplorationMapper.deleteZkStaticExplorationById(id) > 0;
    }

    /**
    * @Description
    * @param zkStaticExploration
    * @return void 根据有没有传入的id去决定是添加数据还是更新数据
    * @Author gjh
    * @Date 2024/4/26
    */
    @Override
    public void saveExplorationData(ZkStaticExploration zkStaticExploration) {
        if (zkStaticExploration.getId() != null) {
            zkStaticExplorationMapper.update(zkStaticExploration);
        } else {
            zkStaticExploration.setId(IdUtils.fastSimpleUUID());
            zkStaticExplorationMapper.insert(zkStaticExploration);
        }
    }
}
